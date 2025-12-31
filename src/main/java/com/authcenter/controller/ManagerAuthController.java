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

import com.authcenter.aop.AuthingUserToken;
import com.authcenter.application.casbin.ManagerAuthService;
import com.authcenter.application.casbin.dto.AuthQueryParamDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(value = "/auth-manager")
@RestController
public class ManagerAuthController {
    /**
     * 注入ManagerAuthService.
     */
    @Autowired
    private ManagerAuthService managerAuthService;

    /**
     * 查询权限.
     * @param servletRequest request
     * @param authQueryParamDTO authQueryParamDTO
     * @return ResponseEntity
     */
    @AuthingUserToken
    @RequestMapping(value = "/query/auth", method = RequestMethod.POST)
    public ResponseEntity checkRoleOnly(HttpServletRequest servletRequest,
                                        @Valid @RequestBody AuthQueryParamDTO authQueryParamDTO) {
        return managerAuthService.queryAuth(servletRequest, authQueryParamDTO);
    }

    /**
     * 查询权限.
     * @param servletRequest request
     * @return ResponseEntity
     */
    @AuthingUserToken
    @RequestMapping(value = "/user/permissions", method = RequestMethod.GET)
    public ResponseEntity getUserPermissions(HttpServletRequest servletRequest) {
        return managerAuthService.getUserPermissions(servletRequest);
    }

    @AuthingUserToken
    @RequestMapping(value = "/query/sigs", method = RequestMethod.GET)
    public ResponseEntity getSigs(@RequestParam("community") String community) {
        return managerAuthService.getSigs(community);
    }

    @AuthingUserToken
    @RequestMapping(value = "/query/repos", method = RequestMethod.GET)
    public ResponseEntity getRepos(@RequestParam("community") String community) {
        return managerAuthService.getRepos(community);
    }
}
