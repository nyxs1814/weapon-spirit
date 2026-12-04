#version 150

// ---------------------------------------------------------------------------
// 病娇近战刀锋的屏幕空间扭曲 · Vessel Spirit
//
// 形状是**半月弧**（不是黑洞那种球面透镜）：
//   把像素换算到刀锋的局部坐标（沿刀锋 = s，垂直刀锋 = d），
//   让“最强位移”落在一条拱起的曲线上：
//       arch(s) = Curve * (1 - s²)        // s = -1..1，中间拱起、两端归零
//       band    = exp(-((d - arch) / Width)²)
//   只有这条带子里的像素会被推拉，位移量小（Strength ≈ 0.010 屏高），
//   刀锋两端再乘一个 fade，避免出现“圆形光晕”。
// ---------------------------------------------------------------------------

uniform sampler2D SceneColor;
uniform mat4 ViewProj;
uniform vec3 Start;
uniform vec3 End;
uniform float Aspect;
uniform float Strength;
uniform float Width;
uniform float Curve;
uniform float Time;

in vec2 uv;
out vec4 fragColor;

void main() {
    vec3 base = texture(SceneColor, uv).rgb;

    vec4 cs = ViewProj * vec4(Start, 1.0);
    vec4 ce = ViewProj * vec4(End, 1.0);
    if (cs.w <= 0.01 || ce.w <= 0.01) {
        fragColor = vec4(base, 1.0);
        return;
    }
    vec2 su = cs.xy / cs.w * 0.5 + 0.5;
    vec2 eu = ce.xy / ce.w * 0.5 + 0.5;

    // 屏幕比例校正后的刀锋轴
    vec2 d2 = vec2((eu.x - su.x) * Aspect, eu.y - su.y);
    float len = length(d2);
    if (len < 0.01) {
        fragColor = vec4(base, 1.0);
        return;
    }
    vec2 dir = d2 / len;
    vec2 perp = vec2(-dir.y, dir.x);

    vec2 mid = (su + eu) * 0.5;
    vec2 p = vec2((uv.x - mid.x) * Aspect, uv.y - mid.y);

    float halfLen = len * 0.5;
    float s = dot(p, dir) / halfLen;          // -1..1
    float across = dot(p, perp);
    if (abs(s) > 1.15) {
        fragColor = vec4(base, 1.0);
        return;
    }

    // 半月弧：中间拱起，两端收敛
    float arch = Curve * (1.0 - s * s);
    float band = exp(-pow((across - arch) / Width, 2.0));
    float endFade = 1.0 - smoothstep(0.72, 1.05, abs(s));
    float amount = band * endFade * Strength;
    if (amount <= 0.0004) {
        fragColor = vec4(base, 1.0);
        return;
    }

    // 垂直刀锋推拉 + 极轻的横向抖动
    vec2 offset = perp * (amount * (0.85 + 0.15 * sin(Time * 24.0 + s * 8.0)));
    offset.y += sin(Time * 13.0 + s * 11.0) * amount * 0.15;

    vec2 uvPerp = offset / vec2(Aspect, 1.0);
    vec2 suv = clamp(uv + uvPerp, vec2(0.0015), vec2(0.9985));
    // 一点点色散（比黑洞轻得多）
    float r = texture(SceneColor, clamp(suv + uvPerp * 0.28, vec2(0.0015), vec2(0.9985))).r;
    float g = texture(SceneColor, suv).g;
    float b = texture(SceneColor, clamp(suv - uvPerp * 0.28, vec2(0.0015), vec2(0.9985))).b;

    fragColor = vec4(r, g, b, 1.0);
}
