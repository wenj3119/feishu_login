package com.awen.feishu.controller;


import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
public class AuthController {

    private static final String APP_ID = "替换成你的app_id";
    private static final String APP_SECRET = "替换成你的app_secret";
    private static final String REDIRECT_URI = "http://localhost:8080/feishu/callback";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 登录入口：重定向到飞书二维码授权页
    @GetMapping("/feishu/login")
    public void login(HttpServletResponse response) throws Exception {
        String state = "randomState"; // 你可以生成随机字符串并存session防重放
        String url = "https://open.feishu.cn/open-apis/authen/v1/index"
                + "?app_id=" + APP_ID
                + "&redirect_uri=" + URLEncoder.encode(REDIRECT_URI, StandardCharsets.UTF_8)
                + "&state=" + state;
        response.sendRedirect(url);
    }

    // 授权回调
    @GetMapping("/feishu/callback")
    public String callback(String code, String state) throws Exception {
        if (code == null) {
            return "授权失败，缺少 code";
        }

        // 1. 用 code 换 user_access_token
        String tokenUrl = "https://open.feishu.cn/open-apis/authen/v1/access_token";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = "{"
                + "\"grant_type\":\"authorization_code\","
                + "\"code\":\"" + code + "\""
                + "}";

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> resp = restTemplate.postForEntity(tokenUrl, request, String.class);

        JsonNode tokenJson = objectMapper.readTree(resp.getBody());
        if (tokenJson.get("code").asInt() != 0) {
            return "获取 user_access_token 失败：" + resp.getBody();
        }
        String userAccessToken = tokenJson.get("data").get("access_token").asText();

        // 2. 用 user_access_token 获取用户信息
        String userInfoUrl = "https://open.feishu.cn/open-apis/authen/v1/user_info";
        HttpHeaders userHeaders = new HttpHeaders();
        userHeaders.setBearerAuth(userAccessToken);

        HttpEntity<Void> userReq = new HttpEntity<>(userHeaders);
        ResponseEntity<String> userResp = restTemplate.exchange(userInfoUrl, HttpMethod.GET, userReq, String.class);

        JsonNode userJson = objectMapper.readTree(userResp.getBody());
        if (userJson.get("code").asInt() != 0) {
            return "获取用户信息失败：" + userResp.getBody();
        }

        String name = userJson.get("data").get("name").asText();
        String openId = userJson.get("data").get("open_id").asText();

        // 你这里可以写自己的登录逻辑，比如查数据库绑定 openId -> 本地账号
        return "登录成功！用户：" + name + " (open_id=" + openId + ")";
    }
}
