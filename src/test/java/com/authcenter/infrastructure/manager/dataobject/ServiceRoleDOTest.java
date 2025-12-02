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

package com.authcenter.infrastructure.manager.dataobject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ServiceRoleDOTest {

    private ServiceRoleDO serviceRoleDO;

    @BeforeEach
    public void setUp() {
        serviceRoleDO = new ServiceRoleDO();
    }

    @Test
    public void testHappyPath() {
        serviceRoleDO.setRole("admin");
        serviceRoleDO.setService("serviceA");
        serviceRoleDO.setObj("userA");

        assertEquals("admin", serviceRoleDO.getRole());
        assertEquals("serviceA", serviceRoleDO.getService());
        assertEquals("userA", serviceRoleDO.getObj());
    }

    @Test
    public void testRolesNull() {
        // 测试角色为null的情况
        serviceRoleDO.setRole(null);
        assertNull(serviceRoleDO.getRole());
    }

    @Test
    public void testServiceNull() {
        // 测试服务为null的情况
        serviceRoleDO.setService(null);
        assertNull(serviceRoleDO.getService());
    }

    @Test
    public void testServiceEmpty() {
        // 测试服务为空字符串的情况
        serviceRoleDO.setService("");
        assertEquals("", serviceRoleDO.getService());
    }

    @Test
    public void testServiceWhitespace() {
        // 测试服务为纯空格字符串的情况
        serviceRoleDO.setService("   ");
        assertEquals("   ", serviceRoleDO.getService());
    }

    @Test
    public void testUsernameNull() {
        // 测试用户名为null的情况
        serviceRoleDO.setObj(null);
        assertNull(serviceRoleDO.getObj());
    }

    @Test
    public void testUsernameEmpty() {
        // 测试用户名为空字符串的情况
        serviceRoleDO.setObj("");
        assertEquals("", serviceRoleDO.getObj());
    }

    @Test
    public void testUsernameWhitespace() {
        // 测试用户名为纯空格字符串的情况
        serviceRoleDO.setObj("   ");
        assertEquals("   ", serviceRoleDO.getObj());
    }
}
