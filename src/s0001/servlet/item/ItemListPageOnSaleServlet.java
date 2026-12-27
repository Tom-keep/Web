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

@WebServlet("/api/public/item/list-page")
public class ItemListPageOnSaleServlet extends HttpServlet {
    private final ItemService itemService = new ItemService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 获取分页查询请求参数，利用工具类FormCheckUtil进行校验及类型转换
        String pageNoStr = request.getParameter("pageNo");
        String pageSizeStr = request.getParameter("pageSize");

        FormCheckUtil check = new FormCheckUtil();
        Integer pageNo = check.checkInt(pageNoStr, 1, Integer.MAX_VALUE, "页码");
        Integer pageSize = check.checkInt(pageSizeStr, 1, 20, "每页条数");
        // 2. 校验出错，向前端返回参数错误JSON响应
        if (check.hasError()){
            String msg = String.join(";", check.getErrorList());
            JsonUtil.fail(response, Code.PARAM_ERROR, msg);
            return;
        }
        // 3.调用业务层执行在售商品分页查询，将查询结果以JSON输出给前端，注意捕获异常
        try {
            // 3.1 调用业务层执行在售商品分页查询
            Page<Item> page = itemService.listPageOnSale(pageNo, pageSize);
            // 3.2 将查询结果以JSON输出给前端
            JsonUtil.success(response, "分页查询上架商品列表成功", page);
        } catch (Exception e) {
            // 捕获异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR,  "查询失败，服务器数据库异常");
        }
    }
}