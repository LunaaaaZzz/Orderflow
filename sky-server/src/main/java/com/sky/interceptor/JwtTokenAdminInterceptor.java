package com.sky.interceptor;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.exception.BusinessException;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * jwt interceptor for token validation
 */
@Component
@Slf4j
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * Validate jwt
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //Check whether the intercepted handler is a Controller method or another resource
        if (!(handler instanceof HandlerMethod)) {
            //Not a dynamic method, let it through
            return true;
        }

        //1. Get the token from the request header
        String token = request.getHeader(jwtProperties.getAdminTokenName());

        //2. Validate the token
        try {
            log.info("Validate jwt: {}", token);
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            Long empId = Long.valueOf(claims.get(JwtClaimsConstant.EMP_ID).toString());
            BaseContext.setCurrentId(empId);  // Save the current employee id in the ThreadLocal
            log.info("Current employee id: {}", empId);
            //3. Valid, let it through
            return true;
        } catch (ExpiredJwtException e) {
            throw new BusinessException("token has expired");
        } catch (Exception e){
            throw new BusinessException("token is invalid");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        log.info("Clearing ThreadLocal of thread: " + Thread.currentThread().getId());
        BaseContext.removeCurrentId(); // Clear to avoid memory leaks
    }
}
