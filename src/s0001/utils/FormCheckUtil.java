package s0001.utils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 表单统一校验工具类
 * 设计特性：批量收集全部校验错误，不中断执行，一次性返回所有错误给前端
 * 支持：必填非空校验、可选字段校验、字符串长度、整数、日期 yyyy-MM-dd、固定字符串枚举值校验
 */
public class FormCheckUtil {
    /**
     * 存储本次表单校验产生的所有错误提示文本
     */
    private final List<String> errorMsgList;
    /**
     * 全局统一日期格式化模板 yyyy-MM-dd
     */
    private static final String DATE_PATTERN;
    /**
     * 全局静态日期格式化对象，严格校验日期合法性（禁止2月30日等非法日期）
     */
    private static final SimpleDateFormat DATE_FORMAT;

    static {
        DATE_PATTERN = "yyyy-MM-dd";
        DATE_FORMAT = new SimpleDateFormat(DATE_PATTERN);
        DATE_FORMAT.setLenient(false);
    }

    /**
     * 无参构造方法，初始化错误消息集合
     */
    public FormCheckUtil() {
        errorMsgList = new ArrayList<>();
    }

    /**
     * 获取本次校验收集到的全部错误信息列表
     * @return 存储错误提示的字符串集合，空集合代表无校验错误
     */
    public List<String> getErrorList() {
        return errorMsgList;
    }

    /**
     * 判断本次表单校验是否存在错误
     * @return true 存在校验错误；false 所有参数校验通过
     */
    public boolean hasError() {
        return !errorMsgList.isEmpty();
    }

    /**
     * 清空错误消息集合，复用工具对象执行下一次表单校验
     */
    public void clear() {
        errorMsgList.clear();
    }

    /**
     * 内部私有方法：统一将错误提示存入集合
     * @param msg 校验失败的提示文本
     */
    private void addError(String msg) {
        errorMsgList.add(msg);
    }

    // ===================== 必填：单独非空校验 =====================
    /**
     * 必填项非空校验，空/全空格直接报错
     * @param val 待校验字符串
     * @param fieldName 字段中文名称
     */
    public void notBlank(String val, String fieldName) {
        if (val == null || val.trim().isEmpty()) {
            addError(fieldName + "不能为空");
        }
    }

    // ===================== 必填：字符串（非空+长度） =====================
    public void length(String val, int min, int max, String fieldName) {
        if (val == null || val.trim().isEmpty()) {
            addError(fieldName + "不能为空");
            return;
        }
        int realLength = val.trim().length();
        if (realLength < min || realLength > max) {
            addError(fieldName + "长度需在" + min + "~" + max + "位之间");
        }
    }

    // ===================== 可选：字符串（允许空，有值校验长度） =====================
    public void optStr(String val, int min, int max, String fieldName) {
        if (val == null || val.trim().isEmpty()) {
            return;
        }
        int realLength = val.trim().length();
        if (realLength < min || realLength > max) {
            addError(fieldName + "长度需在" + min + "~" + max + "位之间");
        }
    }

    // ===================== 【新增】固定可选字符串校验（枚举值） =====================
    /**
     * 必填限定字符串：不能为空，且值必须在给定可选范围内
     * 示例：checkEnumStr(gender, "性别", "男", "女")
     * @param val 待校验值
     * @param fieldName 字段中文名
     * @param options 允许的合法值数组
     */
    public void checkEnumStr(String val, String fieldName, String... options) {
        // 1. 必填先判空
        String realVal = val == null ? "" : val.trim();
        if (realVal.isEmpty()) {
            addError(fieldName + "不能为空");
            return;
        }
        // 2. 判断是否匹配任一合法值
        boolean match = false;
        for (String opt : options) {
            if (realVal.equals(opt)) {
                match = true;
                break;
            }
        }
        if (!match) {
            addError(fieldName + "仅允许取值：" + String.join("、", options));
        }
    }

