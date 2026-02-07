package com.example.login.security.filter;


import com.example.login.security.config.JwtUtils;
import com.example.login.security.dto.LoginRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;


import java.io.IOException;


public class LoginAuthFilter extends AbstractAuthenticationProcessingFilter {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JwtUtils jwtUtils;

    public LoginAuthFilter(AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
        super(new AntPathRequestMatcher("/auth/signin", "POST"));
        this.jwtUtils = jwtUtils;
        this.setAuthenticationManager(authenticationManager);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException, ServletException {

        // 요청 본문에서 LoginRequest 추출
        LoginRequest loginRequest = objectMapper.readValue(
                request.getInputStream(), // 요청이 바이트덩어리로 들어오기때문에
                LoginRequest.class // record 형식으로 맞춰서 넣어라
        );

        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        loginRequest.loginID(),
                        loginRequest.password()
                );

        return getAuthenticationManager().authenticate(authToken);
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {

        System.out.println("   인증된 사용자: " + authResult.getName());
        System.out.println("   권한: " + authResult.getAuthorities());

        String jwt = jwtUtils.generateJwtToken(authResult);
        SecurityContextHolder.getContext().setAuthentication(authResult);

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.addHeader("Authorization", "Bearer " + jwt);
        LoginResponse loginResponse = new LoginResponse(
                true,
                "로그인 성공",
                authResult.getName(),
                jwt
        );
        response.getWriter().write(objectMapper.writeValueAsString(loginResponse));
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        LoginResponse loginResponse = new LoginResponse(
                false,
                "로그인 실패: " + failed.getMessage(),
                null,
                null
        );
    }
    private record LoginResponse(
            boolean success,
            String message,
            String username,
            String token
    ) {}
}