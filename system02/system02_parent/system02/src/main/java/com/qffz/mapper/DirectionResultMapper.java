package com.qffz.mapper;

import com.qffz.pojo.DirectionResult;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DirectionResultMapper {
    @Insert("insert into direction_result(user_id,user_name,conversation_json,result_json,reason,create_time) values" +
            "(#{userId},#{userName},#{conversationJson},#{resultJson},#{reason},#{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void add(DirectionResult result);

    @Select("select id,user_id,user_name,conversation_json,result_json,reason,create_time from direction_result where user_id = #{userId} order by create_time desc")
    List<DirectionResult> listByUserId(Integer userId);
}
