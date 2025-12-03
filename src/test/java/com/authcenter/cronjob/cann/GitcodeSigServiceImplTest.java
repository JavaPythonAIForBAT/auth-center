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

package com.authcenter.cronjob.cann;

import com.authcenter.application.casbin.CasbinServiceContext;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GitcodeSigServiceImplTest {

    @InjectMocks
    private GitcodeSigServiceImpl service;

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private Enforcer enforcer;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 设置配置项
        setPrivateField(service, "sigUrl", "https://datastat.example.com/api/sig/");
        setPrivateField(service, "casbinServiceName", "cann_gitcode_sig");
    }

    @Test
    void testSyncSig_Success_WithCommittersAndMaintainers() {
        String jsonResponse = """
            {
              "data": [
                {
                  "name": "ai",
                  "committers": ["user1", "user2"],
                  "maintainers": ["user3"]
                },
                {
                  "name": "compiler",
                  "committers": ["user4"],
                  "maintainers": []
                }
              ]
            }
        """;

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(200);
        when(mockResponse.getBody()).thenReturn(new JsonNode(jsonResponse));

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header("Accept", "application/json")).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get("https://datastat.example.com/api/sig/cann"))
                    .thenReturn(mockRequest);

            when(casbinServiceContext.getService("cann_gitcode_sig")).thenReturn(enforcer);

            // 模拟所有用户都未授权，需要添加
            when(enforcer.enforce("user1", "sig-ai", "committer")).thenReturn(false);
            when(enforcer.enforce("user2", "sig-ai", "committer")).thenReturn(false);
            when(enforcer.enforce("user3", "sig-ai", "maintainer")).thenReturn(false);
            when(enforcer.enforce("user4", "sig-compiler", "committer")).thenReturn(false);

            when(enforcer.addPolicy("user1", "sig-ai", "committer")).thenReturn(true);
            when(enforcer.addPolicy("user2", "sig-ai", "committer")).thenReturn(true);
            when(enforcer.addPolicy("user3", "sig-ai", "maintainer")).thenReturn(true);
            when(enforcer.addPolicy("user4", "sig-compiler", "committer")).thenReturn(true);

            // 执行
            service.start();

            // 验证添加
            verify(enforcer).addPolicy("user1", "sig-ai", "committer");
            verify(enforcer).addPolicy("user2", "sig-ai", "committer");
            verify(enforcer).addPolicy("user3", "sig-ai", "maintainer");
            verify(enforcer).addPolicy("user4", "sig-compiler", "committer");
        }
    }

    @Test
    void testSyncSig_HttpError_ReturnsEarly() {
        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(500);
        when(mockResponse.getBody()).thenReturn(new JsonNode("{\"error\":\"server error\"}"));

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            service.start();

            // 不应调用 casbinServiceContext.getService
            verify(casbinServiceContext, never()).getService(anyString());
        }
    }

    @Test
    void testSyncSig_NoDataInResponse_ReturnsEarly() {
        String jsonResponse = "{\"message\":\"success\"}"; // no "data"

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(200);
        when(mockResponse.getBody()).thenReturn(new JsonNode(jsonResponse));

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
    void testPolicyAlreadyExists_NotAddedAgain() {
        String jsonResponse = """
            {
              "data": [
                {
                  "name": "test",
                  "committers": ["existing_user"],
                  "maintainers": ["existing_maintainer"]
                }
              ]
            }
        """;

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(200);
        when(mockResponse.getBody()).thenReturn(new JsonNode(jsonResponse));

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            when(casbinServiceContext.getService("cann_gitcode_sig")).thenReturn(enforcer);

            // 模拟策略已存在
            when(enforcer.enforce("existing_user", "sig-test", "committer")).thenReturn(true);
            when(enforcer.enforce("existing_maintainer", "sig-test", "maintainer")).thenReturn(true);

            service.start();

            // 不应调用 addPolicy
            verify(enforcer, never()).addPolicy(anyString(), anyString(), anyString());
        }
    }

    @Test
    void testSyncSig_ExceptionCaught_DoesNotThrow() {
        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            mockedUnirest.when(() -> Unirest.get(anyString())).thenThrow(new RuntimeException("Network timeout"));

            // 应静默失败，不抛异常
            assertDoesNotThrow(() -> service.start());
        }
    }

    // 工具方法：反射设置私有字段
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}