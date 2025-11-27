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

import com.authcenter.application.casbin.dto.AuthQueryParamDTO;
import com.authcenter.application.casbin.ManagerAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ManagerAuthController.class)
public class ManagerAuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManagerAuthService managerAuthService;

    private AuthQueryParamDTO authQueryParamDTO;

    @BeforeEach
    public void setup() {
        authQueryParamDTO = new AuthQueryParamDTO();
    }

    // 测试正常路径
    @Test
    public void testCheckRoleOnly_HappyPath() throws Exception {
        when(managerAuthService.queryAuth(any(AuthQueryParamDTO.class))).thenReturn(ResponseEntity.ok().build());
        mockMvc.perform(MockMvcRequestBuilders.post("/auth-manager/query/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"testUser\",\"role\":\"testRole\",\"resource\":\"testResource\",\"action\":\"testAction\"}"))
                .andExpect(status().isOk());
    }
}
