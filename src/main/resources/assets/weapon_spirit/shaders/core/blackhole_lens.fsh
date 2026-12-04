#version 150

// ---------------------------------------------------------------------------
// 黑洞引力透镜（屏幕空间后处理） · Vessel Spirit
//
// 原理：
//   1. 用逆视图投影矩阵把像素重建回相机空间的世界射线；
//   2. 以事件视界半径 = 1 归一化；
//   3. 积分光子路径：a = -1.5 * h² * p / |p|⁵（史瓦西近似）；
//   4. 路径穿过吸积盘平面时累加发光；
//   5. 逃逸的光子重新投影回屏幕采样场景颜色（被地平线吞掉的就是黑的）。
// ---------------------------------------------------------------------------

uniform sampler2D SceneColor;
uniform sampler2D SceneDepth;
uniform mat4 ViewProj;
uniform mat4 InvViewProj;
uniform vec3 Center;        // 相对相机
uniform float Radius;       // 事件视界半径（方块）
uniform float Strength;     // 1 = 物理强度
uniform float Tilt;         // 吸积盘倾角（弧度）
uniform float Time;         // 秒
uniform float DiskIntensity; // 我们新增：吸积盘亮度系数（0 = 只留透镜）

in vec2 uv;
out vec4 fragColor;

const float INFLUENCE = 12.0;   // 透镜影响半径（单位：事件视界半径）
const float DISK_IN = 2.6;
const float DISK_OUT = 9.0;
const int MAX_STEPS = 64;

vec3 unproject(vec2 st, float depth) {
    vec4 p = InvViewProj * vec4(vec3(st, depth) * 2.0 - 1.0, 1.0);
    return p.xyz / p.w;
}

vec3 tiltX(vec3 p, float a) {
    float c = cos(a), s = sin(a);
    return vec3(p.x, c * p.y - s * p.z, s * p.y + c * p.z);
}

// ---- noise ----------------------------------------------------------------
float hash(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.zyx + 31.32);
    return fract((p.x + p.y) * p.z);
}

float noise(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(mix(hash(i), hash(i + vec3(1,0,0)), f.x),
            mix(hash(i + vec3(0,1,0)), hash(i + vec3(1,1,0)), f.x), f.y),
        mix(mix(hash(i + vec3(0,0,1)), hash(i + vec3(1,0,1)), f.x),
            mix(hash(i + vec3(0,1,1)), hash(i + vec3(1,1,1)), f.x), f.y), f.z);
}

float streaks(float angle, float r) {
    // cos/sin instead of the raw angle: no seam at +-PI.
    vec3 q = vec3(cos(angle) * 2.2, sin(angle) * 2.2, r * 2.4) + 40.0;
    return noise(q) * 0.5 + noise(q * vec3(2.1, 2.1, 2.6)) * 0.3
         + noise(q * vec3(4.3, 4.3, 6.0)) * 0.2;
}

// ---- accretion disk: rgb = emission, a = opacity ----------------------------
vec4 disk(vec3 hit, vec3 vel) {
    float r = length(hit.xz);
    if (r < DISK_IN || r > DISK_OUT) return vec4(0.0);

    float angle = atan(hit.z, hit.x);
    float omega = 6.0 / pow(r, 1.5); // inner rings rotate faster

    // Differential rotation would wind the noise up forever, so crossfade two
    // phases that each restart when their weight is zero.
    float period = 8.0;
    float f1 = fract(Time / period), f2 = fract(Time / period + 0.5);
    float n1 = streaks(angle - omega * (f1 - 0.5) * period, r);
    float n2 = streaks(angle - omega * (f2 - 0.5) * period + 1.7, r + 13.0);
    float n = mix(n1, n2, abs(f1 * 2.0 - 1.0));

    float x = (r - DISK_IN) / (DISK_OUT - DISK_IN);
    float edge = smoothstep(0.0, 0.06, x) * (1.0 - smoothstep(0.45, 1.0, x));
    float density = edge * smoothstep(0.22, 0.75, n);

    vec3 hot = vec3(1.0, 0.90, 0.75), mid = vec3(1.0, 0.50, 0.14), cold = vec3(0.65, 0.12, 0.03);
    vec3 color = mix(mix(hot, mid, smoothstep(0.0, 0.35, x)), cold, smoothstep(0.3, 1.0, x));

    // Relativistic beaming: the side moving towards the viewer is brighter.
    vec3 orbit = vec3(-hit.z, 0.0, hit.x) / r;
    float beta = sqrt(0.5 / r);
    float doppler = 1.0 / (1.0 - beta * dot(orbit, -normalize(vel)));
    float beam = doppler * doppler * doppler;
    color = mix(color, color * vec3(0.85, 0.95, 1.25), clamp(doppler - 1.0, 0.0, 1.0));

    float power = mix(3.2, 0.7, sqrt(x));
    return vec4(color * power * beam * density, clamp(density * 0.95, 0.0, 1.0));
}

