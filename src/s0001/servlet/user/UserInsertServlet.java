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

@WebServlet("/api/admin/user/insert")
public class UserInsertServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 消除post请求参数乱码
        request.setCharacterEncoding("UTF-8");
        // 2. 获取待增加的用户信息表单参数    
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String avatar = request.getParameter("avatar");
        // 3. 利用工具类FormCheckUtil进行校验及类型转换
        // 账号、密码、姓名非空，账号必须以英文字母开头，仅允许字母、数字，密码至少6位，仅允许字母和数字，手机号13-19打头11位数字
        FormCheckUtil check = new FormCheckUtil();
        check.checkRegex(username, "登录账号", "^[a-zA-Z][a-zA-Z0-9]*$",
                "账号必须以英文字母开头，仅允许字母和数字");
        check.checkRegex(password, "密码", "^[a-zA-Z0-9]{6,}$",
                "密码至少6位，仅允许字母和数字");
        check.notBlank(name, "姓名");
        check.optRegex(phone, "手机号", "^1[3-9]\\d{9}$", "手机号格式不正确");
        // 4.校验出错，向前端返回参数错误JSON响应
        if (check.hasError()) {
            String msg = String.join("；", check.getErrorList());
            JsonUtil.fail(response, Code.PARAM_ERROR, msg);
            return;
        }
        // 5.调用业务层插入用户，将操作结果以JSON输出给前端

        try {
            // 5.1创建用户实例并赋值
            User user = new User();
            user.setUsername(username.trim());
            user.setPassword(password.trim());
            user.setName(name.trim());
            user.setPhone(phone == null ? "" : phone.trim());
            user.setAvatar(avatar == null ? "" : avatar.trim());
            // 5.2调用业务服务，插入指定ID用户
            userService.insert(user);
            // 5.3向前端返回成功JSON响应
            JsonUtil.success(response, "新增用户成功");
        } catch(BizRuntimeException e){
            // 捕获业务异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的业务错误JSON响应
            JsonUtil.fail(response, e.getCode(), e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR, "新增失败，服务器数据库异常");
        }
    }
}