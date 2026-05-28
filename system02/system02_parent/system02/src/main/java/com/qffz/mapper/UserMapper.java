package com.qffz.mapper;

import com.qffz.pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    @Select("select id, account, password, name, age, gender, university, email, major, avatar_url, robot_avatar_url, enter_time, update_time from user where account = #{account}")
    User getAccount(User user);

    @Select("select id, password, name, age, gender, university, email, major, avatar_url, robot_avatar_url, enter_time, update_time from user where password = #{password}")
    User getPassword(User user);

    @Select("select id, account, name, age, gender, university, email, major, avatar_url, robot_avatar_url, enter_time, update_time from user where id = #{id}")
    User getById(Integer id);

    @Insert("insert into user(name, account, password, email) values" +
            "(#{name}, #{account}, #{password}, #{email})")
    void add(User user);

    @Update("update user set avatar_url = #{avatarUrl}, update_time = now() where id = #{id}")
    void updateAvatar(User user);

    @Update("update user set robot_avatar_url = #{robotAvatarUrl}, update_time = now() where id = #{id}")
    void updateRobotAvatar(User user);

    @Update("update user set name = #{name}, age = #{age}, gender = #{gender}, university = #{university}, email = #{email}, major = #{major}, update_time = now() where id = #{id}")
    void updateProfile(User user);
}
