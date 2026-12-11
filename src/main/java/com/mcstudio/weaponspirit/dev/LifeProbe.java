package com.mcstudio.weaponspirit.dev;

import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 临时探针：把「大招耐久 / 连发 / 觉醒 / 词条机会」这些关键决策写到桌面日志目录。
 *
 * <p><b>这是一次性的排查版本</b>：{@link #ENABLED} 打开时会把日志写到
 * {@code %USERPROFILE%\Desktop\临时日志\weapon-spirit-probe-<时间>.log}；
 * 排查结束后把 {@code ENABLED} 改回 false 或删掉这个类即可。</p>
 *
 * <p>写失败（没有桌面目录 / 只读）不会影响游戏，只是静默关闭。</p>
 */
public final class LifeProbe {

    /**
     * 排查开关：改成 true 就是“探针版”（日志写到桌面\临时日志），
     * 正式版保持 false —— 关闭时所有探针调用都是空操作，不产生任何文件。
     */
    public static final boolean ENABLED = false;

    private static final Path DIR = Paths.get("C:\\Users\\Administrator\\Desktop\\模组开发\\临时日志");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private static BufferedWriter writer;
    private static boolean failed;
    /** 限流：同一个 key 最少隔多少毫秒才写一次。 */
    private static final Map<String, Long> LAST = new HashMap<>();

    private LifeProbe() {
    }

    public static void log(String tag, String format, Object... args) {
        if (!ENABLED || failed) {
            return;
        }
        try {
            if (writer == null) {
                Files.createDirectories(DIR);
                Path file = DIR.resolve("weapon-spirit-probe-" + LocalDateTime.now().format(FILE_STAMP) + ".log");
                writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                write("PROBE", "KILL AURA DIAGNOSTIC LOG: " + file.toAbsolutePath());
            }
            String message = args.length == 0 ? format : String.format(java.util.Locale.ROOT, format, args);
            write(tag, message);
        } catch (Throwable t) {
            failed = true; // 只记一次，别刷屏
        }
    }

    /** 带限流的日志：{@code key} 在 {@code minIntervalMs} 内只写一条。 */
    public static void logThrottled(String key, long minIntervalMs, String tag, String format, Object... args) {
        long now = System.currentTimeMillis();
        Long last = LAST.get(key);
        if (last != null && now - last < minIntervalMs) {
            return;
        }
        LAST.put(key, now);
        log(tag, format, args);
    }

    private static void write(String tag, String message) {
        try {
            writer.write("[" + LocalDateTime.now().format(STAMP) + "][" + Thread.currentThread().getName()
                    + "][" + tag + "] " + message);
            writer.newLine();
            writer.flush();
        } catch (Throwable t) {
            failed = true;
        }
    }
}