    /**
     * 可选限定字符串：允许为空，有值时必须在给定可选范围内
     * 示例：optEnumStr(status, "订单状态", "待付款", "已发货", "已完成")
     * @param val 待校验值
     * @param fieldName 字段中文名
     * @param options 允许的合法值数组
     */
    public void optEnumStr(String val, String fieldName, String... options) {
        String realVal = val == null ? "" : val.trim();
        // 空值直接放行
        if (realVal.isEmpty()) {
            return;
        }
        // 校验取值范围
        boolean match = false;
        for (String opt : options) {
            if (realVal.equals(opt)) {
                match = true;
                break;
            }
        }
        if (!match) {
            addError(fieldName + "仅允许取值：" + String.join("、", options));
        }
    }

    // ===================== 禁用关键字校验 =====================
    /**
     * 必填字段：不能包含指定禁用文字
     * @param val 待校验字符串
     * @param fieldName 字段名
     * @param banWords 禁用文字/字符，可变参数
     */
    public void checkBanWord(String val, String fieldName, String... banWords) {
        // 先执行必填非空校验
        notBlank(val, fieldName);
        String realVal = val.trim();
        // 遍历禁用词，只要包含任意一个就报错
        for (String word : banWords) {
            if (realVal.contains(word)) {
                addError(fieldName + "不能包含敏感字：" + String.join("、", banWords));
                break;
            }
        }
    }

    /**
     * 可选字段：有值时不能包含指定禁用文字，空值放行
     * @param val 待校验字符串
     * @param fieldName 字段名
     * @param banWords 禁用文字/字符
     */
    public void optBanWord(String val, String fieldName, String... banWords) {
        if (val == null || val.trim().isEmpty()) {
            return;
        }
        String realVal = val.trim();
        for (String word : banWords) {
            if (realVal.contains(word)) {
                addError(fieldName + "不能包含敏感字：" + String.join("、", banWords));
                break;
            }
        }
    }

    // ===================== 必填：整数 =====================
    public Integer checkInt(String val, String fieldName) {
        if (val == null || val.trim().isEmpty()) {
            addError(fieldName + "不能为空");
            return null;
        }
        Integer targetNum;
        try {
            targetNum = Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            addError(fieldName + "必须填写合法整数");
            return null;
        }
        return targetNum;
    }

    public Integer checkInt(String val, int min, int max, String fieldName) {
        Integer targetNum = checkInt(val, fieldName);
        if (targetNum != null && (targetNum < min || targetNum > max)) {
            addError(fieldName + "取值范围为" + min + "~" + max);
        }
        return targetNum;
    }

    // ===================== 可选：整数 =====================
    public Integer optInt(String val, String fieldName) {
        if (val == null || val.trim().isEmpty()) {
            return null;
        }
        Integer targetNum;
        try {
            targetNum = Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            addError(fieldName + "必须填写合法整数");
            return null;
        }
        return targetNum;
    }

    public Integer optIntWithDefault(String str, String fieldName, int defaultValue) {
        Integer val = optInt(str, fieldName);
        if (this.hasError()) {
            this.getErrorList().clear(); // 清理分页无关错误，不影响其他校验
            return defaultValue;
        }
        return val;
    }

    public Integer optInt(String val, int min, int max, String fieldName) {
        Integer targetNum = optInt(val, fieldName);
        if (targetNum != null && (targetNum < min || targetNum > max)) {
            addError(fieldName + "取值范围为" + min + "~" + max);
        }
        return targetNum;
    }

    // ===================== 必填：金额小数(BigDecimal)校验 =====================
    /**
     * 必填BigDecimal校验，不限制范围、不限小数位
     * @param val 前端字符串
     * @param fieldName 字段中文名
     * @return 解析成功返回BigDecimal，失败返回null并记录错误
     */
    public BigDecimal checkDecimal(String val, String fieldName) {
        if (val == null || val.trim().isEmpty()) {
            addError(fieldName + "不能为空");
            return null;
        }
        BigDecimal num;
        try {
            num = new BigDecimal(val.trim());
        } catch (NumberFormatException e) {
            addError(fieldName + "必须输入合法数值");
            return null;
        }
        return num;
    }

