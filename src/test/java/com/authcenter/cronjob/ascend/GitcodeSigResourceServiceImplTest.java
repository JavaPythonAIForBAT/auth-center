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
import kong.unirest.GetRequest;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.mockito.MockedStatic;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GitcodeSigResourceServiceImplTest {

    @InjectMocks
    private GitcodeSigResourceServiceImpl service;

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private Enforcer enforcer;

    // 模拟配置值
    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 使用反射设置私有字段（因为 @Value 无法注入）
        setPrivateField(service, "sigUrl", "https://datastat.example.com/api/");
        setPrivateField(service, "etherpadUrl", "https://etherpad.example.com/");
        setPrivateField(service, "casbinServiceName", "ascend_sig_resource");
    }

    @Test
    void testSyncSig_Success() {
        // 准备模拟的 JSON 响应
        JSONObject mockData = new JSONObject();
        JSONArray sigList = new JSONArray();
        JSONObject sig1 = new JSONObject();
        sig1.put("name", "compiler");
        sig1.put("mailing_list", "compiler@lists.osc.org");
        sig1.put("meeting_url", "https://meet.example.com/compiler");
        sigList.put(sig1);

        JSONObject responseBody = new JSONObject();
        responseBody.put("data", sigList);
        JsonNode mockJsonNode = new JsonNode(responseBody.toString());

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(200);
        when(mockResponse.getBody()).thenReturn(mockJsonNode);

        // Mock Unirest 静态方法
        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mock(GetRequest.class));
            // 进一步 mock asJson()
            GetRequest mockRequest = mock(GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            // Mock Casbin
            when(casbinServiceContext.getService("ascend_sig_resource")).thenReturn(enforcer);
            when(enforcer.getFilteredPolicy(eq(0), eq("sig-compiler"), eq(""), eq("mailing_list")))
                    .thenReturn(Collections.emptyList());
            when(enforcer.enforce(eq("sig-compiler"), eq("compiler@lists.osc.org"), eq("mailing_list")))
                    .thenReturn(false);
            when(enforcer.addPolicy(eq("sig-compiler"), eq("compiler@lists.osc.org"), eq("mailing_list")))
                    .thenReturn(true);

            when(enforcer.getFilteredPolicy(eq(0), eq("sig-compiler"), eq(""), eq("meeting_url")))
                    .thenReturn(Collections.emptyList());
            when(enforcer.enforce(eq("sig-compiler"), eq("https://meet.example.com/compiler"), eq("meeting_url")))
                    .thenReturn(false);
            when(enforcer.addPolicy(eq("sig-compiler"), eq("https://meet.example.com/compiler"), eq("meeting_url")))
                    .thenReturn(true);

            // 执行
            service.start();

            // 验证 addPolicy 被调用
            verify(enforcer).addPolicy("sig-compiler", "compiler@lists.osc.org", "mailing_list");
            verify(enforcer).addPolicy("sig-compiler", "https://meet.example.com/compiler", "meeting_url");
        }
    }

    @Test
    void testSyncSig_HttpError() {
        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(500);
        when(mockResponse.getBody()).thenReturn(new JsonNode("{\"error\":\"server error\"}"));

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            GetRequest mockRequest = mock(GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            service.start();

            // 验证没有调用 casbin（因为 HTTP 失败直接 return）
            verify(casbinServiceContext, never()).getService(anyString());
        }
    }

    // 工具方法：通过反射设置私有字段
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        var field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}