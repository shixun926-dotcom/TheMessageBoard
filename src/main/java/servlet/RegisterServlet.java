package servlet;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import config.FormUtils;
import db.DB;

/**
 * 注册控制器 - 处理用户注册（POST /registerServlet）
 */
@WebServlet(urlPatterns = {"/registerServlet"})
public class RegisterServlet extends HttpServlet {

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = FormUtils.getParam(request, "username");
        String pwd = FormUtils.getParam(request, "pwd");

        new DB().insertUser(username, pwd);
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
