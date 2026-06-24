package servlet;

import java.io.IOException;
import java.sql.Date;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import config.FormUtils;
import model.User;
import model.Liuyan;
import db.DB;

/**
 * 添加留言控制器 - 处理留言提交（POST /addServlet）
 */
@WebServlet(urlPatterns = {"/addServlet"})
public class AddServlet extends HttpServlet {

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 使用 FormUtils 直接读取原始 POST body，确保 UTF-8 中文正确解码
        String title = FormUtils.getParam(request, "title");
        String content = FormUtils.getParam(request, "content");

        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Liuyan ly = new Liuyan();
        ly.setUserId(user.getId());
        ly.setDate(new Date(System.currentTimeMillis()));
        ly.setTitle(title);
        ly.setContent(content);

        new DB().addInfo(ly);
        response.sendRedirect(request.getContextPath() + "/success");
    }
}
