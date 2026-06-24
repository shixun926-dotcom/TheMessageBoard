package config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * 在 Web 应用启动时自动初始化 Thymeleaf 模板引擎
 */
@WebListener
public class ThymeleafInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ThymeleafConfig.init(sce.getServletContext());
        System.out.println("[Thymeleaf] Template engine initialized.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // no-op
    }
}
