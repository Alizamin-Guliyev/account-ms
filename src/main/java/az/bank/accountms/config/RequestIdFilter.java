package az.bank.accountms.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * X-Request-Id başlığını oxuyur (payment-ms-in Feign interceptor-u göndərir), MDC-yə qoyur və log-a yazır.
 * Security filter-lərindən əvvəl işləyir ki, 401/403 halları da eyni id ilə log-lansın.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Request-Id";
    public static final String MDC_KEY = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String requestId = request.getHeader(HEADER);
        if (!StringUtils.hasText(requestId)) {
            requestId = UUID.randomUUID().toString();
        }
        MDC.put(MDC_KEY, requestId);
        response.setHeader(HEADER, requestId);
        try {
            log.info("--> {} {} X-Request-Id={}", request.getMethod(), request.getRequestURI(), requestId);
            chain.doFilter(request, response);
            log.info("<-- {} {} status={} X-Request-Id={}",
                    request.getMethod(), request.getRequestURI(), response.getStatus(), requestId);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
