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


// 登录用户修改自身基本信息：姓名、电话、头像（可选）
@WebServlet("/api/user/user/update")
public class UserSelfUpdateServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 消除post请求参数乱码
        request.setCharacterEncoding("UTF-8");
        // 2. 获取待修改的用户信息表单参数（姓名、电话、头像（可选），不包括密码）
        HttpSession session = request.getSession(false);
        User loginUser = session == null ? null : (User)session.getAttribute("loginUser");
        if (loginUser == null){
            JsonUtil.fail(response, Code.NO_LOGIN, "请先登录");
            return;
        }
        // 3. 利用工具类FormCheckUtil进行校验及类型转换
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        FormCheckUtil check = new FormCheckUtil();
        // 账号、密码、姓名非空，账号必须以英文字母开头，仅允许字母、数字，密码至少6位，仅允许字母和数字，手机号13-19打头11位数字
        check.notBlank(name, "姓名");
        check.optRegex(phone, "手机号", "^1[3-9]\\d{9}$", "手机号格式不正确");
        // 4.校验出错，向前端返回参数错误JSON响应
        if (check.hasError()) {
            String msg = String.join("；", check.getErrorList());
            JsonUtil.fail(response, Code.PARAM_ERROR, msg);
            return;
        }
        // 5.调用业务层修改指定id用户，将操作结果以JSON输出给前端
        try {
            // 5.1 从会话中提取当前用户账号信息
            User user = userService.getById(loginUser.getId());
            // 5.2 将表单参数（姓名、电话、头像（可选））填入用户实例中
            user.setName(name.trim());
            user.setPhone(phone == null ? "" : phone.trim());
            // 5.3调用业务服务，修改当前用户的基本信息（不包括密码）
            userService.update(user);
            // 5.4向前端返回成功JSON响应
            JsonUtil.success(response, "修改个人资料成功");
        } catch(BizRuntimeException e){
            // 捕获业务异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的业务错误JSON响应
            JsonUtil.fail(response, e.getCode(), e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR, "修改失败，服务器数据库异常");
        }
    }
}