package s0001.servlet.user;

import s0001.exception.BizRuntimeException;
import s0001.model.User;
import s0001.service.UserService;
import s0001.utils.Code;
import s0001.utils.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/admin/user/list")
public class UserListServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 调用业务层执行分页查询
            List<User> dataList = userService.list();
            // 将查询结果以JSON输出给前端
            JsonUtil.success(response, "查询用户列表成功", dataList);
        } catch(BizRuntimeException e){
            e.printStackTrace();
            JsonUtil.fail(response, e.getCode(), e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.fail(response, Code.SERVER_ERROR, "查询列表失败，服务器数据库异常");
        }
    }
}