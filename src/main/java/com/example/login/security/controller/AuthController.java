package com.example.login.security.controller;

import com.example.login.security.entity.User;
import com.example.login.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;

    @GetMapping("/test")
    public ResponseEntity<?> test() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println(auth);
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401)
                    .body(new ApiResponse(false, "인증되지 않았습니다."));
        }

        System.out.println("✅ 인증된 요청: " + auth.getName());

        return ResponseEntity.ok(new TestResponse(
                true,
                "인증 성공!",
                auth.getName(),
                auth.getAuthorities().toString()
        ));
    }

    /**
     * 현재 로그인한 사용자 정보 조회
     * JWT 토큰이 있어야 접근 가능
     * GET /auth/me
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401)
                    .body(new ApiResponse(false, "인증되지 않았습니다."));
        }

        String loginID = auth.getName();
        User user = userRepository.findByLoginID(loginID)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        System.out.println("✅ 사용자 정보 조회: " + loginID);

        return ResponseEntity.ok(new UserResponse(
                user.getLoginID(),
                user.getName()
        ));
    }

    private record ApiResponse(boolean success, String message) {}
    private record TestResponse(boolean success, String message, String username, String authorities) {}
    private record UserResponse(String loginID, String name) {}
}