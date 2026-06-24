package servlet;

import java.io.IOException;
import config.ThymeleafConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 视图控制器 - 渲染纯展示页面（无需数据加载的页面）
 * 映射 /login, /register, /liuyan, /success
 */
@WebServlet(urlPatterns = {"/login", "/register", "/liuyan", "/success"})
public class ViewServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 从 URL 路径提取模板名，例如 /login → login
        String path = request.getServletPath();  // /login
        String template = path.substring(1);      // login

        ThymeleafConfig.process(template, request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
