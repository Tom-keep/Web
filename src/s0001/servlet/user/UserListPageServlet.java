package s0001.servlet.user;

import s0001.exception.BizRuntimeException;
import s0001.model.Page;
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

@WebServlet("/api/admin/user/list-page")
public class UserListPageServlet extends HttpServlet {
    private final UserService userService = new UserService();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 1. 获取分页查询请求参数，利用工具类FormCheckUtil进行校验及类型转换
        String pageNoStr = req.getParameter("pageNo");
        String pageSizeStr = req.getParameter("pageSize");
        FormCheckUtil check = new FormCheckUtil();
        Integer pageNo = check.checkInt(pageNoStr, 1, Integer.MAX_VALUE, "页码");
        Integer pageSize = check.checkInt(pageSizeStr, 1, 20, "每页条数");
        // 2. 校验出错，向前端返回参数错误JSON响应
        if (check.hasError()) {
            String msg = String.join("；", check.getErrorList());
            JsonUtil.fail(resp, Code.PARAM_ERROR, msg);
            return;
        }
        // 3.调用业务层执行分页查询，将查询结果以JSON输出给前端，注意捕获异常

        try {
            // 3.1 调用业务层执行分页查询
            Page<User> page = userService.listPage(pageNo, pageSize);
            // 3.2 将查询结果以JSON输出给前端
            JsonUtil.success(resp, "分页查询用户列表成功", page);
        }catch (BizRuntimeException e){
            e.printStackTrace();
            JsonUtil.fail(resp,e.getCode(),e.getMessage());
        }catch (Exception e){
            e.printStackTrace();
            JsonUtil.fail(resp,Code.SERVER_ERROR,"查询分页失败，服务器数据库异常");
        }
    }
}
