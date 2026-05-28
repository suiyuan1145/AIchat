package com.qffz.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Integer id;
    private String name;
    private String account;
    private String password;
    private Integer age;
    private String gender;
    private String university;
    private String email;
    private String major;
    private String avatarUrl;
    private String robotAvatarUrl;
    private LocalDateTime enterTime;
    private LocalDateTime updateTime;
}
