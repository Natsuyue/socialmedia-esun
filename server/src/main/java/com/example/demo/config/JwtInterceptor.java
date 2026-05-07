package com.example.demo.config;

import com.example.demo.util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行 OPTIONS 請求 (為了之後 Vue.js 跨域請求 CORS 做準備)
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 從HTTP Header中取得Authorization欄位
        String authHeader = request.getHeader("Authorization");

        // 檢查是否有帶 Token
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // 擷取Bearer之後的真Token
            try {
                // 呼叫我們的工具來驗證 Token，並解析出 userId
                Long userId = jwtUtils.getUserIdFromToken(token);

                // 把 userId 塞進 request 中，Controller 可以直接用
                request.setAttribute("userId", userId);
                return true; // 驗證成功，放行！
            } catch (Exception e) {
                // Token 過期或被竄改
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"Token 無效或已過期，請重新登入\"}");
                return false;
            }
        }

        // 根本沒帶 Token
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\": \"未經授權，缺少 Token\"}");
        return false;
    }
}