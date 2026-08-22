package com.hrrms.resume.config;

import com.hrrms.common.constant.SystemConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;

@Configuration
public class FeignConfig {

    /**
     * Feign请求拦截器，用于传递请求头
     *
     * 工作原理：
     * 1. 在每次Feign调用前自动执行
     * 2. 从当前HTTP请求中获取用户信息
     * 3. 将用户信息添加到Feign请求的请求头中
     * 4. 确保被调用的服务能够获取到调用者的身份信息
     *
     * 传递的请求头：
     * - X-User-Type: 用户类型（0-HR管理员，1-应聘者）
     * - X-User-Id: 用户ID，用于标识具体的用户
     *
     * @return RequestInterceptor 请求拦截器实例
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            /**
             * 拦截器核心方法，在每次Feign调用前执行
             *
             * @param template Feign请求模板，用于构建HTTP请求
             */
            @Override
            public void apply(RequestTemplate template) {
                // 获取当前HTTP请求的上下文信息
                // RequestContextHolder是Spring提供的工具类，用于在当前线程中存储请求上下文
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

                // 检查是否在Web请求上下文中
                // 如果不在Web请求上下文中（如定时任务、异步任务），attributes会为null
                if (attributes != null) {
                    // 获取当前的HTTP请求对象
                    HttpServletRequest request = attributes.getRequest();

                    // 传递用户类型头
                    // X-User-Type用于标识用户类型：0-HR管理员，1-应聘者
                    // 这个信息对于权限验证非常重要，被调用的服务需要根据用户类型进行权限控制
                    String userType = request.getHeader(SystemConstants.Headers.USER_TYPE);
                    if (userType != null && !hasHeader(template, SystemConstants.Headers.USER_TYPE)) {
                        // 将用户类型添加到Feign请求的请求头中
                        template.header(SystemConstants.Headers.USER_TYPE, userType);
                    }

                    // 传递用户ID头
                    // X-User-Id用于标识具体的用户，便于审计和日志追踪
                    // 在某些业务场景中，需要知道具体是哪个用户发起的操作
                    String userId = request.getHeader(SystemConstants.Headers.USER_ID);
                    if (userId != null && !hasHeader(template, SystemConstants.Headers.USER_ID)) {
                        // 将用户ID添加到Feign请求的请求头中
                        template.header(SystemConstants.Headers.USER_ID, userId);
                    }

                }
            }
        };
    }

    private boolean hasHeader(RequestTemplate template, String headerName) {
        for (Map.Entry<String, Collection<String>> entry : template.headers().entrySet()) {
            if (entry.getKey().toLowerCase(Locale.ROOT).equals(headerName.toLowerCase(Locale.ROOT))
                    && entry.getValue() != null
                    && !entry.getValue().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
