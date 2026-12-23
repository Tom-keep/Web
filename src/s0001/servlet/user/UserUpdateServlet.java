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

@WebServlet("/api/admin/user/update")
public class UserUpdateServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 消除post请求参数乱码

        // 2. 获取待修改的用户信息表单参数（id，账号、姓名、手机、头像（可选）,不包括密码）

        // 3. 利用工具类FormCheckUtil进行校验及类型转换
        // 账号、姓名非空，账号必须以英文字母开头，仅允许字母、数字，手机号13-19打头11位数字

        // 4.校验出错，向前端返回参数错误JSON响应

        // 5.调用业务层修改指定id用户，将操作结果以JSON输出给前端

        try {
            // 5.1创建用户实例并赋值

            // 5.2调用业务服务，修改指定ID用户的基本信息（不包括密码）

            // 5.3向前端返回成功JSON响应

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