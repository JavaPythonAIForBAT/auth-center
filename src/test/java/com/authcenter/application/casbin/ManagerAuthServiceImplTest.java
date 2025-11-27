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
import com.authcenter.domain.manager.gateway.ManagerAuthGateway;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class ManagerAuthServiceImplTest {

    @InjectMocks
    private ManagerAuthServiceImpl managerAuthService;

    @Mock
    private ManagerAuthGateway managerAuthGateway;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    // 正常路径测试：查询用户名权限时角色列表不为空
    public void testQueryAuth_HappyPath() {
        AuthQueryParamDTO authQueryParamDTO = new AuthQueryParamDTO();
        authQueryParamDTO.setCommunity("testCommunity");
        authQueryParamDTO.setSubType("username");
        authQueryParamDTO.setSub("testUser");
        authQueryParamDTO.setRoles(List.of("service1:role1", "service2:role2"));

        List<ServiceRoleDO> expectedServiceRoleDOS = new ArrayList<>();
        expectedServiceRoleDOS.add(new ServiceRoleDO());
        expectedServiceRoleDOS.add(new ServiceRoleDO());

        when(managerAuthGateway.queryRoles(anyMap(), eq("testUser"), eq(false))).thenReturn(expectedServiceRoleDOS);

        ResponseEntity responseEntity = managerAuthService.queryAuth(authQueryParamDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    @Test
    // 正常路径测试：查询用户名权限时角色列表为空
    public void testQueryAuth_NoRoles() {
        AuthQueryParamDTO authQueryParamDTO = new AuthQueryParamDTO();
        authQueryParamDTO.setCommunity("testCommunity");
        authQueryParamDTO.setSubType("username");
        authQueryParamDTO.setSub("testUser");
        authQueryParamDTO.setRoles(new ArrayList<>());

        List<ServiceRoleDO> expectedServiceRoleDOS = new ArrayList<>();

        when(managerAuthGateway.getService("testCommunity")).thenReturn(List.of("service1"));
        when(managerAuthGateway.queryRoles(anyMap(), eq("testUser"), eq(false))).thenReturn(expectedServiceRoleDOS);

        ResponseEntity responseEntity = managerAuthService.queryAuth(authQueryParamDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    @Test
    // 边界测试：角色格式错误
    public void testQueryAuth_InvalidRoleFormat() {
        AuthQueryParamDTO authQueryParamDTO = new AuthQueryParamDTO();
        authQueryParamDTO.setCommunity("testCommunity");
        authQueryParamDTO.setSubType("username");
        authQueryParamDTO.setSub("testUser");
        authQueryParamDTO.setRoles(List.of("service1:role1", "service2role2"));

        ResponseEntity responseEntity = managerAuthService.queryAuth(authQueryParamDTO);
        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    }

    @Test
    // 边界测试：子类型不支持
    public void testQueryAuth_UnsupportedSubType() {
        AuthQueryParamDTO authQueryParamDTO = new AuthQueryParamDTO();
        authQueryParamDTO.setCommunity("testCommunity");
        authQueryParamDTO.setSubType("unsupportedSubType");
        authQueryParamDTO.setSub("testUser");
        authQueryParamDTO.setRoles(List.of("service1:role1", "service2:role2"));

        ResponseEntity responseEntity = managerAuthService.queryAuth(authQueryParamDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    @Test
    // 异常路径测试：网关方法抛出异常
    public void testQueryAuth_Exception() {
        AuthQueryParamDTO authQueryParamDTO = new AuthQueryParamDTO();
        authQueryParamDTO.setCommunity("testCommunity");
        authQueryParamDTO.setSubType("username");
        authQueryParamDTO.setSub("testUser");
        authQueryParamDTO.setRoles(List.of("service1:role1", "service2:role2"));

        when(managerAuthGateway.queryRoles(anyMap(), eq("testUser"), eq(false))).thenThrow(new RuntimeException("test exception"));

        ResponseEntity responseEntity = managerAuthService.queryAuth(authQueryParamDTO);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, responseEntity.getStatusCode());
    }
}
