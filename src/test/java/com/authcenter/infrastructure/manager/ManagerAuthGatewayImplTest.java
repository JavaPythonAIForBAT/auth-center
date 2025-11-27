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

package com.authcenter.infrastructure.manager;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.common.config.CasbinConfig;
import com.authcenter.common.config.EnforcerProperties;
import com.authcenter.common.constant.CommonConstant;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class ManagerAuthGatewayImplTest {

    @InjectMocks
    private ManagerAuthGatewayImpl managerAuthGateway;

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private CasbinConfig casbinConfig;

    private Map<String, EnforcerProperties> serviceInfo;
    private Map<String, Enforcer> services;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        serviceInfo = new HashMap<>();
        services = new HashMap<>();

        // 模拟casbinConfig.getServiceInfo()
        when(casbinConfig.getServiceInfo()).thenReturn(serviceInfo);

        // 模拟casbinServiceContext.getService()
        when(casbinServiceContext.getService(anyString())).thenAnswer(invocation -> services.get(invocation.getArgument(0)));

        // 模拟casbinServiceContext.getAllServices()
        when(casbinServiceContext.getAllServices()).thenReturn(Map.of(
                "community1_service1", Mockito.mock(Enforcer.class),
                "community1_service2", Mockito.mock(Enforcer.class),
                "community2_service1", Mockito.mock(Enforcer.class)
        ));
    }

    @Test
    public void testGetService_happyPath() {
        List<String> services = managerAuthGateway.getService("community1");
        assertEquals(2, services.size());
        assertTrue(services.contains("community1_service1"));
        assertTrue(services.contains("community1_service2"));
    }

    @Test
    public void testGetService_noMatchingServices() {
        List<String> services = managerAuthGateway.getService("community3");
        assertTrue(CollectionUtils.isEmpty(services));
    }

    @Test
    public void testGetService_emptyCommunity() {
        List<String> services = managerAuthGateway.getService("");
        assertTrue(CollectionUtils.isEmpty(services));
    }

    @Test
    public void testQueryRoles_happyPath() {
        // 设置serviceInfo
        serviceInfo.put("community1_service1", new EnforcerProperties());
        serviceInfo.get("community1_service1").setAuthModelType(CommonConstant.AUTH_MODEL_TYPE_ROLE_ACTION);

        // 设置services
        Enforcer enforcer = Mockito.mock(Enforcer.class);
        List<List<String>> policy = new ArrayList<>();
        policy.add(List.of("user1", "community1_service1", "role1"));
        policy.add(List.of("user2", "community1_service1", "role2"));
        when(enforcer.getPolicy()).thenReturn(policy);
        services.put("community1_service1", enforcer);

        // 设置roleMap
        Map<String, List<String>> roleMap = Map.of(
                "community1_service1", List.of("role1")
        );

        List<ServiceRoleDO> serviceRoleDOList = managerAuthGateway.queryRoles(roleMap, "user1", false);
        assertEquals(1, serviceRoleDOList.size());
        assertEquals("user1", serviceRoleDOList.get(0).getUsername());
        assertTrue(serviceRoleDOList.get(0).getRoles().contains("role1"));
    }

    @Test
    public void testQueryRoles_noMatchingRoles() {
        // 设置serviceInfo
        serviceInfo.put("community1_service1", new EnforcerProperties());
        serviceInfo.get("community1_service1").setAuthModelType(CommonConstant.AUTH_MODEL_TYPE_ROLE_ACTION);

        // 设置services
        Enforcer enforcer = Mockito.mock(Enforcer.class);
        List<List<String>> policy = new ArrayList<>();
        policy.add(List.of("user1", "community1_service1", "role1"));
        when(enforcer.getPolicy()).thenReturn(policy);
        services.put("community1_service1", enforcer);

        // 设置roleMap
        Map<String, List<String>> roleMap = Map.of(
                "community1_service1", List.of("role2")
        );

        List<ServiceRoleDO> serviceRoleDOList = managerAuthGateway.queryRoles(roleMap, "user1", false);
        assertTrue(CollectionUtils.isEmpty(serviceRoleDOList));
    }

    @Test
    public void testQueryRoles_isLikeMode() {
        // 设置serviceInfo
        serviceInfo.put("community1_service1", new EnforcerProperties());
        serviceInfo.get("community1_service1").setAuthModelType(CommonConstant.AUTH_MODEL_TYPE_ROLE_ACTION);

        // 设置services
        Enforcer enforcer = Mockito.mock(Enforcer.class);
        List<List<String>> policy = new ArrayList<>();
        policy.add(List.of("user1", "community1_service1", "role1"));
        policy.add(List.of("user123", "community1_service1", "role2"));
        when(enforcer.getPolicy()).thenReturn(policy);
        services.put("community1_service1", enforcer);

        // 设置roleMap
        Map<String, List<String>> roleMap = Map.of(
                "community1_service1", List.of("role1", "role2")
        );

        List<ServiceRoleDO> serviceRoleDOList = managerAuthGateway.queryRoles(roleMap, "user1", true);
        assertEquals(1, serviceRoleDOList.size());
    }

    @Test
    public void testQueryRoles_emptyRoleMap() {
        Map<String, List<String>> roleMap = new HashMap<>();

        List<ServiceRoleDO> serviceRoleDOList = managerAuthGateway.queryRoles(roleMap, "user1", false);
        assertTrue(CollectionUtils.isEmpty(serviceRoleDOList));
    }

    @Test
    public void testQueryRoles_emptySub() {
        // 设置serviceInfo
        serviceInfo.put("community1_service1", new EnforcerProperties());
        serviceInfo.get("community1_service1").setAuthModelType(CommonConstant.AUTH_MODEL_TYPE_ROLE_ACTION);

        // 设置services
        Enforcer enforcer = Mockito.mock(Enforcer.class);
        List<List<String>> policy = new ArrayList<>();
        policy.add(List.of("user1", "community1_service1", "role1"));
        when(enforcer.getPolicy()).thenReturn(policy);
        services.put("community1_service1", enforcer);

        // 设置roleMap
        Map<String, List<String>> roleMap = Map.of(
                "community1_service1", List.of("role1")
        );

        List<ServiceRoleDO> serviceRoleDOList = managerAuthGateway.queryRoles(roleMap, "", false);
        assertTrue(CollectionUtils.isEmpty(serviceRoleDOList));
    }

    @Test
    public void testQueryRoles_emptyPolicy() {
        // 设置serviceInfo
        serviceInfo.put("community1_service1", new EnforcerProperties());
        serviceInfo.get("community1_service1").setAuthModelType(CommonConstant.AUTH_MODEL_TYPE_ROLE_ACTION);

        // 设置services
        Enforcer enforcer = Mockito.mock(Enforcer.class);
        when(enforcer.getPolicy()).thenReturn(new ArrayList<>());
        services.put("community1_service1", enforcer);

        // 设置roleMap
        Map<String, List<String>> roleMap = Map.of(
                "community1_service1", List.of("role1")
        );

        List<ServiceRoleDO> serviceRoleDOList = managerAuthGateway.queryRoles(roleMap, "user1", false);
        assertTrue(CollectionUtils.isEmpty(serviceRoleDOList));
    }

    @Test
    public void testQueryRoles_unknownAuthModelType() {
        // 设置serviceInfo
        serviceInfo.put("community1_service1", new EnforcerProperties());
        serviceInfo.get("community1_service1").setAuthModelType("unknown");

        // 设置services
        Enforcer enforcer = Mockito.mock(Enforcer.class);
        List<List<String>> policy = new ArrayList<>();
        policy.add(List.of("user1", "community1_service1", "role1"));
        when(enforcer.getPolicy()).thenReturn(policy);
        services.put("community1_service1", enforcer);

        // 设置roleMap
        Map<String, List<String>> roleMap = Map.of(
                "community1_service1", List.of("role1")
        );

        List<ServiceRoleDO> serviceRoleDOList = managerAuthGateway.queryRoles(roleMap, "user1", false);
        assertTrue(CollectionUtils.isEmpty(serviceRoleDOList));
    }
}
