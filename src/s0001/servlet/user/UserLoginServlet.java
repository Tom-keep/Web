package s0001.servlet.user;

import s0001.exception.BizRuntimeException;
import s0001.model.User;
import s0001.service.UserService;
import s0001.utils.Code;
import s0001.utils.FormCheckUtil;
import s0001.utils.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/public/login")
public class UserLoginServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1.提取用户名、密码
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        // 2.用户名、密码非空校验
        FormCheckUtil check = new FormCheckUtil();
        check.notBlank(username, "账号");
        check.notBlank(password, "密码");
        // 3.校验出错，向前端返回参数错误JSON响应
        if (check.hasError()) {
            String msg = String.join("；", check.getErrorList());
            JsonUtil.fail(response, Code.PARAM_ERROR, msg);
            return;
        }
        // 4.调用业务层执行登录判断，将登录结果以JSON输出给前端
        try {
            // 4.1业务层执行登录
            User loginUser = userService.login(username, password);
            // 4.2登录用户信息存入服务端Session  
            request.getSession().setAttribute("loginUser", loginUser);
            // 4.3登录用户信息JSON返回前端
            JsonUtil.success(response, "登录成功", loginUser);
        } catch (BizRuntimeException e) {
            // 5.捕获业务异常，打印堆栈，返回业务错误JSON响应 
            e.printStackTrace();
            JsonUtil.fail(response, e.getCode(), e.getMessage());
        } catch (Exception e) {
            // 6.捕获其他异常，打印堆栈，返回服务器错误JSON响应
            e.printStackTrace();
            JsonUtil.fail(response, Code.SERVER_ERROR, "登录失败，服务器数据库异常");
        }
    }
}