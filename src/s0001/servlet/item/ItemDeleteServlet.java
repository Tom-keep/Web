package s0001.servlet.item;

import s0001.exception.BizRuntimeException;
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

@WebServlet("/api/admin/item/delete")
public class ItemDeleteServlet extends HttpServlet {
    private final ItemService itemService = new ItemService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1.获取表单参数id，利用工具类FormCheckUtil进行校验及类型转换
            request.setCharacterEncoding("UTF-8");
            String idStr = request.getParameter("id");
            FormCheckUtil check = new FormCheckUtil();
            Integer id = check.checkInt(idStr, "商品编号");
        //2.校验出错，向前端返回参数错误JSON响应
            if (check.hasError()) {
                String msg = String.join(";", check.getErrorList());
                JsonUtil.fail(response, Code.PARAM_ERROR, msg);
                return;
            }
        // 3.调用业务层删除指定ID商品，将结果以JSON输出给前端
        try {
            // 3.1调用业务服务，执行商品删除
                itemService.delete(id);
            // 3.2向前端返回成功JSON响应
                JsonUtil.success(response, "删除商品成功");
        } catch(BizRuntimeException e){
            // 捕获业务异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的业务错误JSON响应
            JsonUtil.fail(response, e.getCode(), e.getMessage());
        } catch (Exception e) {
            // 捕获其他异常，打印堆栈便于调试
            e.printStackTrace();
            // 向前端返回统一的服务器错误JSON响应
            JsonUtil.fail(response, Code.SERVER_ERROR,  "删除失败，服务器数据库异常");
        }
    }
}