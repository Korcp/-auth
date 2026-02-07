package com.example.login.security.service;

import com.example.login.security.entity.User;
import com.example.login.security.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class UserServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String loginID) throws UsernameNotFoundException {

        User user = userRepository.findByLoginID(loginID)
                .orElseThrow(() -> {
                    System.out.println("사용자를 찾을 수 없음: " + loginID);
                    return new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + loginID);
                });

        return new org.springframework.security.core.userdetails.User(
                user.getLoginID(),
                user.getPassword(),  // 암호화된 비밀번호
                new ArrayList<>()    // 권한 목록 (일단 비워둠)
        );
    }
}
