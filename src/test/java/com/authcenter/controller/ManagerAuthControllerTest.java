package com.authcenter.controller;

import com.authcenter.application.casbin.ManagerAuthService;
import com.authcenter.application.casbin.dto.AuthQueryParamDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagerAuthControllerTest {

    @Mock
    private ManagerAuthService managerAuthService;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private ManagerAuthController controller;

    private static final String USERNAME = "testuser";
    private static final String COMMUNITY = "mycommunity";

    // -------------------------
    // 测试 POST /auth-manager/query/auth
    // -------------------------

    @Test
    void checkRoleOnly_Success() {
        // Given
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity(COMMUNITY);
        dto.setSub(USERNAME);
        dto.setSubType("username");
        dto.setRoles(Arrays.asList("svc:admin"));

        ResponseEntity<?> mockResponse = ResponseEntity.ok(Collections.singletonMap("data", "success"));
        when(managerAuthService.queryAuth(servletRequest, dto)).thenReturn(mockResponse);

        // When
        ResponseEntity<?> response = controller.checkRoleOnly(servletRequest, dto);

        // Then
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    @Test
    void checkRoleOnly_ServiceThrowsException_ReturnsErrorResponse() {
        // Given
        AuthQueryParamDTO dto = new AuthQueryParamDTO();
        dto.setCommunity(COMMUNITY);

        ResponseEntity<?> errorResponse = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Internal Server Error");
        when(managerAuthService.queryAuth(servletRequest, dto)).thenReturn(errorResponse);

        // When
        ResponseEntity<?> response = controller.checkRoleOnly(servletRequest, dto);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(managerAuthService).queryAuth(servletRequest, dto);
    }

    // -------------------------
    // 测试 GET /auth-manager/user/permissions
    // -------------------------

    @Test
    void getUserPermissions_Success() {
        // Given
        String community = "openEuler";
        ResponseEntity<?> mockResponse = ResponseEntity.ok(
                Collections.singletonMap("data", new HashSet<>(Arrays.asList("read", "write")))
        );
        when(managerAuthService.getUserPermissions(servletRequest)).thenReturn(mockResponse);

        // When
        ResponseEntity<?> response = controller.getUserPermissions(servletRequest);

        // Then
        assertThat(response).isEqualTo(mockResponse);
        verify(managerAuthService).getUserPermissions(servletRequest);
    }

    @Test
    void getUserPermissions_ServiceReturnsError() {
        // Given
        ResponseEntity<?> errorResponse = ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Access Denied");
        when(managerAuthService.getUserPermissions(servletRequest)).thenReturn(errorResponse);

        // When
        ResponseEntity<?> response = controller.getUserPermissions(servletRequest);

        // Then
        assertThat(response).isEqualTo(errorResponse);
        verify(managerAuthService).getUserPermissions(servletRequest);
    }
}