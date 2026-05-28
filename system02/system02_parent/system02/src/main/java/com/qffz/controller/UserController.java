package com.qffz.controller;

import com.qffz.pojo.Result;
import com.qffz.pojo.User;
import com.qffz.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public Result profile(@PathVariable Integer id) {
        return userService.profile(id);
    }

    @PostMapping("/avatar")
    public Result updateAvatar(@RequestBody User user) {
        return userService.updateAvatar(user);
    }

    @PostMapping("/robot/avatar")
    public Result updateRobotAvatar(@RequestBody User user) {
        return userService.updateRobotAvatar(user);
    }

    @PostMapping("/profile")
    public Result updateProfile(@RequestBody User user) {
        return userService.updateProfile(user);
    }
}
