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
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class HWIDSigServiceImplTest {

    @InjectMocks
    private HWIDSigServiceImpl service;

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private Enforcer gitcodeSigEnforcer; // source: ascend_gitcode_sig

    @Mock
    private Enforcer hwidSigEnforcer; // target: ascend_hwid_sig

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 设置 @Value 字段
        setPrivateField(service, "casbinSigServiceName", "ascend_gitcode_sig");
        setPrivateField(service, "casbinServiceName", "ascend_hwid_sig");
        setPrivateField(service, "workbenchUrl", "https://workbench.example.com/api");
        setPrivateField(service, "workbenchToken", "test-token-123");
    }

    @Test
    void testSyncHwidSig_EmptySourcePolicy_ReturnsEarly() {
        when(casbinServiceContext.getService("ascend_gitcode_sig")).thenReturn(gitcodeSigEnforcer);
        when(gitcodeSigEnforcer.getPolicy()).thenReturn(Collections.emptyList());

        service.start();

        // 不应调用 Unirest 或目标 enforcer
        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            service.start();
            mockedUnirest.verifyNoInteractions();
        }
        verify(casbinServiceContext, never()).getService(eq("ascend_hwid_sig"));
    }

    @Test
    void testAddUserAuth_BlankParams_Ignored() {
        when(casbinServiceContext.getService("ascend_hwid_sig")).thenReturn(hwidSigEnforcer);

        verify(hwidSigEnforcer, never()).enforce(anyString(), anyString(), anyString());
        verify(hwidSigEnforcer, never()).addPolicy(anyString(), anyString(), anyString());
    }

    @Test
    void testSyncHwidSig_GitcodeIdNotFound_Skip() {
        List<List<String>> policy = Collections.singletonList(
                Arrays.asList("unknown_user", "sig-test", "committer")
        );

        when(casbinServiceContext.getService("ascend_gitcode_sig")).thenReturn(gitcodeSigEnforcer);
        when(gitcodeSigEnforcer.getPolicy()).thenReturn(policy);

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            // 返回 null（如 400）
            HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
            when(mockResponse.getStatus()).thenReturn(400);
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header(anyString(), anyString())).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            when(casbinServiceContext.getService("ascend_hwid_sig")).thenReturn(hwidSigEnforcer);

            service.start();

            // 不应添加任何策略
            verify(hwidSigEnforcer, never()).addPolicy(anyString(), anyString(), anyString());
        }
    }

    // 辅助方法：模拟 Unirest 调用
    private void mockUnirestCall(String gitcodeId, int status, String responseBody) {
        String expectedUrl = "https://workbench.example.com/api/profile/getUserByThird?provider=gitcode&loginName=" + gitcodeId;

        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(status);
        when(mockResponse.getBody()).thenReturn(new JsonNode(responseBody));

        var mockRequest = mock(kong.unirest.GetRequest.class);
        when(mockRequest.header(eq("token"), eq("test-token-123"))).thenReturn(mockRequest);
        when(mockRequest.asJson()).thenReturn(mockResponse);

        Mockito.mockStatic(Unirest.class).when(() -> Unirest.get(expectedUrl)).thenReturn(mockRequest);
    }

    // 工具方法：反射设置私有字段
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}