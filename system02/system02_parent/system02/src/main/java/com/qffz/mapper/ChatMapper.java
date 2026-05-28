package com.qffz.mapper;

import com.qffz.pojo.Message;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMapper {
    @Insert("insert into message(user_id,user_name,user_content,robot_content,send_time) values" +
            "(#{userId},#{userName},#{userContent},#{robotContent},#{sendTime})")
    void add(Message message);
}
