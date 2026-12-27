package s0001.servlet.item;

import s0001.exception.BizRuntimeException;
import s0001.model.Item;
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
import java.math.BigDecimal;
import java.util.Date;

@WebServlet("/api/admin/item/update")
public class ItemUpdateServlet extends HttpServlet {
    private final ItemService itemService = new ItemService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 消除post请求参数乱码
        request.setCharacterEncoding("UTF-8");
        // 2. 获取待修改的商品信息表单参数    
        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String priceStr = request.getParameter("price");
        String stockStr = request.getParameter("stock");
        String prodateStr = request.getParameter("prodate");
        String category = request.getParameter("category");
        String status = request.getParameter("status");
        // 3. 利用工具类FormCheckUtil进行校验及类型转换
        // 商品名称非空、销售单价小数点2位，商品分类合法值：日用、食品、文具，上架状态合法值：上架、下架
        FormCheckUtil check = new FormCheckUtil();
        Integer id = check.checkInt(idStr, "商品编号");
        check.notBlank(name, "商品名称");
        BigDecimal price = check.checkDecimal(priceStr, "销售单价",
                BigDecimal.ZERO, new BigDecimal("999999.99"), 2);
        Integer stock = check.checkInt(stockStr, 0, Integer.MAX_VALUE, "库存数量");
        Date prodate = check.checkDate(prodateStr, "生产日期");
        check.checkEnumStr(category, "商品分类", "日用", "食品", "文具");
        check.checkEnumStr(status, "上架状态", "上架", "下架");
        // 4.校验出错，向前端返回参数错误JSON响应
        if (check.hasError()) {
            String msg = String.join("；", check.getErrorList());
            JsonUtil.fail(response, Code.PARAM_ERROR, msg);
            return;
        }
        // 5.调用业务层修改商品，将操作结果以JSON输出给前端
        try {
            // 5.1创建商品实例并赋值
            Item item = new Item();
            item.setId(id);
            item.setName(name.trim());
            item.setPrice(price);
            item.setStock(stock);
            item.setProdate(prodate);
            item.setCategory(category.trim());
            item.setStatus(status.trim());
            // 5.2调用业务服务，修改指定ID商品
            itemService.update(item);
            // 5.3向前端返回成功JSON响应
            JsonUtil.success(response, "修改商品成功");
        } catch(BizRuntimeException e){
            // 捕获业务异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的业务错误JSON响应
            JsonUtil.fail(response, e.getCode(), e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR,  "修改失败，服务器数据库异常");
        }
    }
}