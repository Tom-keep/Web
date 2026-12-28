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
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/api/user/user/update-pwd")
public class UserSelfUpdatePwdServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 获取新密码
        // 是否需要提供旧密码，由业务规则确定；如果需要提供旧密码的话，修改密码服务中需要加入旧密码正确性判定
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            JsonUtil.fail(response, Code.NO_LOGIN, "请先登录");
            return;
        }
        // 2. 利用工具类FormCheckUtil校验及类型转换，密码至少6位，仅允许字母和数字
        String newPwd = request.getParameter("newPwd");
        FormCheckUtil check = new FormCheckUtil();
        check.checkRegex(newPwd, "新密码", "^[a-zA-Z0-9]{6,}$",
                "密码至少6位，仅允许字母和数字");
        // 3.校验出错，向前端返回参数错误JSON响应
        if (check.hasError()) {
            String msg = String.join("；", check.getErrorList());
            JsonUtil.fail(response, Code.PARAM_ERROR, msg);
            return;
        }
        // 4.调用业务层修改指定id用户密码，将操作结果以JSON输出给前端
        try {
            // 4.1 从会话中提取当前用户账号id
            Integer id = loginUser.getId();
            // 4.2调用业务服务，修改当前用户的密码，是否需要代入旧密码由规则确定
            userService.updatePassword(id, newPwd.trim());
            // 4.3向前端返回成功JSON响应
            JsonUtil.success(response, "修改密码成功");
        } catch(BizRuntimeException e){
            // 捕获业务异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的业务错误JSON响应
            JsonUtil.fail(response, e.getCode(), e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR, "重置密码失败，服务器数据库异常");
        }
    }
}