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

import com.authcenter.application.casbin.dto.AuthQueryParamDTO;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyVO;
import com.authcenter.domain.manager.gateway.ManagerAuthGateway;
import com.authcenter.domain.user.gateway.UserAuthGateway;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagerAuthServiceImplTest {

    @Mock
    private ManagerAuthGateway managerAuthGateway;

    @Mock
    private UserAuthGateway userAuthGateway;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private ManagerAuthServiceImpl managerAuthService;

    private static final String USERNAME = "testuser";
    private static final String COMMUNITY = "mycommunity";

    @BeforeEach
    void setUp() {
        when(servletRequest.getAttribute("username")).thenReturn(USERNAME);
    }

    // -------------------------
    // queryAuth 测试
    // -------------------------

    @Test
    void queryAuth_NoPermission_ReturnsForbidden() {
        // Given
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity(COMMUNITY);
        when(userAuthGateway.hasPermission("all_authing_authcenter", USERNAME, COMMUNITY, "admin"))
                .thenReturn(false);

        // When
        ResponseEntity<?> response = managerAuthService.queryAuth(servletRequest, dto);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void queryAuth_EmptyRoles_Success() {
        // Given
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity(COMMUNITY);
        dto.setSub(USERNAME);
        dto.setSubType("username");

        List<String> services = Arrays.asList("svc1", "svc2");
        when(userAuthGateway.hasPermission(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);
        when(managerAuthGateway.getService(COMMUNITY)).thenReturn(services);

        Map<String, List<ServiceRoleDO>> mockResult = new HashMap<>();
        when(managerAuthGateway.queryRoles(anyMap(), eq(dto), eq(false)))
                .thenReturn(mockResult);

        // When
        ResponseEntity<?> response = managerAuthService.queryAuth(servletRequest, dto);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void queryAuth_ValidRoles_Success() {
        // Given
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity(COMMUNITY);
        dto.setSub(USERNAME);
        dto.setSubType("username");
        dto.setRoles(Arrays.asList("svc1:role1", "svc2:role2"));

        when(userAuthGateway.hasPermission(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);

        Map<String, List<String>> expectedRoleMap = new HashMap<>();
        expectedRoleMap.put("svc1", Arrays.asList("role1"));
        expectedRoleMap.put("svc2", Arrays.asList("role2"));

        Map<String, List<ServiceRoleDO>> mockResult = new HashMap<>();
        when(managerAuthGateway.queryRoles(argThat(map -> map.equals(expectedRoleMap)), eq(dto), eq(false)))
                .thenReturn(mockResult);

        // When
        ResponseEntity<?> response = managerAuthService.queryAuth(servletRequest, dto);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void queryAuth_InvalidRoleFormat_ReturnsBadRequest() {
        // Given
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity(COMMUNITY);
        dto.setSub(USERNAME);
        dto.setSubType("username");
        dto.setRoles(Collections.singletonList("invalid_format")); // missing ':'

        when(userAuthGateway.hasPermission(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);

        // When
        ResponseEntity<?> response = managerAuthService.queryAuth(servletRequest, dto);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void queryAuth_UnsupportedSubType_ReturnsEmptyList() {
        // Given
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity(COMMUNITY);
        dto.setSub(USERNAME);
        dto.setSubType("unsupported_type");

        when(userAuthGateway.hasPermission(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);

        // When
        ResponseEntity<?> response = managerAuthService.queryAuth(servletRequest, dto);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) ((Map<?, ?>) response.getBody()).get("data")).isEmpty();
    }

    @Test
    void queryAuth_ExceptionThrown_ReturnsInternalServerError() {
        // Given
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity(COMMUNITY);
        when(userAuthGateway.hasPermission(anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("DB error"));

        // When
        ResponseEntity<?> response = managerAuthService.queryAuth(servletRequest, dto);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // -------------------------
    // getUserPermissions 测试
    // -------------------------

    @Test
    void getUserPermissions_Success() {
        // Given
        List<PermissionRoleOnlyVO> permissions = new ArrayList<>();
        when(userAuthGateway.getRoleOnlyDetails("all_authing_authcenter", USERNAME))
                .thenReturn(permissions);

        // When
        ResponseEntity<?> response = managerAuthService.getUserPermissions(servletRequest);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getUserPermissions_ExceptionThrown_ReturnsInternalServerError() {
        // Given
        when(userAuthGateway.getRoleOnlyDetails(anyString(), anyString()))
                .thenThrow(new RuntimeException("Casbin error"));

        // When
        ResponseEntity<?> response = managerAuthService.getUserPermissions(servletRequest);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}