    /**
     * 必填BigDecimal + 范围限制 + 限制最大小数位数
     * @param val 前端字符串
     * @param fieldName 字段中文名
     * @param min 最小值
     * @param max 最大值
     * @param maxScale 允许最大小数位数（如2代表最多两位小数）
     * @return 解析后的BigDecimal
     */
    public BigDecimal checkDecimal(String val, String fieldName,
                                   BigDecimal min, BigDecimal max, int maxScale) {
        BigDecimal num = checkDecimal(val, fieldName);
        if (num == null) {
            return null;
        }
        // 校验小数位数
        if (num.scale() > maxScale) {
            addError(fieldName + "最多允许" + maxScale + "位小数");
        }
        // 校验上下限
        if (num.compareTo(min) < 0) {
            addError(fieldName + "不能小于" + min);
        }
        if (num.compareTo(max) > 0) {
            addError(fieldName + "不能大于" + max);
        }
        return num;
    }

// ===================== 可选：金额小数(BigDecimal)校验 =====================
    /**
     * 可选BigDecimal，空值直接返回null，有值才校验格式
     */
    public BigDecimal optDecimal(String val, String fieldName) {
        if (val == null || val.trim().isEmpty()) {
            return null;
        }
        BigDecimal num;
        try {
            num = new BigDecimal(val.trim());
        } catch (NumberFormatException e) {
            addError(fieldName + "必须输入合法数值");
            return null;
        }
        return num;
    }

    public BigDecimal optDecimal(String val, String fieldName,
                                 BigDecimal min, BigDecimal max, int maxScale) {
        BigDecimal num = optDecimal(val, fieldName);
        if (num == null) {
            return null;
        }
        if (num.scale() > maxScale) {
            addError(fieldName + "最多允许" + maxScale + "位小数");
        }
        if (num.compareTo(min) < 0) {
            addError(fieldName + "不能小于" + min);
        }
        if (num.compareTo(max) > 0) {
            addError(fieldName + "不能大于" + max);
        }
        return num;
    }

    // ===================== 必填日期（不能为空 + 格式合法） =====================
    /**
     * 必填日期校验：不允许为空，同时严格校验 yyyy-MM-dd 合法日期
     * @param val 前端日期字符串
     * @param fieldName 字段中文名称
     * @return 解析成功返回Date；空/格式错误返回null并记录错误
     */
    public Date checkDate(String val, String fieldName) {
        // 第一步：判空，必填字段为空直接报错
        if (val == null || val.trim().isEmpty()) {
            addError(fieldName + "不能为空");
            return null;
        }
        Date parseDate;
        try {
            parseDate = DATE_FORMAT.parse(val.trim());
        } catch (ParseException e) {
            addError(fieldName + "日期格式错误，请使用 yyyy-MM-dd");
            return null;
        }
        return parseDate;
    }

    // ===================== 可选日期（允许为空） =====================
    /**
     * 可选日期字段校验：允许为空，不为空则严格校验yyyy-MM-dd格式
     * @param val 前端传递的日期字符串
     * @param fieldName 字段中文名称
     * @return 解析后的Date对象；空字符串/格式错误返回null，自动记录错误
     */
    public Date optDate(String val, String fieldName) {
        if (val == null || val.trim().isEmpty()) {
            return null;
        }
        Date parseDate;
        try {
            parseDate = DATE_FORMAT.parse(val.trim());
        } catch (ParseException e) {
            addError(fieldName + "日期格式错误，请使用 yyyy-MM-dd");
            return null;
        }
        return parseDate;
    }

    // ===================== 正则表达式校验 =====================
    /**
     * 必填字段正则校验
     * @param val 待校验字符串
     * @param fieldName 字段中文名
     * @param regex 正则表达式
     * @param errorMsg 匹配失败时提示文字
     */
    public void checkRegex(String val, String fieldName, String regex, String errorMsg) {
        // 先做非空
        if (val == null || val.trim().isEmpty()) {
            addError(fieldName + "不能为空");
            return;
        }
        String realVal = val.trim();
        if (!realVal.matches(regex)) {
            addError(errorMsg);
        }
    }

    /**
     * 可选字段正则校验：允许为空；有值才执行正则匹配
     * @param val 待校验字符串
     * @param fieldName 字段中文名
     * @param regex 正则表达式
     * @param errorMsg 匹配失败时提示文字
     */
    public void optRegex(String val, String fieldName, String regex, String errorMsg) {
        if (val == null || val.trim().isEmpty()) {
            return;
        }
        String realVal = val.trim();
        if (!realVal.matches(regex)) {
            addError(errorMsg);
        }
    }
}