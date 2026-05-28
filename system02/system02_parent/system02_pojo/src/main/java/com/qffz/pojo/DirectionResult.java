package com.qffz.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DirectionResult {
    private Long id;
    private Integer userId;
    private String userName;
    private String conversationJson;
    private String resultJson;
    private String reason;
    private LocalDateTime createTime;
}
