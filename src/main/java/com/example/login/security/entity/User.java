package com.example.login.security.entity;

import com.example.login.security.dto.LoginRequest;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private int id;

    @Column(name = "loginID")
    private String loginID;

    @Column(name = "password")
    private String password;

    @Column(name = "name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    public User(String loginID, String password, String name, Role role) {
        this.loginID = loginID;
        this.password = password;
        this.name = name;
        this.role = role;
    }


    public User(String loginID, String password, String name) {
        this.loginID = loginID;
        this.password = password;
        this.name = name;
        this.role = Role.ROLE_NORMAL;
    }
}
