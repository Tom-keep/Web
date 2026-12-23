package s0001.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import s0001.model.Result;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;

/**
 * JSON统一响应输出工具
 * 参数统一约定顺序：resp → code → msg → data
 */
public class JsonUtil {
    private static final ObjectMapper MAPPER;

    static {
        // 创建Jackson对象映射器，用于Java对象与JSON互相转换
        MAPPER = new ObjectMapper();
        // 开启JSON格式化输出（带换行缩进，便于调试查看）
        MAPPER.enable(SerializationFeature.INDENT_OUTPUT);
        // 设置日期序列化格式：yyyy‑MM‑dd
        MAPPER.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        // 忽略无getter方法的空Bean，避免序列化抛异常
        MAPPER.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    /**
     * 主方法：向前端输出JSON格式响应
     * @param resp 响应对象
     * @param code 业务状态码
     * @param msg 业务提示信息
     * @param data 返回业务数据
     * @throws IOException 获取输出流时可能抛出IO异常
     */
    public static void send(HttpServletResponse resp, int code,
                            String msg, Object data) throws IOException {
        // 设置响应类型为JSON，指定UTF‑8编码，解决中文乱码
        resp.setContentType("application/json;charset=utf-8");
        // 获取响应输出打印流
        PrintWriter out = resp.getWriter();
        // 封装统一返回结果对象
        Result result = new Result(code, msg, data);
        String json;
        try {
            // Java对象序列化为JSON字符串
            json = MAPPER.writeValueAsString(result);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            // 序列化异常时，返回服务端错误提示给前端
            json = MAPPER.writeValueAsString(
                    new Result(Code.SERVER_ERROR, "数据序列化异常", null));
        }
        // 将JSON字符串写入响应缓冲区
        out.write(json);
        // 强制刷新缓冲区，把数据发送给浏览器
        out.flush();
    }

    /**
     * 重载：状态码+提示，无data
     * 顺序：resp → code → msg
     */
    public static void send(HttpServletResponse resp, int code, String msg) throws IOException {
        send(resp, code, msg, null);
    }

    /**
     * 重载：直接传入完整Result对象（特殊重载，不遵循code‑msg‑data，入参只有result）
     */
    public static void send(HttpServletResponse resp, Result result) throws IOException {
        send(resp, result.getCode(), result.getMsg(), result.getData());
    }

    // ---------------- 快捷成功方法，统一顺序 resp → msg → data ----------------

    /**
     * 成功：指定提示 + 返回数据
     * @param resp 响应
     * @param msg 提示消息
     * @param data 业务数据
     */
    public static void success(HttpServletResponse resp, String msg, Object data) throws IOException {
        send(resp, Code.SUCCESS, msg, data);
    }

    /**
     * 成功：仅提示，无data
     */
    public static void success(HttpServletResponse resp, String msg) throws IOException {
        send(resp, Code.SUCCESS, msg, null);
    }

    /**
     * 成功：默认提示“操作成功”，无data
     */
    public static void success(HttpServletResponse resp) throws IOException {
        send(resp, Code.SUCCESS, "操作成功", null);
    }

    // ---------------- 快捷失败方法，统一顺序 resp → code → msg ----------------

    /**
     * 失败：指定状态码+提示，无data
     */
    public static void fail(HttpServletResponse resp, int code, String msg) throws IOException {
        send(resp, code, msg, null);
    }
}