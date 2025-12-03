/* This project is licensed under the Mulan PSL v2.
 You can use this software according to the terms and conditions of the Mulan PSL v2.
 You may obtain a copy of Mulan PSL v2 at:
     http://license.coscl.org.cn/MulanPSL2
 THIS SOFTWARE IS PROVIDED ON AN "AS IS" BASIS, WITHOUT WARRANTIES OF ANY KIND, EITHER EXPRESS OR
 IMPLIED, INCLUDING BUT NOT LIMITED TO NON-INFRINGEMENT, MERCHANTABILITY OR FIT FOR A PARTICULAR
 PURPOSE.
 See the Mulan PSL v2 for more details.
 Create: 2025
*/

package com.authcenter.cronjob.ascend;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.common.utils.LogUtil;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GitcodeSigServiceImplTest {

    @InjectMocks
    private GitcodeSigServiceImpl service;

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private Enforcer enforcer;

    @Mock
    private LogUtil logUtil; // 如果 LogUtil 是静态工具类，可忽略 verify；否则需 mock

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 设置 @Value 注入的私有字段
        setPrivateField(service, "sigUrl", "https://datastat.example.com/api/");
        setPrivateField(service, "casbinServiceName", "ascend_gitcode_sig");
    }

    @Test
    void testSyncSig_Success_WithCommittersAndMaintainers() {
        // 构造模拟响应数据
        JSONObject sig1 = new JSONObject();
        sig1.put("name", "compiler");
        sig1.put("committers", new JSONArray().put("user1").put("user2"));
        sig1.put("maintainers", new JSONArray().put("admin1"));

        JSONObject responseBody = new JSONObject();
        responseBody.put("data", new JSONArray().put(sig1));
        JsonNode jsonNode = new JsonNode(responseBody.toString());

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(200);
        when(mockResponse.getBody()).thenReturn(jsonNode);

        // Mock Unirest 静态调用
        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            // Mock Casbin
            when(casbinServiceContext.getService("ascend_gitcode_sig")).thenReturn(enforcer);

            // 模拟策略不存在，允许添加
            when(enforcer.enforce(eq("user1"), eq("sig-compiler"), eq("committer"))).thenReturn(false);
            when(enforcer.enforce(eq("user2"), eq("sig-compiler"), eq("committer"))).thenReturn(false);
            when(enforcer.enforce(eq("admin1"), eq("sig-compiler"), eq("maintainer"))).thenReturn(false);

            when(enforcer.addPolicy(eq("user1"), eq("sig-compiler"), eq("committer"))).thenReturn(true);
            when(enforcer.addPolicy(eq("user2"), eq("sig-compiler"), eq("committer"))).thenReturn(true);
            when(enforcer.addPolicy(eq("admin1"), eq("sig-compiler"), eq("maintainer"))).thenReturn(true);

            // 执行
            service.start();

            // 验证 addPolicy 被正确调用
            verify(enforcer).addPolicy("user1", "sig-compiler", "committer");
            verify(enforcer).addPolicy("user2", "sig-compiler", "committer");
            verify(enforcer).addPolicy("admin1", "sig-compiler", "maintainer");

            // 可选：验证日志（如果 LogUtil 可 mock）
            // verifyStatic(LogUtil.class, times(3)).createLogs(...);
        }
    }

    @Test
    void testSyncSig_HttpStatusNot200() {
        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(500);
        when(mockResponse.getBody()).thenReturn(new JsonNode("{\"error\":\"internal error\"}"));

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            service.start();

            // 验证未调用 Casbin（提前 return）
            verify(casbinServiceContext, never()).getService(anyString());
        }
    }

    @Test
    void testSyncSig_ResponseWithoutDataField() {
        JSONObject responseBody = new JSONObject(); // 无 "data" 字段
        JsonNode jsonNode = new JsonNode(responseBody.toString());

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(200);
        when(mockResponse.getBody()).thenReturn(jsonNode);

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            service.start();

            verify(casbinServiceContext, never()).getService(anyString());
        }
    }

    @Test
    void testSyncSig_EmptyOrBlankGitcodeId_Ignored() {
        JSONObject sig1 = new JSONObject();
        sig1.put("name", "test");
        // 包含空字符串和 null（JSONArray 会转为 "null" 字符串）
        sig1.put("committers", new JSONArray().put("").put("   ").put("valid_user"));

        JSONObject responseBody = new JSONObject();
        responseBody.put("data", new JSONArray().put(sig1));
        JsonNode jsonNode = new JsonNode(responseBody.toString());

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(200);
        when(mockResponse.getBody()).thenReturn(jsonNode);

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            when(casbinServiceContext.getService("ascend_gitcode_sig")).thenReturn(enforcer);
            when(enforcer.enforce(eq("valid_user"), eq("sig-test"), eq("committer"))).thenReturn(false);
            when(enforcer.addPolicy(eq("valid_user"), eq("sig-test"), eq("committer"))).thenReturn(true);

            service.start();

            // 只应调用一次 valid_user
            verify(enforcer).addPolicy("valid_user", "sig-test", "committer");
            // 空字符串不应触发 enforce 或 addPolicy
        }
    }

    @Test
    void testSyncSig_PolicyAlreadyExists_NoAdd() {
        JSONObject sig1 = new JSONObject();
        sig1.put("name", "ai");
        sig1.put("maintainers", new JSONArray().put("existing_admin"));

        JSONObject responseBody = new JSONObject();
        responseBody.put("data", new JSONArray().put(sig1));
        JsonNode jsonNode = new JsonNode(responseBody.toString());

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(200);
        when(mockResponse.getBody()).thenReturn(jsonNode);

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            when(casbinServiceContext.getService("ascend_gitcode_sig")).thenReturn(enforcer);
            // 模拟策略已存在
            when(enforcer.enforce(eq("existing_admin"), eq("sig-ai"), eq("maintainer"))).thenReturn(true);

            service.start();

            // 不应调用 addPolicy
            verify(enforcer, never()).addPolicy(anyString(), anyString(), anyString());
        }
    }

    // 工具方法：通过反射设置私有字段
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}