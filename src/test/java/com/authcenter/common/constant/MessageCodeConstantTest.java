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

package com.authcenter.common.constant;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试消息代码配置枚举类.
 */
public class MessageCodeConstantTest {

    // 测试成功代码消息
    @Test
    public void testS0001() {
        assertEquals("S0001", MessageCodeConstant.S0001.getCode());
        assertEquals("Success", MessageCodeConstant.S0001.getMsgEn());
        assertEquals("成功", MessageCodeConstant.S0001.getMsgZh());
    }

    // 测试错误代码 E0001
    @Test
    public void testE0001() {
        assertEquals("E0001", MessageCodeConstant.E0001.getCode());
        assertEquals("Request Error", MessageCodeConstant.E0001.getMsgEn());
        assertEquals("请求异常", MessageCodeConstant.E0001.getMsgZh());
    }

    // 测试错误代码 E0002
    @Test
    public void testE0002() {
        assertEquals("E0002", MessageCodeConstant.E0002.getCode());
        assertEquals("No permission.", MessageCodeConstant.E0002.getMsgEn());
        assertEquals("无权限访问", MessageCodeConstant.E0002.getMsgZh());
    }

    // 测试错误代码 E0003
    @Test
    public void testE0003() {
        assertEquals("E0003", MessageCodeConstant.E0003.getCode());
        assertEquals("Request exceeds the limit. Please try again later", MessageCodeConstant.E0003.getMsgEn());
        assertEquals("请求过于频繁，请稍后再次尝试", MessageCodeConstant.E0003.getMsgZh());
    }

    // 测试错误代码 E0004
    @Test
    public void testE0004() {
        assertEquals("E0004", MessageCodeConstant.E0004.getCode());
        assertEquals("Wrong parameter", MessageCodeConstant.E0004.getMsgEn());
        assertEquals("参数错误", MessageCodeConstant.E0004.getMsgZh());
    }

    // 测试错误代码 E0005
    @Test
    public void testE0005() {
        assertEquals("E0005", MessageCodeConstant.E0005.getCode());
        assertEquals("Verification token is not required.", MessageCodeConstant.E0005.getMsgEn());
        assertEquals("校验码不正确", MessageCodeConstant.E0005.getMsgZh());
    }

    // 测试获取错误代码映射
    @Test
    public void testGetErrorCode() {
        Map<String, MessageCodeConstant> errorCodeMap = MessageCodeConstant.getErrorCode();
        assertNotNull(errorCodeMap);
        assertEquals(2, errorCodeMap.size());
        assertEquals(MessageCodeConstant.E0001, errorCodeMap.get("Code invalid or expired"));
        assertEquals(MessageCodeConstant.E0002, errorCodeMap.get("Wrong code. Try again."));
    }

    // 边缘情况测试：测试不存在的错误代码映射
    @Test
    public void testGetErrorCodeNonExistent() {
        Map<String, MessageCodeConstant> errorCodeMap = MessageCodeConstant.getErrorCode();
        assertNull(errorCodeMap.get("Nonexistent error"));
    }
}
