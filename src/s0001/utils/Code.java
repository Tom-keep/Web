package s0001.utils;

/**
 * 接口统一状态码常量
 * 200 业务操作成功
 * 1xxx 登录会话相关错误
 * 4xxx 参数/业务校验不通过
 * 5xxx 服务器、数据库异常
 */
public class Code {
    // 通用成功码
    public static final int SUCCESS = 200;

    // 1xxx 登录会话类
    public static final int NO_LOGIN = 1001;
    public static final int LOGIN_ERR = 1002;
    public static final int PERM_DENY = 1003;


    // 4xxx 参数校验、业务规则错误
    public static final int PARAM_ERROR = 4001;    // 参数格式错误、参数非法、业务规则校验失败（最常用）
    public static final int NOT_FOUND = 4002;      // 资源不存在：记录不存在、记录找不到
    public static final int DUPLICATE = 4003;     // 重复数据：名称重复、唯一键冲突

    // 5xxx 服务端异常
    public static final int SERVER_ERROR = 5001;
}