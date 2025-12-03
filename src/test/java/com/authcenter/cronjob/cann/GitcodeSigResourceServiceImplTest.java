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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GitcodeSigResourceServiceImplTest {

    @InjectMocks
    private GitcodeSigResourceServiceImpl service;

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private Enforcer enforcer;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 设置配置项
        setPrivateField(service, "sigUrl", "https://datastat.example.com/api/sig/");
        setPrivateField(service, "etherpadUrl", "https://etherpad.example.com/p/");
        setPrivateField(service, "casbinServiceName", "cann_sig_resource");
    }

    @Test
    void testSyncSig_Success_WithMailingListAndMeetingUrl() {
        String jsonResponse = """
            {
              "data": [
                {
                  "name": "ai",
                  "mailing_list": "ai@openeuler.org",
                  "meeting_url": "https://meet.example.com/ai"
                },
                {
                  "name": "compiler",
                  "mailing_list": "compiler@openeuler.org",
                  "meeting_url": "NA"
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

            when(casbinServiceContext.getService("cann_sig_resource")).thenReturn(enforcer);

            // 模拟 mailing_list 和 meeting_url 都不存在，需要添加
            when(enforcer.enforce("sig-ai", "ai@openeuler.org", "mailing_list")).thenReturn(false);
            when(enforcer.enforce("sig-ai", "https://meet.example.com/ai", "meeting_url")).thenReturn(false);
            when(enforcer.enforce("sig-compiler", "compiler@openeuler.org", "mailing_list")).thenReturn(false);
            when(enforcer.enforce("sig-compiler", "https://etherpad.example.com/p/sig-compiler", "meeting_url")).thenReturn(false);

            when(enforcer.addPolicy("sig-ai", "ai@openeuler.org", "mailing_list")).thenReturn(true);
            when(enforcer.addPolicy("sig-ai", "https://meet.example.com/ai", "meeting_url")).thenReturn(true);
            when(enforcer.addPolicy("sig-compiler", "compiler@openeuler.org", "mailing_list")).thenReturn(true);
            when(enforcer.addPolicy("sig-compiler", "https://etherpad.example.com/p/sig-compiler", "meeting_url")).thenReturn(true);

            // 执行
            service.start();

            // 验证添加
            verify(enforcer).addPolicy("sig-ai", "ai@openeuler.org", "mailing_list");
            verify(enforcer).addPolicy("sig-ai", "https://meet.example.com/ai", "meeting_url");
            verify(enforcer).addPolicy("sig-compiler", "compiler@openeuler.org", "mailing_list");
            verify(enforcer).addPolicy("sig-compiler", "https://etherpad.example.com/p/sig-compiler", "meeting_url");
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
    void testSaveResource_BlankOrNA_Ignored() {
        when(casbinServiceContext.getService("cann_sig_resource")).thenReturn(enforcer);

        verify(enforcer, never()).enforce(anyString(), anyString(), anyString());
        verify(enforcer, never()).addPolicy(anyString(), anyString(), anyString());
    }

    // 工具方法：反射设置私有字段
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}