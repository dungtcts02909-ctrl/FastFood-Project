package com.fastfood.utils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Đọc config.properties. Thứ tự ưu tiên: tham số -D trên dòng lệnh  >  file config.properties.
 * Nhờ vậy cùng một bộ test chạy được trên máy (Eclipse) và trên GitHub Actions mà không sửa code.
 */
public final class ConfigReader {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("Không tìm thấy config.properties trong src/test/resources");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được config.properties", e);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        String sys = System.getProperty(key);
        // Surefire đẩy "${baseUrl}" nguyên văn nếu không truyền -D -> coi như chưa đặt
        if (sys != null && !sys.isBlank() && !sys.startsWith("${")) {
            return sys.trim();
        }
        return PROPS.getProperty(key, "").trim();
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** baseUrl rỗng -> trỏ tới thư mục demo-site trong test-classes (file:///.../demo-site/). */
    public static String baseUrl() {
        String url = get("baseUrl");
        if (!url.isEmpty()) {
            return url.endsWith("/") ? url : url + "/";
        }
        URL demo = ConfigReader.class.getClassLoader().getResource("demo-site/");
        if (demo == null) {
            throw new IllegalStateException("baseUrl trống và không tìm thấy demo-site");
        }
        try {
            return Paths.get(demo.toURI()).toUri().toString();   // ví dụ file:///C:/.../demo-site/
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
