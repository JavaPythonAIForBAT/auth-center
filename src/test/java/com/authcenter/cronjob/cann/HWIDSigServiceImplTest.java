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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class HWIDSigServiceImplTest {

    @InjectMocks
    private HWIDSigServiceImpl service;

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private Enforcer sigEnforcer; // for gitcode_sig

    @Mock
    private Enforcer hwidEnforcer; // for hwid_sig

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 设置配置项
        setPrivateField(service, "casbinSigServiceName", "cann_gitcode_sig");
        setPrivateField(service, "casbinServiceName", "cann_hwid_sig");
        setPrivateField(service, "workbenchUrl", "https://workbench.example.com/api");
        setPrivateField(service, "workbenchToken", "test-token-123");
    }

    @Test
    void testSyncHwidSig_Success_FullFlow() {
        // 模拟 gitcode_sig 的策略
        List<List<String>> gitcodePolicies = Arrays.asList(
                Arrays.asList("user1", "sig-ai", "committer"),
                Arrays.asList("user2", "sig-compiler", "maintainer"),
                Arrays.asList("user1", "sig-ai", "maintainer") // 同一用户多角色
        );

        when(casbinServiceContext.getService("cann_gitcode_sig")).thenReturn(sigEnforcer);
        when(sigEnforcer.getPolicy()).thenReturn(gitcodePolicies);

        // 模拟 workbench 返回 HWID
        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            // user1 -> hwid1
            mockWorkbenchCall(mockedUnirest, "user1", 200, "{\"data\":{\"username\":\"hwid1\"}}");
            // user2 -> hwid2
            mockWorkbenchCall(mockedUnirest, "user2", 200, "{\"data\":{\"username\":\"hwid2\"}}");

            when(casbinServiceContext.getService("cann_hwid_sig")).thenReturn(hwidEnforcer);

            // 模拟所有 HWID 用户都未授权
            when(hwidEnforcer.enforce("hwid1", "sig-ai", "committer")).thenReturn(false);
            when(hwidEnforcer.enforce("hwid1", "sig-ai", "maintainer")).thenReturn(false);
            when(hwidEnforcer.enforce("hwid2", "sig-compiler", "maintainer")).thenReturn(false);

            when(hwidEnforcer.addPolicy("hwid1", "sig-ai", "committer")).thenReturn(true);
            when(hwidEnforcer.addPolicy("hwid1", "sig-ai", "maintainer")).thenReturn(true);
            when(hwidEnforcer.addPolicy("hwid2", "sig-compiler", "maintainer")).thenReturn(true);

            // 执行
            service.start();

            // 验证调用顺序和参数
            verify(hwidEnforcer).addPolicy("hwid1", "sig-ai", "committer");
            verify(hwidEnforcer).addPolicy("hwid1", "sig-ai", "maintainer");
            verify(hwidEnforcer).addPolicy("hwid2", "sig-compiler", "maintainer");
        }
    }

    @Test
    void testSyncHwidSig_GitcodeSigPolicyEmpty_ReturnsEarly() {
        when(casbinServiceContext.getService("cann_gitcode_sig")).thenReturn(sigEnforcer);
        when(sigEnforcer.getPolicy()).thenReturn(Collections.emptyList());

        service.start();

        // 不应调用 workbench 或 hwid enforcer
        verify(casbinServiceContext, never()).getService(eq("cann_hwid_sig"));
    }

    @Test
    void testSyncHwidSig_UserHasNoHwid_Skipped() {
        List<List<String>> gitcodePolicies = Collections.singletonList(
                Arrays.asList("user_no_hwid", "sig-test", "committer")
        );

        when(casbinServiceContext.getService("cann_gitcode_sig")).thenReturn(sigEnforcer);
        when(sigEnforcer.getPolicy()).thenReturn(gitcodePolicies);

        try (MockedStatic<Unirest> mockedUnirest = Mockito.mockStatic(Unirest.class)) {
            // 返回 null（如 400）
            HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
            when(mockResponse.getStatus()).thenReturn(400);
            var mockRequest = mock(kong.unirest.GetRequest.class);
            when(mockRequest.header("token", "test-token-123")).thenReturn(mockRequest);
            when(mockRequest.asJson()).thenReturn(mockResponse);
            mockedUnirest.when(() -> Unirest.get(anyString())).thenReturn(mockRequest);

            when(casbinServiceContext.getService("cann_hwid_sig")).thenReturn(hwidEnforcer);

            service.start();

            // 不应调用 addUserAuth / addPolicy
            verify(hwidEnforcer, never()).addPolicy(anyString(), anyString(), anyString());
        }
    }

    @Test
    void testSyncHwidSig_ExceptionInMainLoop_CaughtAndLogged() {
        when(casbinServiceContext.getService("cann_gitcode_sig")).thenReturn(sigEnforcer);
        when(sigEnforcer.getPolicy()).thenThrow(new RuntimeException("Casbin error"));

        assertDoesNotThrow(() -> service.start());
    }

    // 辅助方法：模拟 workbench 接口调用
    private void mockWorkbenchCall(MockedStatic<Unirest> mockedUnirest, String gitcodeId, int status, String body) {
        String expectedUrl = "https://workbench.example.com/api/profile/getUserByThird?provider=gitcode&loginName=" + gitcodeId;
        HttpResponse<JsonNode> mockResponse = mock(HttpResponse.class);
        when(mockResponse.getStatus()).thenReturn(status);
        when(mockResponse.getBody()).thenReturn(new JsonNode(body));

        var mockRequest = mock(kong.unirest.GetRequest.class);
        when(mockRequest.header("token", "test-token-123")).thenReturn(mockRequest);
        when(mockRequest.asJson()).thenReturn(mockResponse);

        mockedUnirest.when(() -> Unirest.get(expectedUrl)).thenReturn(mockRequest);
    }

    // 工具方法：反射设置私有字段
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}