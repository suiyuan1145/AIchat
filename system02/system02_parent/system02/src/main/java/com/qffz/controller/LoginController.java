package com.qffz.controller;

import com.qffz.pojo.Result;
import com.qffz.pojo.User;
import com.qffz.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class LoginController {
    @Autowired
    private UserService userService;
    @PostMapping("/login")
    public Result Login(@RequestBody User user){
        if(user.getEmail() != null){
            log.info("用户来注册啦 , {}", user);
            return userService.register(user);
        } else {
            log.info("用户来登录啦 , {}", user);
            return userService.Login(user);
        }
    }
}
