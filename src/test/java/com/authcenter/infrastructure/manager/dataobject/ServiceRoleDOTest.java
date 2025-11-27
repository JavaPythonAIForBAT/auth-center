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
        // 测试正常情况下的设置和获取
        Set<String> roles = new HashSet<>();
        roles.add("admin");
        roles.add("user");
        serviceRoleDO.setRoles(roles);
        serviceRoleDO.setService("serviceA");
        serviceRoleDO.setUsername("userA");

        assertEquals(roles, serviceRoleDO.getRoles());
        assertEquals("serviceA", serviceRoleDO.getService());
        assertEquals("userA", serviceRoleDO.getUsername());
    }

    @Test
    public void testRolesNull() {
        // 测试角色为null的情况
        serviceRoleDO.setRoles(null);
        assertNull(serviceRoleDO.getRoles());
    }

    @Test
    public void testRolesEmpty() {
        // 测试角色为空集合的情况
        serviceRoleDO.setRoles(new HashSet<>());
        assertTrue(serviceRoleDO.getRoles().isEmpty());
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
        serviceRoleDO.setUsername(null);
        assertNull(serviceRoleDO.getUsername());
    }

    @Test
    public void testUsernameEmpty() {
        // 测试用户名为空字符串的情况
        serviceRoleDO.setUsername("");
        assertEquals("", serviceRoleDO.getUsername());
    }

    @Test
    public void testUsernameWhitespace() {
        // 测试用户名为纯空格字符串的情况
        serviceRoleDO.setUsername("   ");
        assertEquals("   ", serviceRoleDO.getUsername());
    }
}
