package s0001.model;

/**
 * 全局统一前后端接口返回实体
 */
public class Result {
    private int code;       // 自定义业务码，200 代表业务成功
    private String msg;     // 业务提示信息
    private Object data;    // 业务数据，存放分页信息、list 数组

    public Result() {
    }

    public Result(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}