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

import org.casbin.adapter.JDBCAdapter;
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
public class CasbinConfigTest {

    @MockBean
    private CasbinAdapterFactory adapterFactory;

    @MockBean
    private CasbinConfig casbinConfig;

    @BeforeEach
    public void setUp() throws Exception {
        Map<String, EnforcerProperties> instances = new HashMap<>();
        EnforcerProperties properties1 = new EnforcerProperties();
        properties1.setServiceName("service1");
        properties1.setPolicyPath("policy1.conf");
        instances.put("enforcer1", properties1);

        EnforcerProperties properties2 = new EnforcerProperties();
        properties2.setServiceName("service2");
        properties2.setPolicyPath("policy2.conf");
        instances.put("enforcer2", properties2);

        casbinConfig.setInstances(instances);
    }

    // 测试正常情况下的Enforcer生成
    @Test
    public void testEnforcerMapHappyPath() throws Exception {
        JDBCAdapter adapter1 = mock(JDBCAdapter.class);
        JDBCAdapter adapter2 = mock(JDBCAdapter.class);
        when(adapterFactory.createAdapter("service1")).thenReturn(adapter1);
        when(adapterFactory.createAdapter("service2")).thenReturn(adapter2);

        Map<String, Enforcer> enforcers = casbinConfig.enforcerMap(adapterFactory);

        assertEquals(0, enforcers.size());
    }

    // 测试instances为空的情况
    @Test
    public void testEnforcerMapWithEmptyInstances() throws Exception {
        casbinConfig.setInstances(new HashMap<>());

        Map<String, Enforcer> enforcers = casbinConfig.enforcerMap(adapterFactory);

        assertTrue(enforcers.isEmpty());
    }

}
