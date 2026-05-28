package com.qffz.controller;

import com.qffz.pojo.Message;
import com.qffz.pojo.Result;
import com.qffz.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequestMapping("/chatWindow")
@RestController
public class ChatController {
    @Autowired
    private ChatService chatService;
    @PostMapping
    public Result answer(@RequestBody Message message){
        log.info("用户提问: {}", message.getUserContent());
        return chatService.answer(message);
    }

    @PostMapping("/judge")
    public Result judge(@RequestBody String requestBody){
        log.info("开始判断适合方向");
        return chatService.judge(requestBody);
    }

    @GetMapping("/history/{userId}")
    public Result history(@PathVariable Integer userId) {
        return chatService.history(userId);
    }
}
