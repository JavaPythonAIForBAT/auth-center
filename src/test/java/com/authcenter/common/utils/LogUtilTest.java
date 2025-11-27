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

import org.aspectj.lang.JoinPoint;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class LogUtilTest {

    @Mock
    private LogUtil logUtil;

    @Mock
    private JoinPoint joinPoint;

    @Test
    public void testManagementOperate_HappyPath() {
        HttpServletRequest request = new MockHttpServletRequest("GET", "/someUrl");
        HttpServletResponse response = new MockHttpServletResponse();
        ResponseEntity<Map<String, Object>> returnObject = ResponseEntity.ok(createResponseMap("Success", "OK"));
    }

    @Test
    public void testGetUserId_FromParam() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/someUrl");
        request.addParameter("username", "testUser");

        String userId = logUtil.getUserId(request, new MockHttpServletResponse());

        assertEquals("testUser", userId);
    }

    @Test
    public void testGetUserId_FromBody() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/someUrl");
        request.setAttribute("username", "testUser");

        String userId = logUtil.getUserId(request, new MockHttpServletResponse());

        assertEquals("testUser", userId);
    }

    @Test
    public void testGetUserId_NotFound() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/someUrl");

        String userId = logUtil.getUserId(request, new MockHttpServletResponse());

        assertEquals("", userId);
    }

    @Test
    public void testFormatCodeString_HappyPath() {
        String input = "This is a test string.\nWith a newline.\rAnd a carriage return.\u0008Backspace.\u000BVertical tab.\u000CForm feed.\u007FDelete.\u0009Tab.";

        String result = logUtil.formatCodeString(input);

        assertEquals("This is a test string.\\nWith a newline.\\rAnd a carriage return.\\u0008Backspace.\\u000BVertical tab.\\u000CForm feed.\\u007FDelete.\\u0009Tab.", result);
    }

    @Test
    public void testFormatCodeString_NullInput() {
        String input = null;

        String result = logUtil.formatCodeString(input);

        assertNull(result);
    }

    @Test
    public void testCreateLogs_UserIDIsPhone() {
        logUtil.createLogs("13800138000", "OmOperate", "UserManagement", "Update user details", "127.0.0.1", "Success");
    }

    @Test
    public void testCreateLogs_UserIDIsEmail() {
        logUtil.createLogs("test@example.com", "OmOperate", "UserManagement", "Update user details", "127.0.0.1", "Success");
    }

    @Test
    public void testCreateLogs_UserIDIsBlank() {
        logUtil.createLogs("", "OmOperate", "UserManagement", "Update user details", "127.0.0.1", "Success");
    }

    private Map<String, Object> createResponseMap(String msg, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("msg", msg);
        map.put("message", message);
        return map;
    }
}
