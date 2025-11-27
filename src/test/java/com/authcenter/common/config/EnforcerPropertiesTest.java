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

package com.authcenter.common.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EnforcerPropertiesTest {

    @Test
    public void testHappyPath() {
        // 测试正常情况下的属性设置和获取
        EnforcerProperties properties = new EnforcerProperties();
        properties.setAuthModelType("RBAC");
        properties.setServiceName("testService");
        properties.setPolicyPath("/path/to/policy.conf");

        assertEquals("RBAC", properties.getAuthModelType(), "模型类型设置错误");
        assertEquals("testService", properties.getServiceName(), "服务名称设置错误");
        assertEquals("/path/to/policy.conf", properties.getPolicyPath(), "策略文件路径设置错误");
    }

    @Test
    public void testEdgeCases() {
        // 测试边缘情况：所有属性设置为空字符串
        EnforcerProperties properties = new EnforcerProperties();
        properties.setAuthModelType("");
        properties.setServiceName("");
        properties.setPolicyPath("");

        assertEquals("", properties.getAuthModelType(), "模型类型应为空字符串");
        assertEquals("", properties.getServiceName(), "服务名称应为空字符串");
        assertEquals("", properties.getPolicyPath(), "策略文件路径应为空字符串");

        // 测试边缘情况：所有属性设置为null
        properties.setAuthModelType(null);
        properties.setServiceName(null);
        properties.setPolicyPath(null);

        assertNull(properties.getAuthModelType(), "模型类型应为null");
        assertNull(properties.getServiceName(), "服务名称应为null");
        assertNull(properties.getPolicyPath(), "策略文件路径应为null");

        // 测试边缘情况：属性设置为非空字符串
        properties.setAuthModelType("ABAC");
        properties.setServiceName("anotherService");
        properties.setPolicyPath("/another/path/to/policy.conf");

        assertEquals("ABAC", properties.getAuthModelType(), "模型类型设置错误");
        assertEquals("anotherService", properties.getServiceName(), "服务名称设置错误");
        assertEquals("/another/path/to/policy.conf", properties.getPolicyPath(), "策略文件路径设置错误");
    }
}
