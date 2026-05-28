package com.qffz.service.Impl;

import com.qffz.mapper.UserMapper;
import com.qffz.pojo.Login;
import com.qffz.pojo.Result;
import com.qffz.pojo.User;
import com.qffz.service.UserService;
import com.qffz.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Override
    public Result Login(User user) {
        User user1 = userMapper.getAccount(user);
        if(user1 == null){
            return Result.error("笨笨user,你还没注册过呢~");
        }else if(!user1.getPassword().equals(user.getPassword())){
            return Result.error("密码错误~");
        }else{
            Map<String,Object> userMap = new HashMap<>();
            userMap.put("id",user1.getId());
            userMap.put("name",user1.getName());
            String jwt = JwtUtil.generateJwt(userMap);
            Login login = new Login(user1.getId(), user1.getName(), jwt);
            return Result.success(login);
        }
    }
    @Override
    public Result register(User user) {
        String validationMessage = validateRegister(user);
        if (validationMessage != null) {
            return Result.error(validationMessage);
        }
        User user1 = userMapper.getAccount(user);
        if(user1 == null){
            user.setEnterTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.add(user);
            user1 = userMapper.getAccount(user);
            Map<String,Object> userMap = new HashMap<>();
            userMap.put("id",user1.getId());
            userMap.put("name",user1.getName());
            String jwt = JwtUtil.generateJwt(userMap);
            Login login = new Login(user1.getId(), user1.getName(), jwt);
            return Result.success(login);
        } else {
            return Result.error("用户已存在~");
        }
    }

    @Override
    public Result profile(Integer id) {
        if (id == null) {
            return Result.error("用户ID不能为空");
        }
        User user = userMapper.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @Override
    public Result updateAvatar(User user) {
        if (user.getId() == null) {
            return Result.error("用户ID不能为空");
        }
        if (user.getAvatarUrl() == null || user.getAvatarUrl().isBlank()) {
            return Result.error("头像不能为空");
        }
        userMapper.updateAvatar(user);
        return profile(user.getId());
    }

    @Override
    public Result updateRobotAvatar(User user) {
        if (user.getId() == null) {
            return Result.error("用户ID不能为空");
        }
        if (user.getRobotAvatarUrl() == null || user.getRobotAvatarUrl().isBlank()) {
            return Result.error("机器人头像不能为空");
        }
        userMapper.updateRobotAvatar(user);
        return profile(user.getId());
    }

    @Override
    public Result updateProfile(User user) {
        if (user.getId() == null) {
            return Result.error("用户ID不能为空");
        }
        String validationMessage = validateProfile(user);
        if (validationMessage != null) {
            return Result.error(validationMessage);
        }
        userMapper.updateProfile(user);
        return profile(user.getId());
    }

    private String validateRegister(User user) {
        if (user.getAccount() == null || !user.getAccount().matches("^[A-Za-z0-9_]{3,20}$")) {
            return "账号格式不符合：请输入3-20位字母、数字或下划线";
        }
        if (user.getPassword() == null || user.getPassword().length() < 6 || user.getPassword().length() > 32) {
            return "密码格式不符合：请输入6-32位密码";
        }
        String profileMessage = validateProfile(user);
        if (profileMessage != null) {
            return profileMessage;
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return null;
        }
        return user.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") ? null : "邮箱格式不符合";
    }

    private String validateProfile(User user) {
        if (user.getName() == null || !user.getName().matches("^[\\u4e00-\\u9fa5A-Za-z0-9_]{2,20}$")) {
            return "昵称格式不符合：请输入2-20位中文、字母、数字或下划线";
        }
        if (user.getAge() != null && (user.getAge() < 1 || user.getAge() > 120)) {
            return "年龄格式不符合：请输入1-120之间的数字";
        }
        if (user.getGender() != null && !user.getGender().isBlank()
                && !user.getGender().matches("^(男|女|保密|male|female|unknown)$")) {
            return "性别格式不符合：请输入男、女或保密";
        }
        if (user.getUniversity() != null && user.getUniversity().length() > 64) {
            return "学校格式不符合：最多64个字符";
        }
        if (user.getMajor() != null && user.getMajor().length() > 64) {
            return "专业格式不符合：最多64个字符";
        }
        if (user.getEmail() != null && !user.getEmail().isBlank()
                && !user.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "邮箱格式不符合";
        }
        return null;
    }
}
