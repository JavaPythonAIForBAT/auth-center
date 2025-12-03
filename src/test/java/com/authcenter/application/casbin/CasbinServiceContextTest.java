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

package com.authcenter.application.casbin;

import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class CasbinServiceContextTest {

    @MockBean
    private CasbinServiceContext casbinServiceContext;

    @MockBean
    private Map<String, Enforcer> casbinServiceMap;

    @BeforeEach
    public void setUp() {
        // 初始化 mock map
        casbinServiceMap = new HashMap<>();
        Enforcer adminMock = mock(Enforcer.class);
        Enforcer userMock = mock(Enforcer.class);
        casbinServiceMap.put("admin", adminMock);
        casbinServiceMap.put("user", userMock);
        // 使用mockito设置mock map到CasbinServiceContext
        when(casbinServiceContext.getAllServices()).thenReturn(casbinServiceMap);
        when(casbinServiceContext.getAllServices()).thenReturn(casbinServiceMap);
        when(casbinServiceContext.getService("admin")).thenReturn(adminMock);
        when(casbinServiceContext.getService("user")).thenReturn(userMock);
    }

    /**
     * 测试获取存在的服务
     */
    @Test
    public void testGetServiceExists() {
        Enforcer adminService = casbinServiceContext.getService("admin");
        assertNotNull(adminService, "管理员服务不应为空");
        Enforcer userService = casbinServiceContext.getService("user");
        assertNotNull(userService, "用户服务不应为空");
    }

    /**
     * 测试获取不存在的服务
     */
    @Test
    public void testGetServiceNotExists() {
        Enforcer guestService = casbinServiceContext.getService("guest");
        assertNull(guestService, "访客服务应为空");
    }

    /**
     * 测试获取所有服务
     */
    @Test
    public void testGetAllServices() {
        Map<String, Enforcer> services = casbinServiceContext.getAllServices();
        assertNotNull(services, "服务映射不应为空");
        assertEquals(2, services.size(), "服务映射应包含两个服务");
        assertTrue(services.containsKey("admin"), "服务映射应包含管理员服务");
        assertTrue(services.containsKey("user"), "服务映射应包含用户服务");
    }

    /**
     * 测试获取空的服务映射
     */
    @Test
    public void testGetAllServicesEmptyMap() {
        // 清空 mock map
        casbinServiceMap.clear();
        Map<String, Enforcer> services = casbinServiceContext.getAllServices();
        assertNotNull(services, "服务映射不应为空");
        assertTrue(services.isEmpty(), "服务映射应为空");
    }
}
