/**
 * 全局公共JS工具库
 * 适用：网上商店后台管理系统
 * 统一约定：
 * 1. baseUrl 全局后端根地址
 * 2. Code 与后端 Code.java 响应码一一对应
 * 4. $ / $$ 快速DOM选择器
 * 5. 通用分页渲染工具
 * 6. renderTopMenu 顶部导航公共渲染、logout全局注销方法
 */

// ====================== 一、全局基础配置常量 ======================
// 后端服务根地址
const baseUrl = "http://localhost:8080/demo";
axios.defaults.baseURL = baseUrl + "/api";

// 每页5条记录
const PAGE_SIZE = 5;

// 前后端统一业务响应码
const Code = {
    SUCCESS: 200,        // 操作成功
    NO_LOGIN: 1001,      // 未登录/会话过期
    LOGIN_ERR: 1002,     // 账号密码错误
    PERM_DENY: 1003,     // 拒绝访问
    PARAM_ERROR: 4001,   // 参数校验失败
    NOT_FOUND: 4002,     // 资源不存在：记录不存在、记录找不到
    DUPLICATE: 4003,    // 重复数据：名称重复、唯一键冲突
    SERVER_ERROR: 5001  // 服务/数据库异常
};

// ====================== 二、Axios 全局拦截器 ======================
/**
 *  有完成后端 api 授权访问控制的同学，打开此注释，完善代码
 */
axios.interceptors.response.use(resp => {
    const code = resp.data?.code;
    // 未登录或无权访问，跳转到登录页
    if (code === Code.NO_LOGIN) {
        LoginUtil.clear();
        location.replace(baseUrl + "/public/login.html");
    }

    // 已登录无授权用户，根据各自角色跳转到各自的默认页面
    else if (code === Code.PERM_DENY) {
        alert("当前账号无权访问");

        const user = LoginUtil.getUser();

        if (user?.role === "admin") {
            location.replace(baseUrl + "/admin/item.html");
        } else if (user?.role === "user") {
            location.replace(baseUrl + "/user/index.html");
        } else {
            location.replace(baseUrl + "/public/login.html");
        }
    }
    // 其他放行
    return resp;
});


/**
 * 登录状态工具类（极简基础版）
 * 仅提供存储、读取、登出核心能力，角色/字段判断交给业务代码
 */
const LoginUtil = {
    /**
     * 保存登录用户到会话存储
     * @param {Object} user 登录接口返回用户对象
     */
    save(user) {
        sessionStorage.setItem("loginUser", JSON.stringify(user));
    },

    /**
     * 清除本地登录缓存
     */
    clear() {
        sessionStorage.removeItem("loginUser");
    },

    /**
     * 获取登录用户，解析失败自动清脏数据
     * @returns {Object|null} 登录用户/未登录返回null
     */
    getUser() {
        const str = sessionStorage.getItem("loginUser");
        try {
            return str ? JSON.parse(str) : null;
        } catch (e) {
            this.clear();
            return null;
        }
    },

    /**
     * 登出：确认弹窗、调用注销接口、清Cookie缓存、跳转首页
     * @returns {Promise<void>}
     */
    async logout() {
        const loginUser = this.getUser();
        // 未登录直接终止流程
        if (!loginUser) return;

        // 用户取消退出则不执行清理
        if (!confirm("确认退出当前账号？")) return;

        try {
            const resp = await axios.post("/public/logout");
            const res = resp.data;
            // 非正常注销打印警告日志
            if (res.code !== Code.SUCCESS && res.code !== Code.NO_LOGIN) {
                console.warn("注销接口业务异常：", res.msg);
            }
        } catch (err) {
            // 网络/服务端异常捕获
            console.error("注销接口请求失败：", err);
        }

        // 统一清理会话Cookie、本地缓存，跳转首页
        document.cookie = "JSESSIONID=; Max-Age=0; path=/;";
        this.clear();
        location.href = baseUrl;
    }
};

// ====================== 三、DOM 快速选择工具 ======================
/**
 * 根据id获取单个DOM元素
 * @param {string} id 元素id
 * @returns {HTMLElement|null}
 */
function $(id) {
    return document.getElementById(id);
}

/**
 * 根据CSS选择器获取单个DOM元素
 * @param {HTMLElement|null} selector css选择器
 */
function $$(selector,obj = document) {
    return obj.querySelector(selector);
}

// ====================== 四、通用业务工具：分页组件 ======================
/**
 * 分页栏公共渲染函数
 * @param {Object} page 分页数据 {pageNo, prevPage, nextPage, totalPage, totalCount}
 * @param {string} callback 翻页执行的页面加载函数名字符串
 */
function renderPageBar(page, callback) {
    const pageBar = $("page-bar");
    pageBar.innerHTML = `
        <button onclick="${callback}(1)">首页</button>
        <button onclick="${callback}(${page.prevPage})">上一页</button>
        <span>第${page.pageNo}页 / 共${page.totalPage}页 总计${page.totalCount}条</span>
        <button onclick="${callback}(${page.nextPage})">下一页</button>
        <button onclick="${callback}(${page.totalPage})">末页</button>
    `;
}

// ====================== 五、页面公共布局函数：顶部导航、注销 ======================
/**
 * 渲染顶部固定导航菜单，所有后台业务页面统一调用
 * 菜单规划：商品管理、订单管理、分类管理、客户管理、用户管理、注销登录
 */
// 如果需要根据登录用户的不同角色，展示不同菜单，请参考《5.4综合案例-访问控制.ppt》自行调整
function renderTopMenu() {
    const topMenu = $("top-menu");
    if (!topMenu) return;

    const user = LoginUtil.getUser();
    // 先判断是否登录，再访问 user.role。
    if (!user || !["admin", "user"].includes(user.role)) {
        topMenu.innerHTML = '<a href="../public/login.html">登录</a>';
        return;
    }

    topMenu.textContent = "欢迎您，" + user.username + " ";
    if (user.role === "admin") {
        topMenu.insertAdjacentHTML("beforeend", `
            <a href="../admin/item.html">商品管理</a>
            <a href="../admin/user.html">用户管理</a>
        `);
    } else {
        topMenu.insertAdjacentHTML("beforeend", `
            <a href="../user/index.html#profile">个人资料</a>
            <a href="../user/index.html#password">修改密码</a>
        `);
    }
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = "注销登录";
    button.onclick = () => LoginUtil.logout();
    topMenu.append(button);

}