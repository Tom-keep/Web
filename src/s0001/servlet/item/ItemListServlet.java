package s0001.servlet.item;

import s0001.model.Item;
import s0001.service.ItemService;
import s0001.utils.Code;
import s0001.utils.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/admin/item/list")
public class ItemListServlet extends HttpServlet {
    private final ItemService itemService = new ItemService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // 调用业务层执行分页查询
                List<Item> dataList = itemService.list();
            // 将查询结果以JSON输出给前端
                JsonUtil.success(response, "查询商品列表成功", dataList);
        } catch (Exception e) {
            // 捕获异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR, "查询失败，服务器数据库异常");
        }
    }
}