vec2 mirrorUv(vec2 st) {
    return abs(mod(st + 1.0, 2.0) - 1.0);
}

void main() {
    vec4 original = texture(SceneColor, uv);
    fragColor = vec4(original.rgb, 1.0);

    // --- pixel ray, camera-relative world space ---
    vec3 nearP = unproject(uv, 0.0);
    vec3 rd = normalize(unproject(uv, 1.0) - nearP);
    float sceneDist = length(unproject(uv, texture(SceneDepth, uv).r) - nearP) / Radius;

    // --- intersect the influence sphere ---
    vec3 ro = (nearP - Center) / Radius;
    float tca = -dot(ro, rd);
    float b2 = max(dot(ro, ro) - tca * tca, 0.0); // squared impact parameter
    float half2 = INFLUENCE * INFLUENCE - b2;
    if (half2 <= 0.0) return;
    float halfChord = sqrt(half2);
    if (tca + halfChord <= 0.0) return;          // behind the camera
    float entry = max(tca - halfChord, 0.0);
    if (sceneDist <= entry) return;               // hidden by terrain

    // Fade bending near the boundary so the region has no visible rim.
    float lens = Strength * (1.0 - smoothstep(0.5, 1.0, sqrt(b2) / INFLUENCE));

    vec3 p = tiltX(ro + rd * entry, Tilt);
    vec3 v = tiltX(rd, Tilt);
    vec3 hv = cross(p, v);
    float k = -1.5 * dot(hv, hv) * lens;

    float path = entry;
    float minR = length(p);
    float transmit = 1.0;
    vec3 emission = vec3(0.0);
    bool captured = false;

    // --- march the curved light path (kick-drift-kick) ---
    for (int i = 0; i < MAX_STEPS; i++) {
        float r = length(p);
        minR = min(minR, r);
        if (r < 1.0) { captured = true; break; }
        if (r > INFLUENCE * 1.01 && dot(p, v) > 0.0) break;
        if (path >= sceneDist || transmit < 0.01) break;

        // Small steps near the hole and near the disk plane.
        float dt = clamp(r * 0.11, 0.05, 1.6);
        dt = min(dt, max(sceneDist - path, 0.01));

        vec3 a0 = k * p / (r * r * r * r * r);
        vec3 vh = v + a0 * dt * 0.5;
        vec3 np = p + vh * dt;
        float nr = max(length(np), 0.3);
        vec3 nv = vh + k * np / (nr * nr * nr * nr * nr) * dt * 0.5;

        if (p.y * np.y < 0.0) {
            vec3 hit = mix(p, np, p.y / (p.y - np.y));
            if (length(hit) > 1.0) {
                vec4 d = disk(hit, nv);
                emission += transmit * d.rgb * DiskIntensity;
                transmit *= 1.0 - d.a * clamp(DiskIntensity, 0.0, 1.0);
            }
        }
        path += length(vh) * dt;
        p = np;
        v = nv;
    }
    if (length(p) < 1.6 && path < sceneDist && transmit >= 0.01) captured = true;

    // --- background through the lens ---
    vec3 background = vec3(0.0);
    if (!captured) {
        vec3 dir = tiltX(normalize(v), -Tilt);
        vec3 pos = tiltX(p, -Tilt) + dir * max(sceneDist - path, 0.0);
        vec4 clip = ViewProj * vec4(Center + pos * Radius, 1.0);
        if (clip.w > 0.001) {
            vec2 st = mirrorUv(clip.xy / clip.w * 0.5 + 0.5);
            // Do not smear foreground objects into the lens.
            float sd = length(unproject(st, texture(SceneDepth, st).r) - nearP) / Radius;
            if (sd < entry) st = uv;
            background = texture(SceneColor, st).rgb;
        } else {
            // Bent behind the camera: that light is not on screen, approximate it.
            background = texture(SceneColor, mirrorUv(uv + dir.xy * 0.5)).rgb * 0.5;
        }
        // Faint glow hugging the photon sphere.
        emission += transmit * vec3(1.0, 0.62, 0.30) * 0.55
                  * exp(-max(minR - 1.5, 0.0) * 2.6) * min(Strength, 1.0);
    }

    fragColor = vec4(background * transmit + (1.0 - exp(-emission)), 1.0);
}
