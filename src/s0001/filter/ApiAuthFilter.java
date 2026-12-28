package s0001.filter;

import s0001.model.User;
import s0001.utils.Code;
import s0001.utils.JsonUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter({"/api/admin/*","/api/user/*"})
public class ApiAuthFilter implements Filter{
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 过滤器初始化，无需额外操作
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        // 1. 获取请求对象、响应对象
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        // 2.提取会话中的用户信息
        HttpSession session = req.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute("loginUser");
        // 3.判断是否已经登录，如未登录，向前端返回"登录已失效，请重新登录"的JSON响应，退出
        if (loginUser == null) {
            JsonUtil.fail(resp, Code.NO_LOGIN, "登录已失效，请重新登录");
            return;
        }
        // 4.提取页面路径
        String path = req.getServletPath();
        String role = loginUser.getRole();
        // 5.普通用户访问管理员API，向前端返回"权限不足，仅管理课访问"的JSON响应，退出
        boolean adminApi = path.equals("/api/admin") || path.startsWith("/api/admin/");
        if (adminApi && !"admin".equals(role)) {
            JsonUtil.fail(resp, Code.PERM_DENY, "权限不足，仅管理员可访问");
            return;
        }
        // 6.管理员访问普通用户API，向前端返回"权限不足，仅登录普通用户可访问"的JSON响应，退出
        boolean userApi = path.equals("/api/user") || path.startsWith("/api/user/");
        if (userApi && !role.equals("user")) {
            JsonUtil.fail(resp, Code.PERM_DENY, "权限不足，仅登录普通用户可访问");
            return;
        }
        // 7.其他情况放行
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 过滤器销毁回调，无需额外操作
    }
}
