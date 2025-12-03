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

import com.authcenter.application.casbin.vo.PermissionRoleOnlyDomVO;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyVO;
import com.authcenter.application.casbin.vo.ResourceVO;
import com.authcenter.application.casbin.vo.ServiceRoleVO;
import com.authcenter.common.config.CommunityServiceConfig;
import com.authcenter.common.config.CommunityServiceProperties;
import com.authcenter.common.constant.MessageCodeConstant;
import com.authcenter.common.utils.ResultUtil;
import com.authcenter.domain.user.gateway.UserAuthGateway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserAuthServiceImpl implements UserAuthService {
    /**
     * 用户权限网关.
     */
    @Autowired
    private UserAuthGateway userAuthGateway;

    /**
     * 社区服务配置.
     */
    @Autowired
    private CommunityServiceConfig communityServiceConfig;

    /**
     * 是否有权限.
     *
     * @param service 服务
     * @param sub 用户ID
     * @param obj 资源对象
     * @param role 角色
     * @return 返回结果
     */
    @Override
    public ResponseEntity hasPermission(String service, String sub, String obj, String role) {
        HashMap<String, Boolean> checkData = new HashMap<>();
        checkData.put("hasPermission", false);
        if (!userAuthGateway.hasPermission(service, sub, obj, role)) {
            return ResultUtil.result(HttpStatus.FORBIDDEN, MessageCodeConstant.E0002, null, checkData);
        }
        checkData.put("hasPermission", true);
        return ResultUtil.result(HttpStatus.OK, "success", checkData);
    }

    /**
     * 是否有权限(租户领域).
     *
     * @param service 服务
     * @param sub 用户ID
     * @param obj 资源对象
     * @param role 角色
     * @param domain 域
     * @return 返回结果
     */
    @Override
    public ResponseEntity hasPermissionDom(String service, String sub, String obj, String role, String domain) {
        HashMap<String, Boolean> checkData = new HashMap<>();
        checkData.put("hasPermission", false);
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.FORBIDDEN, MessageCodeConstant.E0002, null, checkData);
        }
        if (!userAuthGateway.hasPermissionDomain(service, sub, obj, role, domain)) {
            return ResultUtil.result(HttpStatus.FORBIDDEN, MessageCodeConstant.E0002, null, checkData);
        }
        checkData.put("hasPermission", true);
        return ResultUtil.result(HttpStatus.OK, "success", checkData);
    }

    /**
     * 是否有操作权限.
     *
     * @param service 服务
     * @param sub 用户ID
     * @param obj 资源对象
     * @param action 操作动作
     * @return 返回值
     */
    @Override
    public ResponseEntity hasPermissionAction(String service, String sub, String obj, String action) {
        HashMap<String, Boolean> checkData = new HashMap<>();
        checkData.put("hasPermission", false);
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.FORBIDDEN, MessageCodeConstant.E0002, null, checkData);
        }
        if (!userAuthGateway.hasPermission(service, sub, obj, action)) {
            return ResultUtil.result(HttpStatus.FORBIDDEN, MessageCodeConstant.E0002, null, checkData);
        }
        checkData.put("hasPermission", true);
        return ResultUtil.result(HttpStatus.OK, "success", checkData);
    }

    /**
     * 获取权限信息.
     *
     * @param service 服务ID
     * @param sub 用户ID
     * @return 权限信息
     */
    @Override
    public ResponseEntity getPermissions(String service, String sub) {
        List<String> permissionRoleDetailsVOS = new ArrayList<>();
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.OK, "success", permissionRoleDetailsVOS);
        }
        // 获取角色
        permissionRoleDetailsVOS = userAuthGateway.getRoles(service, sub);
        return ResultUtil.result(HttpStatus.OK, "success", permissionRoleDetailsVOS);
    }

    /**
     * 获取仅角色的权限信息.
     *
     * @param service 服务ID
     * @param sub 用户ID
     * @param obj 资源对象
     * @return 权限信息
     */
    @Override
    public ResponseEntity getRoleOnlyPermissions(String service, String sub, String obj) {
        Set<String> permissionsForUser = new HashSet<>();
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.OK, "success", permissionsForUser);
        }
        // 获取权限
        permissionsForUser = userAuthGateway.getPermissions(service, sub, obj);
        return ResultUtil.result(HttpStatus.OK, "success", permissionsForUser);
    }

    /**
     * 根据角色查询所有用户.
     *
     * @param service 服务
     * @param obj 资源
     * @param role 角色
     * @return 用户列表
     */
    @Override
    public ResponseEntity getRoleOnlyUsers(String service, String obj, String role) {
        Set<String> users = new HashSet<>();
        HashMap<String, Set<String>> userMap = new HashMap<>();
        userMap.put("userIds", users);
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.OK, "success", userMap);
        }
        users.addAll(userAuthGateway.getRoleOnlyUsers(service, obj, role));
        return ResultUtil.result(HttpStatus.OK, "success", userMap);
    }

    /**
     * 获取角色详细信息.
     *
     * @param service 服务ID
     * @param sub 用户ID
     * @return 角色详情
     */
    @Override
    public ResponseEntity getRoleOnlyDetail(String service, String sub) {
        List<PermissionRoleOnlyVO> permissionActionVOS = new ArrayList<>();
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.OK, "success", permissionActionVOS);
        }
        permissionActionVOS.addAll(userAuthGateway.getRoleOnlyDetails(service, sub));
        return ResultUtil.result(HttpStatus.OK, "success", permissionActionVOS);
    }

    /**
     * 获取资源详细信息.
     * @param service 服务
     * @param subs 对象
     * @return
     */
    @Override
    public ResponseEntity getDetailResource(String service, String subs) {
        Map<String, List<ResourceVO>> resourceMap = new HashMap<>();
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.OK, "success", resourceMap);
        }
        resourceMap = userAuthGateway.getAllResources(service, subs);
        return ResultUtil.result(HttpStatus.OK, "success", resourceMap);
    }

    /**
     * 获取带域的角色权限信息.
     *
     * @param service 服务ID
     * @param sub 用户ID
     * @param domain 域
     * @return 权限信息
     */
    @Override
    public ResponseEntity getRoleOnlyDomPermissions(String service, String sub, String domain) {
        List<PermissionRoleOnlyDomVO> permissionRoleOnlyDomVOS = new ArrayList<>();
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.OK, "success", permissionRoleOnlyDomVOS);
        }
        permissionRoleOnlyDomVOS = userAuthGateway.getRoleOnlyDomPermissions(service, sub, domain);
        return ResultUtil.result(HttpStatus.OK, "success", permissionRoleOnlyDomVOS);
    }

    /**
     * 获取带域角色详细信息.
     *
     * @param service 服务ID
     * @param sub 用户ID
     * @return 角色详情
     */
    @Override
    public ResponseEntity getRoleOnlyDomDetail(String service, String sub) {
        List<PermissionRoleOnlyDomVO> permissionRoleOnlyDomVOS = new ArrayList<>();
        if (!userAuthGateway.isServiceValid(service)) {
            return ResultUtil.result(HttpStatus.OK, "success", permissionRoleOnlyDomVOS);
        }
        permissionRoleOnlyDomVOS = userAuthGateway.getRoleOnlyDomDetail(service, sub);
        return ResultUtil.result(HttpStatus.OK, "success", permissionRoleOnlyDomVOS);
    }

    /**
     * 获取社区服务角色.
     * @param community 社区
     * @param sub 用户
     * @return 返回
     */
    public ResponseEntity getRolesByCommunity(String community, String sub) {
        List<ServiceRoleVO> serviceRoleVOS = new ArrayList<>();
        CommunityServiceProperties serviceProperties = communityServiceConfig.getService(community);
        if (serviceProperties == null || CollectionUtils.isEmpty(serviceProperties.getServices())) {
            return ResultUtil.result(HttpStatus.OK, "success", serviceRoleVOS);
        }
        serviceRoleVOS = userAuthGateway.getRolesByCommunity(serviceProperties, sub);
        return ResultUtil.result(HttpStatus.OK, "success", serviceRoleVOS);
    }
}
