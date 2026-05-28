package com.qffz.service;

import com.qffz.pojo.Message;
import com.qffz.pojo.Result;

public interface ChatService {
    Result answer(Message question);
    Result judge(String requestBody);
    Result history(Integer userId);
}
