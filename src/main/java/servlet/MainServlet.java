package servlet;

import java.io.IOException;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import config.FormUtils;
import config.ThymeleafConfig;
import model.User;
import model.Liuyan;
import db.DB;

/**
 * 主控制器
 * POST /mainServlet — 用户登录验证
 * GET  /main        — 展示所有留言
 * GET  /mymessages  — 展示当前用户的所有留言
 */
@WebServlet(urlPatterns = {"/mainServlet", "/main", "/mymessages"})
public class MainServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        DB db = new DB();
        String path = request.getServletPath(); // /main or /mymessages
        boolean ownOnly = "/mymessages".equals(path);

        ArrayList<Liuyan> al = ownOnly
                ? db.findLyInfoByUserId(user.getId())
                : db.findLyInfo();

        List<Map<String, Object>> messages = new ArrayList<>();
        if (al != null) {
            for (Liuyan ly : al) {
                Map<String, Object> msg = new LinkedHashMap<>();
                msg.put("id", ly.getId());
                msg.put("title", ly.getTitle());
                msg.put("content", ly.getContent());
                msg.put("date", ly.getDate());
                msg.put("username", db.getUserName(ly.getUserId()));
                messages.add(msg);
            }
        }
        session.setAttribute("messages", messages);
        session.setAttribute("ownOnly", ownOnly);         // 模板用：是否只看自己
        session.setAttribute("totalCount", db.findLyInfo() != null ? db.findLyInfo().size() : 0);
        session.setAttribute("myCount", messages.size());

        String template = ownOnly ? "mymessages" : "main";
        ThymeleafConfig.process(template, request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = FormUtils.getParam(request, "username");
        String pwd = FormUtils.getParam(request, "password");

        if (username == null || pwd == null || username.isBlank() || pwd.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        DB db = new DB();
        User user = db.checkUser(username.trim(), pwd.trim());

        if (user != null) {
            request.getSession().setAttribute("user", user);
            response.sendRedirect(request.getContextPath() + "/main");
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
