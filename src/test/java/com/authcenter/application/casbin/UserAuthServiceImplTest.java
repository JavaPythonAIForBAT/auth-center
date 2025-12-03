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

import com.authcenter.common.config.CasbinConfig;
import com.authcenter.common.config.CommunityServiceConfig;
import com.authcenter.common.config.CommunityServiceProperties;
import com.authcenter.common.config.EnforcerProperties;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserAuthServiceImplTest {

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private CasbinConfig casbinConfig;

    @Mock
    private CommunityServiceConfig communityServiceConfig;

    @InjectMocks
    private UserAuthServiceImpl userAuthService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service", new EnforcerProperties())));
    }

    // 测试正常路径
    @Test
    public void testHasPermission_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        when(enforcer.enforce("user1", "resource1", "role1")).thenReturn(true);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.hasPermission("service1", "user1", "resource1", "role1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况
    @Test
    public void testHasPermission_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.hasPermission("service1", "user1", "resource1", "role1");

        assertEquals(HttpStatus.FORBIDDEN, responseEntity.getStatusCode());
    }

    // 测试正常路径(租户领域)
    @Test
    public void testHasPermissionDom_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        when(enforcer.enforce("user1", "domain1", "resource1", "role1")).thenReturn(true);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.hasPermissionDom("service1", "user1", "resource1", "role1", "domain1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(租户领域)
    @Test
    public void testHasPermissionDom_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.hasPermissionDom("service1", "user1", "resource1", "role1", "domain1");

        assertEquals(HttpStatus.FORBIDDEN, responseEntity.getStatusCode());
    }

    // 测试正常路径(操作权限)
    @Test
    public void testHasPermissionAction_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        when(enforcer.enforce("user1", "resource1", "action1")).thenReturn(true);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.hasPermissionAction("service1", "user1", "resource1", "action1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(操作权限)
    @Test
    public void testHasPermissionAction_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.hasPermissionAction("service1", "user1", "resource1", "action1");

        assertEquals(HttpStatus.FORBIDDEN, responseEntity.getStatusCode());
    }

    // 测试正常路径(获取权限信息)
    @Test
    public void testGetPermissions_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        when(enforcer.getImplicitRolesForUser("user1")).thenReturn(Arrays.asList("role1"));
        when(enforcer.getImplicitPermissionsForUser("role1")).thenReturn(Arrays.asList(Arrays.asList("sub1", "obj1", "role1")));
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.getPermissions("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(获取权限信息)
    @Test
    public void testGetPermissions_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.getPermissions("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试正常路径(获取仅角色的权限信息)
    @Test
    public void testGetRoleOnlyPermissions_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        when(enforcer.getPermittedActions("user1", "resource1")).thenReturn(new HashSet<>(Arrays.asList("action1")));
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.getRoleOnlyPermissions("service1", "user1", "resource1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(获取仅角色的权限信息)
    @Test
    public void testGetRoleOnlyPermissions_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.getRoleOnlyPermissions("service1", "user1", "resource1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试正常路径(根据角色查询所有用户)
    @Test
    public void testGetRoleOnlyUsers_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        List<List<String>> policy = Arrays.asList(Arrays.asList("user1", "resource1", "role1"));
        when(enforcer.getPolicy()).thenReturn(policy);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.getRoleOnlyUsers("service1", "resource1", "role1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(根据角色查询所有用户)
    @Test
    public void testGetRoleOnlyUsers_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.getRoleOnlyUsers("service1", "resource1", "role1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试正常路径(获取角色详细信息)
    @Test
    public void testGetRoleOnlyDetail_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        List<List<String>> permissionsForUser = Arrays.asList(Arrays.asList("user1", "resource1", "role1"));
        when(enforcer.getPermissionsForUser("user1")).thenReturn(permissionsForUser);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.getRoleOnlyDetail("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(获取角色详细信息)
    @Test
    public void testGetRoleOnlyDetail_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.getRoleOnlyDetail("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试正常路径(获取带域的角色权限信息)
    @Test
    public void testGetRoleOnlyDomPermissions_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        List<List<String>> permissionsForUser = Arrays.asList(Arrays.asList("user1", "domain1", "resource1", "role1"));
        when(enforcer.getPermissionsForUserInDomain("user1", "domain1")).thenReturn(permissionsForUser);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.getRoleOnlyDomPermissions("service1", "user1", "domain1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(获取带域的角色权限信息)
    @Test
    public void testGetRoleOnlyDomPermissions_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.getRoleOnlyDomPermissions("service1", "user1", "domain1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试正常路径(获取带域角色详细信息)
    @Test
    public void testGetRoleOnlyDomDetail_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        List<List<String>> permissionsForUser = Arrays.asList(Arrays.asList("user1", "domain1", "resource1", "role1"));
        when(enforcer.getPermissionsForUser("user1")).thenReturn(permissionsForUser);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.getRoleOnlyDomDetail("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(获取带域角色详细信息)
    @Test
    public void testGetRoleOnlyDomDetail_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.getRoleOnlyDomDetail("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试正常路径(获取社区角色)
    @Test
    public void testGetRolesByCommunity_HappyPath() {
        Enforcer enforcer = mock(Enforcer.class);
        List<List<String>> permissionsForUser = Arrays.asList(Arrays.asList("user1", "resource1", "role1"));
        when(enforcer.getPermissionsForUser("user1")).thenReturn(permissionsForUser);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);
        CommunityServiceProperties communityServiceProperties = new CommunityServiceProperties();
        communityServiceProperties.setServices(Arrays.asList("service1"));
        when(communityServiceConfig.getService("community1")).thenReturn(communityServiceProperties);
        when(enforcer.getPermissionsForUser("user1")).thenReturn(new ArrayList<>());
        ResponseEntity responseEntity = userAuthService.getRolesByCommunity("community1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试社区不存在的情况(获取社区角色)
    @Test
    public void testGetRolesByCommunity_CommunityNotFound() {
        when(communityServiceConfig.getService("community1")).thenReturn(null);

        ResponseEntity responseEntity = userAuthService.getRolesByCommunity("community1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(获取社区角色)
    @Test
    public void testGetRolesByCommunity_ServiceNotFound() {
        CommunityServiceProperties communityServiceProperties = new CommunityServiceProperties();
        communityServiceProperties.setServices(Arrays.asList("service1"));
        when(communityServiceConfig.getService("community1")).thenReturn(null);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.getRolesByCommunity("community1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试资源不存在的情况(获取角色详细信息)
    @Test
    public void testGetRoleOnlyDetail_ResourceNotFound() {
        Enforcer enforcer = mock(Enforcer.class);
        when(enforcer.getPermissionsForUser("user1")).thenReturn(new ArrayList<>());
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);

        ResponseEntity responseEntity = userAuthService.getRoleOnlyDetail("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试用户不存在的情况(获取角色详细信息)
    @Test
    public void testGetRoleOnlyDetail_UserNotFound() {
        Enforcer enforcer = mock(Enforcer.class);
        when(enforcer.getPermissionsForUser("user1")).thenReturn(null);
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>(Map.of("service1", new EnforcerProperties())));
        when(casbinServiceContext.getService("service1")).thenReturn(enforcer);
        when(enforcer.getPermissionsForUser("user1")).thenReturn(new ArrayList<>());

        ResponseEntity responseEntity = userAuthService.getRoleOnlyDetail("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试空用户列表的情况(获取详细资源)
    @Test
    public void testGetDetailResource_EmptySubs() {
        ResponseEntity responseEntity = userAuthService.getDetailResource("service1", "");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    // 测试服务不存在的情况(获取详细资源)
    @Test
    public void testGetDetailResource_ServiceNotFound() {
        when(casbinConfig.getServiceInfo()).thenReturn(new HashMap<>());

        ResponseEntity responseEntity = userAuthService.getDetailResource("service1", "user1");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }
}
