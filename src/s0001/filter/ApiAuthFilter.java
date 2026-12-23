package s0001.filter;

import s0001.model.User;
import s0001.utils.Code;
import s0001.utils.JsonUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

//@WebFilter({"/api/admin/*","/api/user/*"})
public class ApiAuthFilter implements Filter{
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 过滤器初始化，无需额外操作
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        // 1. 获取请求对象、响应对象

        // 2.提取会话中的用户信息

        // 3.判断是否已经登录，如未登录，向前端返回"登录已失效，请重新登录"的JSON响应，退出

        // 4.提取页面路径

        // 5.普通用户访问管理员API，向前端返回"权限不足，仅管理课访问"的JSON响应，退出

        // 6.管理员访问普通用户API，向前端返回"权限不足，仅登录普通用户可访问"的JSON响应，退出

        // 7.其他情况放行

    }

    @Override
    public void destroy() {
        // 过滤器销毁回调，无需额外操作
    }
}
