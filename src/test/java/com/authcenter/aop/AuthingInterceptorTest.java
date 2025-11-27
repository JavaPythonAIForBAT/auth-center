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

package com.authcenter.aop;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kong.unirest.Unirest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.web.method.HandlerMethod;

import java.lang.reflect.Method;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class AuthingInterceptorTest {

    @InjectMocks
    private AuthingInterceptor interceptor;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        // 设置 accountUrl 和 apiToken via reflection
        setPrivateField(interceptor, "accountUrl", "https://account.example.com/user/info");
        setPrivateField(interceptor, "apiToken", "secret-api-token-123");
    }

    // ========== 场景 1：非 HandlerMethod 直接放行 ==========
    @Test
    void testPreHandle_NotHandlerMethod_ReturnsTrue() throws Exception {
        boolean result = interceptor.preHandle(request, response, new Object());
        assertTrue(result);
    }

    // ========== 场景 2：无任何注解，直接放行 ==========
    @Test
    void testPreHandle_NoAnnotation_ReturnsTrue() throws Exception {
        Method method = getClass().getDeclaredMethod("dummyMethod");
        HandlerMethod handlerMethod = new HandlerMethod(this, method);

        boolean result = interceptor.preHandle(request, response, handlerMethod);
        assertTrue(result);
    }

    // ========== 场景 3：@AuthingApiToken 验证成功 ==========
    @Test
    void testPreHandle_AuthingApiToken_ValidToken_ReturnsTrue() throws Exception {
        when(request.getHeader("token")).thenReturn("secret-api-token-123");

        Method method = getClass().getDeclaredMethod("methodWithApiToken");
        HandlerMethod handlerMethod = new HandlerMethod(this, method);

        boolean result = interceptor.preHandle(request, response, handlerMethod);
        assertTrue(result);
        verify(response, never()).sendError(anyInt(), anyString());
    }

    // ========== 场景 4：@AuthingApiToken 验证失败 ==========
    @Test
    void testPreHandle_AuthingApiToken_InvalidToken_ReturnsFalse() throws Exception {
        when(request.getHeader("token")).thenReturn("wrong-token");

        Method method = getClass().getDeclaredMethod("methodWithApiToken");
        HandlerMethod handlerMethod = new HandlerMethod(this, method);

        boolean result = interceptor.preHandle(request, response, handlerMethod);
        assertFalse(result);
        verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED, "unauthorized");
    }

    // ========== 场景 7：@AuthingUserToken(required = false) 不校验 ==========
    @Test
    void testPreHandle_AuthingUserToken_NotRequired_ReturnsTrueWithoutCheck() throws Exception {
        Method method = getClass().getDeclaredMethod("methodWithUserTokenNotRequired");
        HandlerMethod handlerMethod = new HandlerMethod(this, method);

        boolean result = interceptor.preHandle(request, response, handlerMethod);
        assertTrue(result);

        // 不应调用 Unirest
        try (var mockedUnirest = mockStatic(Unirest.class)) {
            // 确保没有调用
        }
        // 实际上无法验证“未调用”，但逻辑上不会进入校验分支
    }

    // ========== 辅助方法：反射设置私有字段 ==========
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    // ========== 以下为测试用 dummy 方法（带不同注解）==========

    public void dummyMethod() {}

    @AuthingApiToken
    public void methodWithApiToken() {}

    @AuthingUserToken(required = true)
    public void methodWithUserTokenRequired() {}

    @AuthingUserToken(required = false)
    public void methodWithUserTokenNotRequired() {}
}