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

import com.authcenter.aop.AuthingApiToken;
import com.authcenter.application.casbin.UserAuthService;
import com.authcenter.cronjob.SyncAuthMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(value = "/auth-api")
@RestController
public class UserAuthApiController {
    /**
     * 注入 UserAuthService.
     */
    @Autowired
    private UserAuthService userAuthService;

    /**
     * 检查用户是否有某个角色的权限.
     * @param service
     * @param sub
     * @param obj
     * @param role
     * @return 返回 ResponseEntity.
     */
    @AuthingApiToken
    @RequestMapping(value = "/check/roleOnly", method = RequestMethod.GET)
    public ResponseEntity checkRoleOnly(@RequestParam("service") String service,
                                        @RequestParam("sub") String sub,
                                        @RequestParam("obj") String obj, @RequestParam("role") String role) {
        return userAuthService.hasPermission(service, sub, obj, role);
    }

    /**
     * 获取用户的所有权限.
     * @param service
     * @param sub
     * @return 返回权限信息
     */
    @AuthingApiToken
    @RequestMapping(value = "/detail/roleOnly", method = RequestMethod.GET)
    public ResponseEntity getRoleOnly(@RequestParam("service") String service, @RequestParam("sub") String sub) {
        return userAuthService.getRoleOnlyDetail(service, sub);
    }

    /**
     * 获取用户的所有资源权限.
     * @param service
     * @param subs
     * @return 返回资源
     */
    @AuthingApiToken
    @RequestMapping(value = "/detail/resource", method = RequestMethod.GET)
    public ResponseEntity getDetailResource(@RequestParam("service") String service,
                                            @RequestParam("subs") String subs) {
        return userAuthService.getDetailResource(service, subs);
    }

    /**
     * 获取用户信息.
     * @param service
     * @param role
     * @param obj
     * @return 返回用户信息
     */
    @AuthingApiToken
    @RequestMapping(value = "/users/roleOnly", method = RequestMethod.GET)
    public ResponseEntity getRoleOnlyUsers(@RequestParam("service") String service, @RequestParam("role") String role,
                                      @RequestParam("obj") String obj) {
        return userAuthService.getRoleOnlyUsers(service, obj, role);
    }

    /**
     * 获取用户的所有角色.
     * @param sub
     * @param community
     * @return 返回角色
     */
    @AuthingApiToken
    @RequestMapping(value = "/roles", method = RequestMethod.GET)
    public ResponseEntity roles(@RequestParam("sub") String sub,
                                      @RequestParam("community") String community) {
        return userAuthService.getRolesByCommunity(community, sub);
    }

    /**
     * 同步用户权限.
     * @param syncAuthMessage
     * @return 返回结果
     */
    @AuthingApiToken
    @RequestMapping(value = "/webhook/sync", method = RequestMethod.POST)
    public ResponseEntity sync(@RequestBody SyncAuthMessage syncAuthMessage) {
        return userAuthService.authSync(syncAuthMessage);
    }
}
