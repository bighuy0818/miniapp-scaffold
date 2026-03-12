package com.miniapp.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信工具类
 */
@Component
public class WeChatUtil {

    private static final Logger log = LoggerFactory.getLogger(WeChatUtil.class);

    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.secret}")
    private String secret;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";
    private static final String GET_PHONE_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=%s";

    /**
     * 通过 code 获取 session (openid, unionid, session_key)
     */
    public Map<String, String> code2Session(String code) {
        try {
            String url = String.format(CODE2SESSION_URL, appid, secret, code);
            String response = restTemplate.getForObject(url, String.class);
            
            log.info("WeChat code2Session response: {}", response);
            
            JsonNode jsonNode = objectMapper.readTree(response);
            
            if (jsonNode.has("errcode") && jsonNode.get("errcode").asInt() != 0) {
                String errmsg = jsonNode.has("errmsg") ? jsonNode.get("errmsg").asText() : "未知错误";
                throw new RuntimeException("微信登录失败: " + errmsg);
            }
            
            Map<String, String> result = new HashMap<>();
            result.put("openid", jsonNode.has("openid") ? jsonNode.get("openid").asText() : null);
            result.put("unionid", jsonNode.has("unionid") ? jsonNode.get("unionid").asText() : null);
            result.put("session_key", jsonNode.has("session_key") ? jsonNode.get("session_key").asText() : null);
            
            return result;
        } catch (Exception e) {
            log.error("微信 code2Session 失败", e);
            throw new RuntimeException("微信登录失败: " + e.getMessage());
        }
    }

    /**
     * 获取手机号 (需要 access_token)
     * 注意: 获取手机号需要使用微信服务器返回的 access_token
     */
    public String getPhoneNumber(String accessToken, String phoneCode) {
        try {
            String url = String.format(GET_PHONE_URL, accessToken);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("code", phoneCode);
            
            String response = restTemplate.postForObject(url, requestBody, String.class);
            log.info("WeChat getPhoneNumber response: {}", response);
            
            JsonNode jsonNode = objectMapper.readTree(response);
            
            if (jsonNode.has("errcode") && jsonNode.get("errcode").asInt() != 0) {
                String errmsg = jsonNode.has("errmsg") ? jsonNode.get("errmsg").asText() : "未知错误";
                throw new RuntimeException("获取手机号失败: " + errmsg);
            }
            
            if (jsonNode.has("phone_info")) {
                JsonNode phoneInfo = jsonNode.get("phone_info");
                return phoneInfo.has("phoneNumber") ? phoneInfo.get("phoneNumber").asText() : null;
            }
            
            return null;
        } catch (Exception e) {
            log.error("获取手机号失败", e);
            throw new RuntimeException("获取手机号失败: " + e.getMessage());
        }
    }
}
