package config;

import java.io.*;
import java.net.URLDecoder;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 表单工具 — 绕过 Tomcat 参数解析，直接读取原始 POST body 并手动 URL 解码。
 * 确保 UTF-8 中文不被 Servlet 容器的默认编码破坏。
 * 每个请求只解析一次，结果缓存在 request attribute 中。
 */
public class FormUtils {

    private static final String CACHE_KEY = "_formUtils_params";

    /**
     * 从 POST 请求中获取指定参数值（UTF-8 安全）
     */
    public static String getParam(HttpServletRequest request, String paramName) {
        Map<String, String> params = getParams(request);
        return params.getOrDefault(paramName, null);
    }

    /**
     * 获取所有参数（带缓存，每个请求只解析一次）
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getParams(HttpServletRequest request) {
        // 检查是否已缓存
        Object cached = request.getAttribute(CACHE_KEY);
        if (cached instanceof Map) {
            return (Map<String, String>) cached;
        }

        Map<String, String> params = parseBody(request);
        request.setAttribute(CACHE_KEY, params);
        return params;
    }

    /**
     * 解析 POST body 中的 URL-encoded 表单数据
     */
    private static Map<String, String> parseBody(HttpServletRequest request) {
        Map<String, String> params = new LinkedHashMap<>();
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            InputStream in = request.getInputStream();
            byte[] chunk = new byte[1024];
            int n;
            while ((n = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, n);
            }
            String body = buffer.toString("UTF-8");
            for (String pair : body.split("&")) {
                int idx = pair.indexOf("=");
                if (idx > 0) {
                    String key = URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                    String val = URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                    params.put(key, val);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return params;
    }
}
