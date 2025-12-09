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

package com.authcenter.controller;

import com.authcenter.application.casbin.UserAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class UserAuthApiControllerTest {

    @Mock
    private UserAuthService userAuthService;

    @InjectMocks
    private UserAuthApiController userAuthApiController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckRoleOnly_normalPath() {
        // 模拟正常路径
        String service = "service1";
        String sub = "sub1";
        String obj = "obj1";
        String role = "role1";
        ResponseEntity expectedResponse = ResponseEntity.ok("Permission granted");

        when(userAuthService.hasPermission(service, sub, obj, role)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.checkRoleOnly(service, sub, obj, role);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).hasPermission(service, sub, obj, role);
    }

    @Test
    void testGetRoleOnly_normalPath() {
        // 模拟正常路径
        String service = "service1";
        String sub = "sub1";
        ResponseEntity expectedResponse = ResponseEntity.ok("Role only detail");

        when(userAuthService.getRoleOnlyDetail(service, sub)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getRoleOnly(service, sub);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRoleOnlyDetail(service, sub);
    }

    @Test
    void testGetDetailResource_normalPath() {
        // 模拟正常路径
        String service = "service1";
        String subs = "sub1,sub2";
        ResponseEntity expectedResponse = ResponseEntity.ok("Resource detail");

        when(userAuthService.getDetailResource(service, subs)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getDetailResource(service, subs);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getDetailResource(service, subs);
    }

    @Test
    void testGetRoleOnlyUsers_normalPath() {
        // 模拟正常路径
        String service = "service1";
        String role = "role1";
        String obj = "obj1";
        ResponseEntity expectedResponse = ResponseEntity.ok("Role only users");

        when(userAuthService.getRoleOnlyUsers(service, obj, role)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getRoleOnlyUsers(service, role, obj);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRoleOnlyUsers(service, obj, role);
    }

    @Test
    void testRoles_normalPath() {
        // 模拟正常路径
        String sub = "sub1";
        String community = "community1";
        ResponseEntity expectedResponse = ResponseEntity.ok("Roles");

        when(userAuthService.getRolesByCommunity(community, sub)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.roles(sub, community);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRolesByCommunity(community, sub);
    }

    // 边缘情况测试

    @Test
    void testCheckRoleOnly_nullparam() {
        // 模拟空参数
        String service = "";
        String sub = "";
        String obj = "";
        String role = "";
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.hasPermission(service, sub, obj, role)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.checkRoleOnly(service, sub, obj, role);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).hasPermission(service, sub, obj, role);
    }

    @Test
    void testGetRoleOnly_nullparam() {
        // 模拟空参数
        String service = "";
        String sub = "";
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.getRoleOnlyDetail(service, sub)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getRoleOnly(service, sub);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRoleOnlyDetail(service, sub);
    }

    @Test
    void testGetDetailResource_nullparam() {
        // 模拟空参数
        String service = "";
        String subs = "";
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.getDetailResource(service, subs)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getDetailResource(service, subs);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getDetailResource(service, subs);
    }

    @Test
    void testGetRoleOnlyUsers_nullparam() {
        // 模拟空参数
        String service = "";
        String role = "";
        String obj = "";
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.getRoleOnlyUsers(service, obj, role)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getRoleOnlyUsers(service, role, obj);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRoleOnlyUsers(service, obj, role);
    }

    @Test
    void testRoles_nullparam() {
        // 模拟空参数
        String sub = "";
        String community = "";
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.getRolesByCommunity(community, sub)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.roles(sub, community);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRolesByCommunity(community, sub);
    }

    @Test
    void testCheckRoleOnly_nullparam1() {
        // 模拟参数为null
        String service = null;
        String sub = null;
        String obj = null;
        String role = null;
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.hasPermission(service, sub, obj, role)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.checkRoleOnly(service, sub, obj, role);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).hasPermission(service, sub, obj, role);
    }

    @Test
    void testGetRoleOnly_nullparam1() {
        // 模拟参数为null
        String service = null;
        String sub = null;
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.getRoleOnlyDetail(service, sub)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getRoleOnly(service, sub);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRoleOnlyDetail(service, sub);
    }

    @Test
    void testGetDetailResource_nullparam1() {
        // 模拟参数为null
        String service = null;
        String subs = null;
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.getDetailResource(service, subs)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getDetailResource(service, subs);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getDetailResource(service, subs);
    }

    @Test
    void testGetRoleOnlyUsers_nullparam1() {
        // 模拟参数为null
        String service = null;
        String role = null;
        String obj = null;
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.getRoleOnlyUsers(service, obj, role)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.getRoleOnlyUsers(service, role, obj);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRoleOnlyUsers(service, obj, role);
    }

    @Test
    void testRoles_nullparam1() {
        // 模拟参数为null
        String sub = null;
        String community = null;
        ResponseEntity expectedResponse = ResponseEntity.badRequest().body("Invalid parameters");

        when(userAuthService.getRolesByCommunity(community, sub)).thenReturn(expectedResponse);

        ResponseEntity response = userAuthApiController.roles(sub, community);

        assertEquals(expectedResponse, response);
        verify(userAuthService, times(1)).getRolesByCommunity(community, sub);
    }
}
