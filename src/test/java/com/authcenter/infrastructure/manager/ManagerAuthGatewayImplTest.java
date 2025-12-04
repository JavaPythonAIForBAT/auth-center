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
import com.authcenter.application.casbin.dto.AuthQueryParamDTO;
import com.authcenter.common.config.CasbinConfig;
import com.authcenter.common.config.EnforcerProperties;
import com.authcenter.common.constant.CommonConstant;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ManagerAuthGatewayImplTest {

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private CasbinConfig casbinConfig;

    @InjectMocks
    private ManagerAuthGatewayImpl managerAuthGateway;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testQueryRolesByService_NormalCase() {
        // Arrange
        String service = "community_service";
        Set<String> subs = Set.of("user1", "user2");

        Enforcer mockEnforcer = mock(Enforcer.class);
        EnforcerProperties mockProps = mock(EnforcerProperties.class);

        when(casbinConfig.getServiceInfo()).thenReturn(Map.of(service, mockProps));
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockProps.getAuthModelType()).thenReturn(CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY); // 假设普通模型

        // 模拟 policy: [sub, obj, role]
        List<List<String>> policies = Arrays.asList(
                Arrays.asList("user1", "obj1", "role1"),
                Arrays.asList("user2", "obj2", "role2"),
                Arrays.asList("user3", "obj3", "role3") // 不在 subs 中，应被过滤
        );
        when(mockEnforcer.getPolicy()).thenReturn(policies);

        // Act
        Map<String, List<ServiceRoleDO>> result = managerAuthGateway.queryRolesByService(service, subs);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsKey("user1"));
        assertTrue(result.containsKey("user2"));

        ServiceRoleDO role1 = result.get("user1").get(0);
        assertEquals("role1", role1.getRole());
        assertEquals("obj1", role1.getObj());
        assertEquals(service, role1.getService());
    }

    @Test
    void testQueryRoles_WithSubAndIsLikeTrue() {
        // Arrange
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setSub("alice");
        dto.setCommunity("mycommunity");

        Map<String, List<String>> roleMap = new HashMap<>();
        roleMap.put("serviceA", Arrays.asList("admin", "viewer"));

        Enforcer mockEnforcer = mock(Enforcer.class);
        EnforcerProperties mockProps = mock(EnforcerProperties.class);

        when(casbinConfig.getServiceInfo()).thenReturn(Map.of("serviceA", mockProps));
        when(casbinServiceContext.getService("serviceA")).thenReturn(mockEnforcer);
        when(mockProps.getAuthModelType()).thenReturn(CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY);

        // policies: sub 包含 "alice" 的才保留
        List<List<String>> policies = Arrays.asList(
                Arrays.asList("alice_wang", "obj1", "admin"),   // 包含 alice → 保留
                Arrays.asList("bob", "obj2", "viewer"),         // 不包含 → 过滤
                Arrays.asList("alice", "obj3", "admin")         // 等于 → 也保留（contains）
        );
        when(mockEnforcer.getPolicy()).thenReturn(policies);

        // Act
        Map<String, List<ServiceRoleDO>> result = managerAuthGateway.queryRoles(roleMap, dto, true);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsKey("alice_wang"));
        assertTrue(result.containsKey("alice"));
    }

    @Test
    void testQueryRoles_WithReposFilter_ReturnsEmptyWhenNoMatch() {
        // Arrange
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity("mycommunity");
        dto.setRepos(Arrays.asList("repoX"));

        Map<String, List<String>> roleMap = Map.of("serviceA", List.of("admin"));

        // Mock SIG_RESOURCE enforcer (for repos)
        Enforcer sigResourceEnforcer = mock(Enforcer.class);
        when(casbinServiceContext.getService("mycommunity" + CommonConstant.AUTH_TABLE_SIG_RESOURCE))
                .thenReturn(sigResourceEnforcer);

        // No matching repo policy → sigs = empty
        when(sigResourceEnforcer.getPolicy()).thenReturn(List.of(
                Arrays.asList("sig1", "repoY", CommonConstant.SIG_RESOURCE_REPO) // repoY ≠ repoX
        ));

        // Act
        Map<String, List<ServiceRoleDO>> result = managerAuthGateway.queryRoles(roleMap, dto, false);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testQueryRoles_WithSigsAndReposIntersection() {
        // Arrange
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity("mycommunity");
        dto.setRepos(List.of("repo1"));
        dto.setSigs(List.of("sigA", "sigB"));

        Map<String, List<String>> roleMap = Map.of("serviceA", List.of("admin"));

        // Step 1: Mock SIG_RESOURCE enforcer to get sigs from repos
        Enforcer sigResourceEnforcer = mock(Enforcer.class);
        when(casbinServiceContext.getService("mycommunity" + CommonConstant.AUTH_TABLE_SIG_RESOURCE))
                .thenReturn(sigResourceEnforcer);
        when(sigResourceEnforcer.getPolicy()).thenReturn(List.of(
                Arrays.asList("sigA", "repo1", CommonConstant.SIG_RESOURCE_REPO),
                Arrays.asList("sigC", "repo1", CommonConstant.SIG_RESOURCE_REPO) // sigC not in dto.sigs
        ));

        // Step 2: Mock SIG enforcer to get users from sigs (intersection: only sigA)
        Enforcer sigEnforcer = mock(Enforcer.class);
        when(casbinServiceContext.getService("mycommunity" + CommonConstant.AUTH_TABLE_SIG))
                .thenReturn(sigEnforcer);
        when(sigEnforcer.getPolicy()).thenReturn(List.of(
                Arrays.asList("user1", "sigA"),
                Arrays.asList("user2", "sigB") // sigB not in filtered sigs (only sigA from repo)
        ));

        // Step 3: Mock serviceA enforcer
        Enforcer serviceEnforcer = mock(Enforcer.class);
        EnforcerProperties props = mock(EnforcerProperties.class);
        when(casbinConfig.getServiceInfo()).thenReturn(Map.of("serviceA", props));
        when(casbinServiceContext.getService("serviceA")).thenReturn(serviceEnforcer);
        when(props.getAuthModelType()).thenReturn(CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY);

        when(serviceEnforcer.getPolicy()).thenReturn(List.of(
                Arrays.asList("user1", "obj1", "admin"), // user1 is in filtered users
                Arrays.asList("user3", "obj2", "admin")  // user3 not in users → filtered out
        ));

        // Act
        Map<String, List<ServiceRoleDO>> result = managerAuthGateway.queryRoles(roleMap, dto, false);

        // Assert
        assertEquals(1, result.size());
        assertTrue(result.containsKey("user1"));
        assertEquals("admin", result.get("user1").get(0).getRole());
    }
}