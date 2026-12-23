package s0001.exception;

// 业务运行时异常，携带错误码，由 Servlet统一处理 
public class BizRuntimeException extends RuntimeException {

    // 错误码，用于区分不同业务错误类型
    private final int code;

    // 构造方法：传入错误码和错误信息
    public BizRuntimeException(int code, String message) {
        super(message);
        this.code = code;
    }

    // 获取错误码
    public int getCode() {
        return code;
    }
}

