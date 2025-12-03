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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ManagementLogTest {

    // 测试正常路径
    @Test
    public void testHappyPath() {
        ManagementLog log = new ManagementLog();
        log.setType("登录");
        log.setTime("2023-10-01 12:00:00");
        log.setFunc("用户管理");
        log.setEventDetails("用户尝试登录系统");
        log.setRequestUrl("/api/login");
        log.setMethod("POST");
        log.setAppIP("192.168.1.1");
        log.setStatus(200);
        log.setMessage("登录成功");
        log.setErrorLog("");
        log.setOperator("admin");

        assertEquals("登录", log.getType());
        assertEquals("2023-10-01 12:00:00", log.getTime());
        assertEquals("用户管理", log.getFunc());
        assertEquals("用户尝试登录系统", log.getEventDetails());
        assertEquals("/api/login", log.getRequestUrl());
        assertEquals("POST", log.getMethod());
        assertEquals("192.168.1.1", log.getAppIP());
        assertEquals(200, log.getStatus());
        assertEquals("登录成功", log.getMessage());
        assertEquals("", log.getErrorLog());
        assertEquals("admin", log.getOperator());
    }

    // 边界测试：类型为空字符串
    @Test
    public void testTypeEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setType("");
        assertEquals("", log.getType());
    }

    // 边界测试：类型为null
    @Test
    public void testTypeNull() {
        ManagementLog log = new ManagementLog();
        log.setType(null);
        assertNull(log.getType());
    }

    // 边界测试：时间为空字符串
    @Test
    public void testTimeEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setTime("");
        assertEquals("", log.getTime());
    }

    // 边界测试：时间为null
    @Test
    public void testTimeNull() {
        ManagementLog log = new ManagementLog();
        log.setTime(null);
        assertNull(log.getTime());
    }

    // 边界测试：功能为空字符串
    @Test
    public void testFuncEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setFunc("");
        assertEquals("", log.getFunc());
    }

    // 边界测试：功能为null
    @Test
    public void testFuncNull() {
        ManagementLog log = new ManagementLog();
        log.setFunc(null);
        assertNull(log.getFunc());
    }

    // 边界测试：事件详情为空字符串
    @Test
    public void testEventDetailsEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setEventDetails("");
        assertEquals("", log.getEventDetails());
    }

    // 边界测试：事件详情为null
    @Test
    public void testEventDetailsNull() {
        ManagementLog log = new ManagementLog();
        log.setEventDetails(null);
        assertNull(log.getEventDetails());
    }

    // 边界测试：请求URL为空字符串
    @Test
    public void testRequestUrlEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setRequestUrl("");
        assertEquals("", log.getRequestUrl());
    }

    // 边界测试：请求URL为null
    @Test
    public void testRequestUrlNull() {
        ManagementLog log = new ManagementLog();
        log.setRequestUrl(null);
        assertNull(log.getRequestUrl());
    }

    // 边界测试：方法为空字符串
    @Test
    public void testMethodEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setMethod("");
        assertEquals("", log.getMethod());
    }

    // 边界测试：方法为null
    @Test
    public void testMethodNull() {
        ManagementLog log = new ManagementLog();
        log.setMethod(null);
        assertNull(log.getMethod());
    }

    // 边界测试：应用IP为空字符串
    @Test
    public void testAppIPEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setAppIP("");
        assertEquals("", log.getAppIP());
    }

    // 边界测试：应用IP为null
    @Test
    public void testAppIPNull() {
        ManagementLog log = new ManagementLog();
        log.setAppIP(null);
        assertNull(log.getAppIP());
    }

    // 边界测试：状态码为0
    @Test
    public void testStatusZero() {
        ManagementLog log = new ManagementLog();
        log.setStatus(0);
        assertEquals(0, log.getStatus());
    }

    // 边界测试：状态码为最大值
    @Test
    public void testStatusMaxValue() {
        ManagementLog log = new ManagementLog();
        log.setStatus(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, log.getStatus());
    }

    // 边界测试：状态码为最小值
    @Test
    public void testStatusMinValue() {
        ManagementLog log = new ManagementLog();
        log.setStatus(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, log.getStatus());
    }

    // 边界测试：消息为空字符串
    @Test
    public void testMessageEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setMessage("");
        assertEquals("", log.getMessage());
    }

    // 边界测试：消息为null
    @Test
    public void testMessageNull() {
        ManagementLog log = new ManagementLog();
        log.setMessage(null);
        assertNull(log.getMessage());
    }

    // 边界测试：错误日志为空字符串
    @Test
    public void testErrorLogEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setErrorLog("");
        assertEquals("", log.getErrorLog());
    }

    // 边界测试：错误日志为null
    @Test
    public void testErrorLogNull() {
        ManagementLog log = new ManagementLog();
        log.setErrorLog(null);
        assertNull(log.getErrorLog());
    }

    // 边界测试：操作人为空字符串
    @Test
    public void testOperatorEmptyString() {
        ManagementLog log = new ManagementLog();
        log.setOperator("");
        assertEquals("", log.getOperator());
    }

    // 边界测试：操作人为null
    @Test
    public void testOperatorNull() {
        ManagementLog log = new ManagementLog();
        log.setOperator(null);
        assertNull(log.getOperator());
    }
}
