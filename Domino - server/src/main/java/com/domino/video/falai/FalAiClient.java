package com.domino.video.falai;

import com.domino.config.FalAiProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Component
public class FalAiClient {
    private final WebClient webClient;
    private final FalAiProperties properties;

    public FalAiClient(FalAiProperties properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                // 注意：WebClient 的 defaultHeader 如果包含动态值，建议在 build 后或请求时处理
                // 这里 properties.getApiKey() 可能在构造时还未完全注入（虽然是构造函数注入应该没问题）
                // 但为了确保 Key 格式正确，我们打印一下日志（实际生产环境不应打印完整 Key）
                // 另外，Fal.ai 文档要求 header 格式为 "Authorization: Key <your-key-id>:<your-key-secret>"
                // 我们确保这里拼接正确
                .build();
    }

    public FalAiSvdResponse generateVideo(String imageDataUrl) {
        FalAiSvdRequest request = new FalAiSvdRequest(imageDataUrl);
        String apiKey = properties.getApiKey();
        
        // 确保 Key 格式正确，去除可能的空格
        if (apiKey != null) {
            apiKey = apiKey.trim();
        }

        return webClient.post()
                .uri(properties.getSvdEndpoint())
                .header("Authorization", "Key " + apiKey) // 在请求时动态添加 Header，更稳健
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(FalAiSvdResponse.class)
                .block(Duration.ofMillis(properties.getTimeoutMs()));
    }
    
    public byte[] downloadVideo(String videoUrl) {
        return webClient.get()
                .uri(videoUrl)
                .accept(MediaType.parseMediaType("video/mp4"))
                .retrieve()
                .bodyToMono(byte[].class)
                .block(Duration.ofMinutes(2));
    }
}
