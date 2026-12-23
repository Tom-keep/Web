package s0001.servlet.item;

import s0001.model.Item;
import s0001.model.Page;
import s0001.service.ItemService;
import s0001.utils.Code;
import s0001.utils.FormCheckUtil;
import s0001.utils.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/admin/item/list-page")
public class ItemListPageServlet extends HttpServlet {
    private final ItemService itemService = new ItemService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 获取分页查询请求参数，利用工具类FormCheckUtil进行校验及类型转换

        // 2. 校验出错，向前端返回参数错误JSON响应

        // 3.调用业务层执行分页查询，将查询结果以JSON输出给前端，注意捕获异常
        try {
            // 3.1 调用业务层执行分页查询

            // 3.2 将查询结果以JSON输出给前端

        } catch (Exception e) {
            // 捕获异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR,  "查询失败，服务器数据库异常");
        }
    }
}