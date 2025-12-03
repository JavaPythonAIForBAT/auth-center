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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

public class ResultUtilTest {

    @Test
    // 测试正常路径，HTTP状态为OK，消息为成功，数据为非空对象
    public void testResultHappyPath() {
        ResponseEntity<HashMap<String, Object>> result = ResultUtil.result(HttpStatus.OK, "成功", new HashMap<String, String>() {{
            put("key", "value");
        }});
        assertEquals(HttpStatus.OK, result.getStatusCode());
        HashMap<String, Object> body = result.getBody();
        assertNotNull(body);
        assertEquals(200, body.get("code"));
        assertEquals("成功", body.get("msg"));
        assertTrue(body.get("data") instanceof HashMap);
    }

    @Test
    // 测试正常路径，HTTP状态为OK，消息为成功，数据为空
    public void testResultWithNullData() {
        ResponseEntity<HashMap<String, Object>> result = ResultUtil.result(HttpStatus.OK, "成功", null);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        HashMap<String, Object> body = result.getBody();
        assertNotNull(body);
        assertEquals(200, body.get("code"));
        assertEquals("成功", body.get("msg"));
        assertNull(body.get("data"));
    }

    @Test
    // 测试正常路径，HTTP状态为NOT_FOUND，消息为未找到，数据为非空对象
    public void testResultWithNotFoundStatus() {
        ResponseEntity<HashMap<String, Object>> result = ResultUtil.result(HttpStatus.NOT_FOUND, "未找到", new HashMap<String, String>() {{
            put("key", "value");
        }});
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        HashMap<String, Object> body = result.getBody();
        assertNotNull(body);
        assertEquals(404, body.get("code"));
        assertEquals("未找到", body.get("msg"));
        assertTrue(body.get("data") instanceof HashMap);
    }

    @Test
    // 测试异常路径，HTTP状态为INTERNAL_SERVER_ERROR，消息为空，数据为空
    public void testResultWithEmptyMessageAndNullData() {
        ResponseEntity<HashMap<String, Object>> result = ResultUtil.result(HttpStatus.INTERNAL_SERVER_ERROR, "", null);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        HashMap<String, Object> body = result.getBody();
        assertNotNull(body);
        assertEquals(500, body.get("code"));
        assertEquals("", body.get("msg"));
        assertNull(body.get("data"));
    }

    @Test
    // 测试正常路径，HTTP状态为OK，消息为成功，数据为非空字符串
    public void testResultWithNonEmptyStringData() {
        ResponseEntity<HashMap<String, Object>> result = ResultUtil.result(HttpStatus.OK, "成功", "test data");
        assertEquals(HttpStatus.OK, result.getStatusCode());
        HashMap<String, Object> body = result.getBody();
        assertNotNull(body);
        assertEquals(200, body.get("code"));
        assertEquals("成功", body.get("msg"));
        assertEquals("test data", body.get("data"));
    }

    @Test
    // 测试正常路径，HTTP状态为OK，消息为成功，数据为Html转义字符串
    public void testResultWithHtmlEscapedData() {
        ResponseEntity<HashMap<String, Object>> result = ResultUtil.result(HttpStatus.OK, "成功", "&lt;test&gt;");
        assertEquals(HttpStatus.OK, result.getStatusCode());
        HashMap<String, Object> body = result.getBody();
        assertNotNull(body);
        assertEquals(200, body.get("code"));
        assertEquals("成功", body.get("msg"));
        assertEquals("<test>", body.get("data"));
    }

    @Test
    // 测试正常路径，HTTP状态为OK，消息代码配置为null，消息为成功，数据为非空对象
    public void testResultWithNullMessageCodeConstant() {
        ResponseEntity<HashMap<String, Object>> result = ResultUtil.result(HttpStatus.OK, null, "成功", new HashMap<String, String>() {{
            put("key", "value");
        }});
        assertEquals(HttpStatus.OK, result.getStatusCode());
        HashMap<String, Object> body = result.getBody();
        assertNotNull(body);
        assertEquals(200, body.get("code"));
        assertEquals("成功", body.get("msg"));
        assertTrue(body.get("data") instanceof HashMap);
    }
}
