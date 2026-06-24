package config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;

/**
 * Thymeleaf 模板引擎配置（单例）
 */
public class ThymeleafConfig {

    private static TemplateEngine templateEngine;
    private static JakartaServletWebApplication application;

    public static synchronized void init(jakarta.servlet.ServletContext servletContext) {
        if (templateEngine != null) return;

        application = JakartaServletWebApplication.buildApplication(servletContext);

        WebApplicationTemplateResolver resolver = new WebApplicationTemplateResolver(application);
        resolver.setPrefix("/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);  // 开发阶段禁用缓存

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    /**
     * 处理模板并输出到 response
     */
    public static void process(String template, HttpServletRequest req,
                               HttpServletResponse resp) throws IOException {
        WebContext ctx = new WebContext(
                application.buildExchange(req, resp),
                req.getLocale()
        );
        resp.setContentType("text/html;charset=UTF-8");
        templateEngine.process(template, ctx, resp.getWriter());
    }
}
