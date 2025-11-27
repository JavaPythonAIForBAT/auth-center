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

package com.authcenter.common.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import jakarta.servlet.http.HttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class ClientIPUtilTest {

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void normal_X_Forwarded_For() {
        // 正常情况：X-Forwarded-For 存在且有效
        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void normal_multiple_X_Forwarded_For() {
        // 正常情况：X-Forwarded-For 存在且有多个IP，取第一个
        when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1, 192.168.1.2");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void normal_Proxy_Client_IP() {
        // 正常情况：X-Forwarded-For 无效，Proxy-Client-IP 存在且有效
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("192.168.1.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void normal_WL_Proxy_Client_IP() {
        // 正常情况：前两个头无效，WL-Proxy-Client-IP 存在且有效
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("192.168.1.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void normal_HTTP_CLIENT_IP() {
        // 正常情况：前三个头无效，HTTP_CLIENT_IP 存在且有效
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("192.168.1.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void normal_HTTP_X_FORWARDED_FOR() {
        // 正常情况：前四个头无效，HTTP_X_FORWARDED_FOR 存在且有效
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn("192.168.1.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void normal_X_Real_IP() {
        // 正常情况：前五个头无效，X-Real-IP 存在且有效
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn("unknown");
        when(request.getHeader("X-Real-IP")).thenReturn("192.168.1.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void normal_remote_addr() {
        // 正常情况：所有头无效，remote addr 存在且有效
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn("unknown");
        when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        when(request.getRemoteAddr()).thenReturn("192.168.1.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void localIP() {
        // 正常情况：remote addr 为本地回环地址，获取本机IP
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn("unknown");
        when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertNotEquals("127.0.0.1", ip); // 希望获取的是真实的非本地回环地址
    }

    @Test
    public void remote_addr() {
        // 所有头无效，且 remote addr 为无效地址，返回 unknown
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn("unknown");
        when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        when(request.getRemoteAddr()).thenReturn("unknown");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("unknown", ip);
    }

    @Test
    public void IP_Proxy_Client_IP() {
        // X-Forwarded-For 无效，Proxy-Client-IP 存在但无效，
        // WL-Proxy-Client-IP 存在且有效
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("192.168.1.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertEquals("192.168.1.1", ip);
    }

    @Test
    public void _127_0_0_1() {
        // remote addr 为 127.0.0.1，获取本机IP
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn("unknown");
        when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertNotEquals("127.0.0.1", ip); // 希望获取的是真实的非本地回环地址
    }

    @Test
    public void IP_0_0_0_0_0_0_0_1() {
        // remote addr 为 0:0:0:0:0:0:0:1，获取本机IP
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getHeader("Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("WL-Proxy-Client-IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_CLIENT_IP")).thenReturn("unknown");
        when(request.getHeader("HTTP_X_FORWARDED_FOR")).thenReturn("unknown");
        when(request.getHeader("X-Real-IP")).thenReturn("unknown");
        when(request.getRemoteAddr()).thenReturn("0:0:0:0:0:0:0:1");
        String ip = ClientIPUtil.getClientIpAddress(request);
        assertNotEquals("0:0:0:0:0:0:0:1", ip); // 希望获取的是真实的非本地回环地址
    }
}
