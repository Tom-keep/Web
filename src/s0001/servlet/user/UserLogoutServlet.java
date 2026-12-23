package s0001.servlet.user;

import s0001.utils.Code;
import s0001.utils.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/api/public/logout")
public class UserLogoutServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1.获得当前会话，无会话直接返回null，不新建

        // 2.仅会话存在时才销毁

        // 3.通知前端注销成功

    }
}