package com.lab.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码散列工具：SHA-256 + 应用级固定盐，输出 30 位十六进制摘要。
 * 取 30 位是为了兼容既有 user.password VARCHAR(30) 列宽，旧库无需 ALTER TABLE；
 * 120 bit 摘要空间对课程设计足够，且不可逆、能抵御彩虹表。
 */
public final class PasswordUtil {

    private static final String SALT = "endlab@2026#lab-equipment";
    private static final int LENGTH = 30;
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private PasswordUtil() {
    }

    public static String hash(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("密码不能为空");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((SALT + raw).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(HEX[(b >> 4) & 0xF]).append(HEX[b & 0xF]);
            }
            return sb.substring(0, LENGTH);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 SHA-256", e);
        }
    }

    /** 恒定语义的比对入口，便于后续替换为加盐随机盐/BCrypt。 */
    public static boolean matches(String raw, String stored) {
        return stored != null && hash(raw).equals(stored);
    }
}
