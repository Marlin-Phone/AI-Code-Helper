package com.marlin.aicodehelper.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class InterviewQuestionTool {

    @Tool("Scrape and extract content from a specified URL. Use this tool to get real-time information from web pages, such as interview questions, articles, or page summaries. (从指定的 URL 网页中爬取并提取内容，用于获取面试题、文章或页面摘要等实时信息)")
    public String scrapeInterviewQuestions(@P("The full URL of the web page to be scraped (要爬取的完整网页 URL)") String url) {
        try {
            // 使用 Jsoup 连接 URL 并获取文档
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                    .timeout(10000)
                    .get();

            // 移除不需要的元素
            doc.select("script, style, nav, footer, header, noscript").remove();

            StringBuilder content = new StringBuilder();
            content.append("标题: ").append(doc.title()).append("\n\n");

            // 提取题目和答案相关的标签内容
            Elements elements = doc.select("h1, h2, h3, h4, p, li");
            for (Element element : elements) {
                String text = element.text().trim();
                if (!text.isEmpty()) {
                    content.append(text).append("\n");
                }
            }

            return content.toString();
        } catch (IOException e) {
            return "抓取网页失败: " + e.getMessage();
        }
    }
}