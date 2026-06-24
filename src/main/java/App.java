import org.apache.catalina.Context;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;

import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 留言板系统启动器
 * 内置嵌入式的 Tomcat，直接运行 main 方法即可启动
 * 访问: http://localhost:8080/
 */
public class App {

    private static final int PORT = 8080;
    private static final String CONTEXT_PATH = "";  // 空字符串表示根路径，不能用 "/"

    public static void main(String[] args) {
        try {
            // 1. 确定 webapp 目录位置
            Path webappDir = resolveWebappDir();

            System.out.println("========================================");
            System.out.println("  Message Board System (Embedded Tomcat 10)");
            System.out.println("  Web Dir: " + webappDir);
            System.out.println("  Port: " + PORT);
            System.out.println("  URL: http://localhost:" + PORT + "/");
            System.out.println("========================================");

            // 2. 创建内嵌 Tomcat 实例
            Tomcat tomcat = new Tomcat();
            tomcat.setBaseDir(Files.createTempDirectory("tomcat_base_").toString());

            // 3. 显式创建并配置 Connector
            Connector connector = new Connector("HTTP/1.1");
            connector.setPort(PORT);
            connector.setURIEncoding("UTF-8");
            tomcat.setConnector(connector);

            // 4. 添加 Web 应用
            Context ctx = tomcat.addWebapp(CONTEXT_PATH, webappDir.toAbsolutePath().toString());

            // 5. 设置全局请求/响应编码（替代 Filter，在 Context 级别生效）
            StandardContext stdCtx = (StandardContext) ctx;
            stdCtx.setRequestCharacterEncoding("UTF-8");
            stdCtx.setResponseCharacterEncoding("UTF-8");
            System.out.println("[Context] Request/Response encoding set to UTF-8.");

            // 6. 注册 Thymeleaf 初始化监听器
            ctx.addApplicationListener("config.ThymeleafInitializer");

            // 7. 注册 Servlet（程序化注册，避免注解扫描问题）
            // ViewServlet - 纯页面渲染
            Tomcat.addServlet(ctx, "viewServlet", new servlet.ViewServlet());
            ctx.addServletMappingDecoded("/login", "viewServlet");
            ctx.addServletMappingDecoded("/register", "viewServlet");
            ctx.addServletMappingDecoded("/liuyan", "viewServlet");
            ctx.addServletMappingDecoded("/success", "viewServlet");

            // MainServlet - 登录验证 + 留言列表 + 我的留言
            Tomcat.addServlet(ctx, "mainServlet", new servlet.MainServlet());
            ctx.addServletMappingDecoded("/mainServlet", "mainServlet");
            ctx.addServletMappingDecoded("/main", "mainServlet");
            ctx.addServletMappingDecoded("/mymessages", "mainServlet");

            // AddServlet - 添加留言
            Tomcat.addServlet(ctx, "addServlet", new servlet.AddServlet());
            ctx.addServletMappingDecoded("/addServlet", "addServlet");

            // RegisterServlet - 用户注册
            Tomcat.addServlet(ctx, "registerServlet", new servlet.RegisterServlet());
            ctx.addServletMappingDecoded("/registerServlet", "registerServlet");

            System.out.println("[Servlets] All servlets registered.");

            // 9. 注册关闭钩子
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    System.out.println("\nShutting down server...");
                    tomcat.stop();
                    tomcat.destroy();
                    cleanupTempDir();
                    System.out.println("Server stopped.");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }));

            // 10. 启动
            tomcat.start();
            System.out.println("\n>>> Server started! Press Ctrl+C to stop. <<<");

            // 11. 阻塞等待
            tomcat.getServer().await();

        } catch (Exception e) {
            System.err.println("Server startup failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ─── 临时目录管理 ────────────────────────────────

    private static Path tempWebappDir = null;
    // 记下 tomcat base 临时目录以便清理
    private static Path tempBaseDir = null;

    private static void cleanupTempDir() {
        if (tempWebappDir != null) {
            try { deleteRecursively(tempWebappDir); } catch (IOException ignored) {}
        }
    }

    // ─── 解析 webapp 目录 ──────────────────────────────

    private static Path resolveWebappDir() throws Exception {
        // 策略1：IDE 开发模式 —— src/main/webapp/
        Path idePath = Paths.get("src/main/webapp");
        if (Files.isDirectory(idePath)) {
            System.out.println("[IDE dev mode detected]");
            return idePath.toAbsolutePath();
        }

        // 策略2：JAR 旁边的 webapp 目录
        Path jarDir = getJarDirectory();
        if (jarDir != null) {
            Path nearbyWebapp = jarDir.resolve("webapp");
            if (Files.isDirectory(nearbyWebapp)) {
                System.out.println("[Using nearby webapp directory]");
                return nearbyWebapp;
            }
        }

        // 策略3：从 classpath 中提取 webapp 到临时目录
        System.out.println("[Extracting webapp from JAR...]");
        return extractWebappFromClasspath();
    }

    // ─── 获取 JAR 所在目录 ─────────────────────────────

    private static Path getJarDirectory() {
        try {
            URL url = App.class.getProtectionDomain().getCodeSource().getLocation();
            Path path = Paths.get(url.toURI());
            if (Files.isRegularFile(path)) {
                return path.getParent();
            }
            if (Files.isDirectory(path)) {
                return path;
            }
        } catch (URISyntaxException ignored) {}
        return null;
    }

    // ─── 从 classpath 提取 webapp ──────────────────────

    private static Path extractWebappFromClasspath() throws Exception {
        tempWebappDir = Files.createTempDirectory("liuyan_webapp_");
        Path webinfDir = Files.createDirectories(tempWebappDir.resolve("WEB-INF"));

        URL webappUrl = App.class.getClassLoader().getResource("webapp");
        if (webappUrl != null && "jar".equals(webappUrl.getProtocol())) {
            extractFromJar(webappUrl, tempWebappDir);
        } else if (webappUrl != null && "file".equals(webappUrl.getProtocol())) {
            copyDirectory(Paths.get(webappUrl.toURI()), tempWebappDir);
        } else {
            extractFromCurrentJar(tempWebappDir);
        }
        System.out.println("[已提取 " + countFiles(tempWebappDir) + " 个文件]");
        return tempWebappDir;
    }

    // ─── 从 JAR URL 提取 ──────────────────────────────

    private static void extractFromJar(URL webappUrl, Path destDir) throws IOException {
        String path = webappUrl.getPath();
        int exclIdx = path.lastIndexOf("!");
        String jarPath = path.substring(5, exclIdx);
        String prefix = path.substring(exclIdx + 2);

        try (JarFile jar = new JarFile(jarPath)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (name.startsWith("webapp/") && !name.equals("webapp/")) {
                    String relPath = name.substring("webapp/".length());
                    if (relPath.isEmpty()) continue;
                    Path target = destDir.resolve(relPath);
                    if (entry.isDirectory()) {
                        Files.createDirectories(target);
                    } else {
                        Files.createDirectories(target.getParent());
                        try (InputStream in = jar.getInputStream(entry)) {
                            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                        }
                    }
                }
            }
        }
    }

    // ─── 从当前 JAR 提取 ──────────────────────────────

    private static void extractFromCurrentJar(Path destDir) throws IOException {
        Path jarPath = getJarDirectory();
        if (jarPath == null) throw new IOException("无法定位 JAR 文件");
        File jarFile = jarPath.toFile();
        if (jarFile.isFile() && jarFile.getName().endsWith(".jar")) {
            try (JarFile jar = new JarFile(jarFile)) {
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();
                    if (name.startsWith("webapp/") && !name.equals("webapp/")) {
                        String relPath = name.substring("webapp/".length());
                        if (relPath.isEmpty()) continue;
                        Path target = destDir.resolve(relPath);
                        if (entry.isDirectory()) {
                            Files.createDirectories(target);
                        } else {
                            Files.createDirectories(target.getParent());
                            try (InputStream in = jar.getInputStream(entry)) {
                                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                            }
                        }
                    }
                }
            }
        } else {
            throw new IOException("未找到可用的 webapp 资源");
        }
    }

    // ─── 工具方法 ──────────────────────────────────────

    private static void copyDirectory(Path src, Path dest) throws IOException {
        Files.walkFileTree(src, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                Files.createDirectories(dest.resolve(src.relativize(dir)));
                return FileVisitResult.CONTINUE;
            }
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.copy(file, dest.resolve(src.relativize(file)), StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static int countFiles(Path dir) throws IOException {
        int[] count = {0};
        Files.walkFileTree(dir, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                count[0]++;
                return FileVisitResult.CONTINUE;
            }
        });
        return count[0];
    }

    private static void deleteRecursively(Path path) throws IOException {
        Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }
            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
