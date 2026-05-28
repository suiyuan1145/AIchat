package com.qffz.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    private Integer userId;
    private String userName;
    private String userContent;
    private String robotContent;
    private java.util.List<String> options;
    private String conversationContext;
    private LocalDateTime sendTime;
}
