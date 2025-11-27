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

package com.authcenter.infrastructure.user;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyDomVO;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyVO;
import com.authcenter.application.casbin.vo.ResourceVO;
import com.authcenter.application.casbin.vo.ServiceRoleVO;
import com.authcenter.common.config.CasbinConfig;
import com.authcenter.common.config.CommunityServiceProperties;
import com.authcenter.common.config.EnforcerProperties;
import com.authcenter.common.constant.CommonConstant;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAuthGatewayImplTest {

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private CasbinConfig casbinConfig;

    @InjectMocks
    private UserAuthGatewayImpl userAuthGateway;

    private Enforcer mockEnforcer;

    @BeforeEach
    void setUp() {
        mockEnforcer = mock(Enforcer.class);
    }

    @Test
    void hasPermission_ServiceNotExists_ReturnsFalse() {
        // Given
        String service = "nonexistent";
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        // When
        Boolean result = userAuthGateway.hasPermission(service, "user1", "obj1", "role1");

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void hasPermission_ValidServiceAndEnforceTrue_ReturnsTrue() {
        // Given
        String service = "svc1";
        Map<String, EnforcerProperties> serviceInfo = new HashMap<>();
        serviceInfo.put(service, new EnforcerProperties());
        when(casbinConfig.getServiceInfo()).thenReturn(serviceInfo);
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockEnforcer.enforce("user1", "obj1", "role1")).thenReturn(true);

        // When
        Boolean result = userAuthGateway.hasPermission(service, "user1", "obj1", "role1");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void isServiceValid_Exists_ReturnsTrue() {
        String service = "svc1";
        Map<String, EnforcerProperties> serviceInfo = new HashMap<>();
        serviceInfo.put(service, new EnforcerProperties());
        when(casbinConfig.getServiceInfo()).thenReturn(serviceInfo);

        assertThat(userAuthGateway.isServiceValid(service)).isTrue();
    }

    @Test
    void hasPermissionDomain_CallsEnforceWithDomain_ReturnsTrue() {
        String service = "svc1";
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockEnforcer.enforce("user1", "dom1", "obj1", "role1")).thenReturn(true);

        Boolean result = userAuthGateway.hasPermissionDomain(service, "user1", "obj1", "role1", "dom1");
        assertThat(result).isTrue();
    }

    @Test
    void getRoles_ReturnsImplicitRoles() {
        String service = "svc1";
        List<String> roles = Arrays.asList("admin", "user");
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockEnforcer.getImplicitRolesForUser("user1")).thenReturn(roles);

        List<String> result = userAuthGateway.getRoles(service, "user1");
        assertThat(result).containsExactly("admin", "user");
    }

    @Test
    void getPermissions_ReturnsPermittedActions() {
        String service = "svc1";
        Set<String> actions = Set.of("read", "write");
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockEnforcer.getPermittedActions("user1", "obj1")).thenReturn(actions);

        Set<String> result = userAuthGateway.getPermissions(service, "user1", "obj1");
        assertThat(result).containsExactlyInAnyOrder("read", "write");
    }

    @Test
    void getRoleOnlyDomPermissions_ParsesPermissionsCorrectly() {
        String service = "svc1";
        String sub = "user1", domain = "dom1";
        List<List<String>> rawPerms = List.of(
                Arrays.asList("user1", "dom1", "obj1", "role1"),
                Arrays.asList("user1", "dom1", "obj2", "role2")
        );
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockEnforcer.getPermissionsForUserInDomain(sub, domain)).thenReturn(rawPerms);

        List<PermissionRoleOnlyDomVO> result = userAuthGateway.getRoleOnlyDomPermissions(service, sub, domain);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getDomain()).isEqualTo("dom1");
        assertThat(result.get(0).getObj()).isEqualTo("obj1");
        assertThat(result.get(0).getRole()).isEqualTo("role1");
    }

    @Test
    void getRoleOnlyDomDetail_ParsesAllPermissions() {
        String service = "svc1";
        String sub = "user1";
        List<List<String>> rawPerms = List.of(
                Arrays.asList("user1", "dom1", "obj1", "role1")
        );
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockEnforcer.getPermissionsForUser(sub)).thenReturn(rawPerms);

        List<PermissionRoleOnlyDomVO> result = userAuthGateway.getRoleOnlyDomDetail(service, sub);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDomain()).isEqualTo("dom1");
        assertThat(result.get(0).getObj()).isEqualTo("obj1");
        assertThat(result.get(0).getRole()).isEqualTo("role1");
    }

    @Test
    void getRolesByCommunity_HandlesRoleOnlyDomModel() {
        CommunityServiceProperties props = new CommunityServiceProperties();
        props.setServices(Arrays.asList("svc1"));

        EnforcerProperties enforcerProps = new EnforcerProperties();
        enforcerProps.setAuthModelType(CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY_DOM);
        Map<String, EnforcerProperties> serviceInfo = new HashMap<>();
        serviceInfo.put("svc1", enforcerProps);
        when(casbinConfig.getServiceInfo()).thenReturn(serviceInfo);

        List<List<String>> rawPerms = List.of(
                Arrays.asList("user1", "dom1", "obj1", "roleA")
        );
        when(casbinServiceContext.getService("svc1")).thenReturn(mockEnforcer);
        when(mockEnforcer.getPermissionsForUser("user1")).thenReturn(rawPerms);

        List<ServiceRoleVO> result = userAuthGateway.getRolesByCommunity(props, "user1");

        assertThat(result).hasSize(1);
        ServiceRoleVO vo = result.get(0);
        assertThat(vo.getService()).isEqualTo("svc1");
        assertThat(vo.getRoles()).contains("roleA");
    }

    @Test
    void getRoleOnlyUsers_FiltersByObjAndRole() {
        String service = "svc1";
        List<List<String>> policies = List.of(
                Arrays.asList("alice", "obj1", "role1"),
                Arrays.asList("bob", "obj1", "role1"),
                Arrays.asList("charlie", "obj2", "role1")
        );
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockEnforcer.getPolicy()).thenReturn(policies);

        Set<String> result = userAuthGateway.getRoleOnlyUsers(service, "obj1", "role1");
        assertThat(result).containsExactlyInAnyOrder("alice", "bob");
    }

    @Test
    void getRoleOnlyDetails_ParsesTwoFieldPermissions() {
        String service = "svc1";
        String sub = "user1";
        List<List<String>> rawPerms = List.of(
                Arrays.asList("user1", "obj1", "role1"),
                Arrays.asList("user1", "obj2", "role2")
        );
        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);
        when(mockEnforcer.getPermissionsForUser(sub)).thenReturn(rawPerms);

        List<PermissionRoleOnlyVO> result = userAuthGateway.getRoleOnlyDetails(service, sub);
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getObj()).isEqualTo("obj1");
        assertThat(result.get(0).getRole()).isEqualTo("role1");
    }

    @Test
    void getAllResources_SplitsSubsAndMapsCorrectly() {
        String service = "svc1";
        String subs = "user1,user2";

        when(casbinServiceContext.getService(service)).thenReturn(mockEnforcer);

        when(mockEnforcer.getPermissionsForUser("user1"))
                .thenReturn(List.of(Arrays.asList("user1", "obj1", "type1")));
        when(mockEnforcer.getPermissionsForUser("user2"))
                .thenReturn(List.of(Arrays.asList("user2", "obj2", "type2")));

        Map<String, List<ResourceVO>> result = userAuthGateway.getAllResources(service, subs);

        assertThat(result).hasSize(2);
    }
}