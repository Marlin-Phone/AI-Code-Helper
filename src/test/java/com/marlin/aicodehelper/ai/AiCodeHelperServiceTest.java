package com.marlin.aicodehelper.ai;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiCodeHelperServiceTest {

    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Test
    void chat(){
        String result = aiCodeHelperService.chat("你好，我是程序员marlin，你是谁？");
        System.out.println(result);
    }

    @Test
    void chatWithMemory(){
        String result1 = aiCodeHelperService.chat("我是Marlin");
        System.out.println(result1);
        String result2 = aiCodeHelperService.chat("你还记得我吗？");
        System.out.println(result2);
    }

    @Test
    void chatForReport(){
        String userMessage = "你好，我是程序员marlin，java初级程序员，帮我指定学习报告。";
        AiCodeHelperService.Report report = aiCodeHelperService.chatForReport(userMessage);
//        System.out.println("报告名称：" + report.name());
//        System.out.println("建议列表：");
//        for (String suggestion : report.suggestionList()) {
//            System.out.println("- " + suggestion);
//        }
        System.out.println(report);
    }

    @Test
    void chatWithRag(){
        String userMessage = "你好，我是程序员marlin，怎么学习Maven？";
        String result = aiCodeHelperService.chat(userMessage);
        System.out.println(result);
    }

    @Test
    void chatWithTools() {
        String userMessage = "告诉我牛客的主页面信息有哪些？请查询官网（https://nowcoder.com）信息后告诉我。";
        String result = aiCodeHelperService.chat(userMessage);
        System.out.println(result);
    }

    @Test
    void chatWithMcp() {
        // 使用 MCP 中的 echo 工具进行测试（假设 server-everything 包含该工具）
        String userMessage = "请查看陕西科技大学的相关信息";
        String result = aiCodeHelperService.chat(userMessage);
        System.out.println(result);
    }
}