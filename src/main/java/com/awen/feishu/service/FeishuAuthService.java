package com.awen.feishu.service;


import com.awen.feishu.config.FeishuProperties;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;


import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class FeishuAuthService {
    private final FeishuProperties props;
    private final RestTemplate restTemplate = new RestTemplate();


    /**
     * 生成前端展示二维码所需的授权URL
     */
    public String buildAuthorizeUrl(String state) {
        String redirect = URLEncoder.encode(props.getRedirectUri(), StandardCharsets.UTF_8);
        return props.getAuthorizeUrl()
                + "?app_id=" + props.getAppId()
                + "&redirect_uri=" + redirect
                + "&state=" + state;
    }


    /**
     * 生成随机状态串
     */
    public String newState() {
        return UUID.randomUUID().toString().replace("-", "");
    }


    /**
     * 用 code 换取 user_access_token + 用户信息
     */
    public AccessTokenResp exchangeToken(String code) {
        Map<String, String> body = Map.of(
                "grant_type", "authorization_code",
                "code", code
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> req = new HttpEntity<>(body, headers);


        ResponseEntity<AccessTokenResp> resp = restTemplate.exchange(
                props.getAccessTokenUrl(), HttpMethod.POST, req, AccessTokenResp.class);
        return resp.getBody();
    }


    /**
     * 通过 user_access_token 获取更多用户信息（可选）
     */
    public UserInfoResp fetchUserInfo(String userAccessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(userAccessToken);
        HttpEntity<Void> req = new HttpEntity<>(headers);
        ResponseEntity<UserInfoResp> resp = restTemplate.exchange(
                props.getUserInfoUrl(), HttpMethod.GET, req, UserInfoResp.class);
        return resp.getBody();
    }


// ================== DTO ==================


    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AccessTokenResp {
        private Integer code; // 0 表示成功
        private String msg;
        private DataNode data;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class DataNode {
            @JsonProperty("access_token")
            private String accessToken;
            @JsonProperty("token_type")
            private String tokenType;
            @JsonProperty("expires_in")
            private Long expiresIn;
            @JsonProperty("refresh_token")
            private String refreshToken;
            @JsonProperty("refresh_expires_in")
            private Long refreshExpiresIn;


            private String name;
            @JsonProperty("en_name")
            private String enName;
            @JsonProperty("avatar_url")
            private String avatarUrl;
            @JsonProperty("open_id")
            private String openId;
            @JsonProperty("union_id")
            private String unionId;
            private String email;
        }
    }


    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UserInfoResp {
        private Integer code;
        private String msg;
        private DataNode data;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class DataNode {
            @JsonProperty("name")
            private String name;
            @JsonProperty("en_name")
            private String enName;
            @JsonProperty("avatar_url")
            private String avatarUrl;
            @JsonProperty("open_id")
            private String openId;
            @JsonProperty("union_id")
            private String unionId;
            private String email;
        }
    }
}