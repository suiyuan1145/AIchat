package com.qffz.service.Impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.qffz.mapper.ChatMapper;
import com.qffz.mapper.DirectionResultMapper;
import com.qffz.pojo.DirectionResult;
import com.qffz.pojo.Message;
import com.qffz.pojo.Result;
import com.qffz.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {
    @Autowired
    private ChatMapper chatMapper;
    @Autowired
    private DirectionResultMapper directionResultMapper;
    @Value("${ai.chat.url:http://127.0.0.1:8000/chat}")
    private String chatUrl;

    @Value("${ai.judge.url:http://127.0.0.1:8000/judge}")
    private String judgeUrl;

    @Value("${ai.chat.system-prompt:你是一个耐心、专业的教育聊天助手。请用中文回答用户问题。}")
    private String systemPrompt;

    public Result answer(Message question){
        if (question.getUserContent() == null || question.getUserContent().isBlank()) {
            return Result.error("提问内容不能为空");
        }

        question.setSendTime(LocalDateTime.now());
        try {
            String userPrompt = buildUserPrompt(question);
            String requestBody = """
                    {"messages":[{"role":"system","content":"%s"},{"role":"user","content":"%s"}],"max_tokens":512,"temperature":0.7}
                    """.formatted(jsonEscape(buildSystemPrompt()), jsonEscape(userPrompt)).trim();
            HttpResponse responseBody = postJson(chatUrl, requestBody);
            if (!responseBody.success()) {
                return Result.error("AI模型服务调用失败，HTTP " + responseBody.statusCode + ": " + responseBody.body);
            }

            JSONObject response = JSON.parseObject(responseBody.body);
            String modelContent = response == null ? null : response.getString("reply");
            JSONObject structuredReply = parseStructuredReply(modelContent);
            String reply = structuredReply.getString("reply");
            if (reply == null || reply.isBlank()) {
                return Result.error("AI模型没有返回有效回答");
            }

            question.setRobotContent(reply);
            question.setOptions(extractOptions(structuredReply));
            chatMapper.add(question);
            return Result.success(question);
        } catch (IOException e) {
            return Result.error("AI模型服务调用失败，请确认本地模型服务已启动: " + e.getMessage());
        }
    }

    @Override
    public Result judge(String requestBody) {
        try {
            HttpResponse response = postJson(judgeUrl, requestBody);
            if (!response.success()) {
                return Result.error("AI方向判断失败，HTTP " + response.statusCode + ": " + response.body);
            }
            JSONObject result = JSON.parseObject(response.body);
            JSONObject request = JSON.parseObject(requestBody);
            DirectionResult directionResult = new DirectionResult();
            directionResult.setUserId(request.getInteger("userId"));
            directionResult.setUserName(request.getString("userName"));
            JSONArray messages = request.getJSONArray("messages");
            directionResult.setConversationJson(messages == null ? "[]" : messages.toJSONString());
            directionResult.setResultJson(result.toJSONString());
            directionResult.setReason(result.getString("reason"));
            directionResult.setCreateTime(LocalDateTime.now());
            directionResultMapper.add(directionResult);
            result.put("resultId", directionResult.getId());
            result.put("createTime", directionResult.getCreateTime().toString());
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("AI方向判断失败，请确认本地模型服务已启动: " + e.getMessage());
        }
    }

    @Override
    public Result history(Integer userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        return Result.success(directionResultMapper.listByUserId(userId));
    }

    private String buildUserPrompt(Message question) {
        String context = question.getConversationContext();
        if (context == null || context.isBlank()) {
            return """
                    用户本轮回答：%s
                    请继续提一个最有信息量的问题，并生成3个学生可能会点击的回答选项。
                    只返回严格JSON，格式为 {"reply":"你的问题","options":["选项1","选项2","选项3"]}。
                    reply不超过80字，options每项不超过20字。
                    """.formatted(question.getUserContent()).trim();
        }
        return """
                已有对话：
                %s

                用户本轮回答：
                %s

                请根据已有信息继续访谈。优先追问兴趣、擅长科目、做事方式、价值偏好、未来工作场景之一；只问一个问题，不要现在给最终方向。
                同时生成3个学生可能会点击的回答选项。
                只返回严格JSON，格式为 {"reply":"你的问题","options":["选项1","选项2","选项3"]}。
                reply不超过80字，options每项不超过20字。
                """.formatted(context, question.getUserContent()).trim();
    }

    private String buildSystemPrompt() {
        return systemPrompt + """

                你必须只返回严格JSON，不要输出任何解释、Markdown或代码块。
                JSON格式必须为：{"reply":"要问学生的一个问题","options":["可能回答1","可能回答2","可能回答3"]}。
                options必须正好3项，应该像学生真实回答，而不是问题。
                """;
    }

    private JSONObject parseStructuredReply(String modelContent) {
        JSONObject fallback = new JSONObject();
        fallback.put("reply", modelContent == null ? "" : modelContent.trim());
        fallback.put("options", new JSONArray());
        if (modelContent == null || modelContent.isBlank()) {
            return fallback;
        }
        try {
            JSONObject parsed = JSON.parseObject(modelContent);
            if (parsed.getString("reply") != null) {
                return parsed;
            }
        } catch (Exception ignored) {
            int start = modelContent.indexOf("{");
            int end = modelContent.lastIndexOf("}");
            if (start >= 0 && end > start) {
                try {
                    JSONObject parsed = JSON.parseObject(modelContent.substring(start, end + 1));
                    if (parsed.getString("reply") != null) {
                        return parsed;
                    }
                } catch (Exception ignoredAgain) {
                    return fallback;
                }
            }
        }
        return fallback;
    }

    private List<String> extractOptions(JSONObject structuredReply) {
        List<String> options = new ArrayList<>();
        JSONArray array = structuredReply.getJSONArray("options");
        if (array == null) {
            return fallbackOptions(structuredReply.getString("reply"));
        }
        for (int i = 0; i < array.size() && options.size() < 3; i++) {
            String option = array.getString(i);
            if (option != null && !option.isBlank()) {
                options.add(option.trim());
            }
        }
        if (options.size() < 3) {
            for (String option : fallbackOptions(structuredReply.getString("reply"))) {
                if (options.size() >= 3) {
                    break;
                }
                if (!options.contains(option)) {
                    options.add(option);
                }
            }
        }
        return options;
    }

    private List<String> fallbackOptions(String reply) {
        List<String> options = new ArrayList<>();
        String text = reply == null ? "" : reply;
        if (text.contains("游戏")) {
            options.add("我喜欢策略游戏");
            options.add("我喜欢竞技游戏");
            options.add("我喜欢剧情游戏");
        } else if (text.contains("科目") || text.contains("擅长")) {
            options.add("我擅长数学");
            options.add("我擅长语文表达");
            options.add("我擅长动手实践");
        } else if (text.contains("工作") || text.contains("环境")) {
            options.add("我喜欢安静环境");
            options.add("我喜欢团队合作");
            options.add("我喜欢自由创造");
        } else {
            options.add("我还不太确定");
            options.add("我想继续了解");
            options.add("我可以举个例子");
        }
        return options;
    }

    private HttpResponse postJson(String url, String requestBody) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        byte[] requestBytes = requestBody.getBytes(StandardCharsets.UTF_8);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("Content-Length", String.valueOf(requestBytes.length));
        connection.setDoOutput(true);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(requestBytes);
        }

        int statusCode = connection.getResponseCode();
        String responseBody;
        if (statusCode >= 200 && statusCode < 300) {
            responseBody = new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } else {
            responseBody = new String(connection.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
        }
        return new HttpResponse(statusCode, responseBody);
    }

    private record HttpResponse(int statusCode, String body) {
        boolean success() {
            return statusCode >= 200 && statusCode < 300;
        }
    }

    private String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
