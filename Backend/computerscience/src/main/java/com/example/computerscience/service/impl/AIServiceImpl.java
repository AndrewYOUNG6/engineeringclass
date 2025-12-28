package com.example.computerscience.service.impl;

import com.example.computerscience.service.AIService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AIServiceImpl implements AIService {

    private static final Logger logger = LoggerFactory.getLogger(AIServiceImpl.class);

    @Value("${ai.qwen.api-key}")
    private String apiKey;

    @Value("${ai.qwen.model}")
    private String modelName;

    @Value("${ai.qwen.api-url}")
    private String apiUrl;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AIServiceImpl() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String analyzeQuestion(String questionContent, String options, String userAnswer, String correctAnswer) {
        try {
            // Construct the system and user prompts
            String systemPrompt = "你是一个专业的考研辅导老师，擅长深入浅出地讲解计算机考研题目（数据结构、操作系统、计网、组原等）。你的解析风格亲切、逻辑严密，能够一针见血地指出考点和陷阱。";

            String userPrompt = String.format(
                    "请对以下题目进行深度解析：\n\n" +
                            "【题目内容】：%s\n" +
                            "【选项】：%s\n" +
                            "【用户答案】：%s (请根据此判断用户是否答错，若答错需重点分析错误原因)\n" +
                            "【正确答案】：%s\n\n" +
                            "请严格按照以下 Markdown 格式输出解析，不包含其他废话：\n\n" +
                            "### 🧠 核心考点\n" +
                            "（用一句话概括本题考察的知识点）\n\n" +
                            "### 📝 详细解析\n" +
                            "（逐步分析题目逻辑，详细解释正确选项的推导过程，并说明其他选项为什么错误）\n\n" +
                            "### 💡 易错点拨\n" +
                            "（指出此题常见的陷阱，或者用户选择错误答案的可能原因）\n\n" +
                            "### 📚 拓展提升\n" +
                            "（可选：相关的公式、定理或记忆口诀）",
                    questionContent,
                    options != null ? options : "无（非选择题）",
                    userAnswer != null ? userAnswer : "未作答",
                    correctAnswer);

            // Construct Request Body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);

            Map<String, Object> input = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();

            Map<String, String> sysMsg = new HashMap<>();
            sysMsg.put("role", "system");
            sysMsg.put("content", systemPrompt);
            messages.add(sysMsg);

            Map<String, String> usrMsg = new HashMap<>();
            usrMsg.put("role", "user");
            usrMsg.put("content", userPrompt);
            messages.add(usrMsg);

            input.put("messages", messages);
            requestBody.put("input", input);

            // Text generation parameters
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("result_format", "text");
            requestBody.put("parameters", parameters);

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            logger.info("Sending request to Qwen AI: {}", apiUrl);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);

                // Parse Qwen response structure
                // Response format: { "output": { "text": "..." }, "usage": { ... },
                // "request_id": "..." }
                Map<String, Object> output = (Map<String, Object>) responseMap.get("output");
                if (output != null && output.containsKey("text")) {
                    return (String) output.get("text");
                } else {
                    logger.error("Invalid response from AI: {}", response.body());
                    return "AI 解析返回格式异常，请稍后再试。";
                }
            } else {
                logger.error("AI API Error: Status={}, Body={}", response.statusCode(), response.body());
                return "AI 服务暂时不可用 (" + response.statusCode() + ")：" + response.body();
            }

        } catch (Exception e) {
            logger.error("Exception during AI analysis", e);
            return "AI 解析发生错误：" + e.getMessage();
        }
    }
}
