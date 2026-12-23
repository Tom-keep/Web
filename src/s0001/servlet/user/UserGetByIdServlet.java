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

@WebServlet("/api/admin/user/get")
public class UserGetByIdServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1.获取表单参数id，利用工具类FormCheckUtil进行校验及类型转换

        // 2.校验出错，向前端返回参数错误JSON响应

        // 3.调用业务层查询指定ID用户，将查询结果以JSON输出给前端

        try {
            // 3.1调用业务服务，查询指定ID用户

            // 3.2向前端返回成功JSON响应

        } catch(BizRuntimeException e){
            e.printStackTrace();
            JsonUtil.fail(response, e.getCode(), e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR,  "查询失败，服务器数据库异常");
        }
    }
}