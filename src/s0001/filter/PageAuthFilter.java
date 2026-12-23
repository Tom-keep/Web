package s0001.filter;

import s0001.model.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

//@WebFilter({"/admin/*","/user/*"})
public class PageAuthFilter implements Filter{
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 过滤器初始化，无需额外操作
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        // 1. 获取请求对象、响应对象

        // 2.提取会话中的用户信息

        // 3.获取应用上下文路径

        // 4.如未登录，跳转登录页,退出

        // 5.提取页面路径

        // 6.普通用户访问管理员页面，跳会员中心首页，退出

        // 7.管理员访问用户页面，跳管理员首页，退出

        // 8.其他放行（管理员访问管理员页面、登录用户访问会员中心）

    }

    @Override
    public void destroy() {
        // 过滤器销毁回调，无需额外操作
    }
}
