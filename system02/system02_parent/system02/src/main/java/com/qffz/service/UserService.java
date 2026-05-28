package com.qffz.service;

import com.qffz.pojo.Result;
import com.qffz.pojo.User;

public interface UserService {
    Result Login(User user);

    Result register(User user);

    Result profile(Integer id);

    Result updateProfile(User user);

    Result updateAvatar(User user);

    Result updateRobotAvatar(User user);
}
