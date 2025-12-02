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
import com.authcenter.application.casbin.vo.CommunityRoleVO;
import com.authcenter.application.casbin.vo.ManagerAuthDetailVO;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyVO;
import com.authcenter.common.constant.CommonConstant;
import com.authcenter.common.constant.MessageCodeConstant;
import com.authcenter.common.utils.ResultUtil;
import com.authcenter.domain.manager.gateway.ManagerAuthGateway;
import com.authcenter.domain.user.gateway.UserAuthGateway;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.util.stream.Collectors;

@Service
public class ManagerAuthServiceImpl implements ManagerAuthService {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(ManagerAuthServiceImpl.class);

    /**
     * 权限中心权限管控服务.
     */
    private static final String ALL_AUTHING_AUTHCENTER_SERVICE = "all_authing_authcenter";

    /**
     * 权限中心管理员角色.
     */
    private static final String ALL_AUTHING_AUTHCENTER_ADMIN = "admin";

    /**
     * 用户名.
     */
    private static final String SUB_TYPE_USERNAME = "username";

    /**
     * 权限管理网关.
     */
    @Autowired
    private ManagerAuthGateway managerAuthGateway;

    /**
     * 用户权限网关.
     */
    @Autowired
    private UserAuthGateway userAuthGateway;

    /**
     * 查询权限.
     * @param servletRequest 请求
     * @param authQueryParamDTO authQueryParamDTO
     * @return 返回值
     */
    @Override
    public ResponseEntity queryAuth(HttpServletRequest servletRequest, AuthQueryParamDTO authQueryParamDTO) {
        try {
            if (!hasPermission(servletRequest.getAttribute("username").toString(),
                    authQueryParamDTO.getCommunity())) {
                return ResultUtil.result(HttpStatus.FORBIDDEN, MessageCodeConstant.E0002, null, null);
            }
            Map<String, List<String>> roleMap = new HashMap<>();
            if (CollectionUtils.isEmpty(authQueryParamDTO.getRoles())) {
                managerAuthGateway.getService(authQueryParamDTO.getCommunity())
                        .forEach(service -> roleMap.putIfAbsent(service, new ArrayList<>()));
            } else {
                for (String roles : authQueryParamDTO.getRoles()) {
                    String[] serviceRoles = roles.split(":");
                    if (serviceRoles.length != 2) {
                        return ResultUtil.result(HttpStatus.BAD_REQUEST, MessageCodeConstant.E0004, null, null);
                    }
                    roleMap.putIfAbsent(serviceRoles[0], new ArrayList<>());
                    roleMap.get(serviceRoles[0]).add(serviceRoles[1]);
                }
            }
            Map<String, List<ServiceRoleDO>> serviceRoleDOS = new HashMap<>();
            switch (authQueryParamDTO.getSubType()) {
                case SUB_TYPE_USERNAME:
                    serviceRoleDOS = managerAuthGateway.queryRoles(roleMap, authQueryParamDTO, true);
                    break;
                default:
                    // 默认查全量
                    serviceRoleDOS = managerAuthGateway.queryRoles(roleMap, authQueryParamDTO, false);
                    break;
            }
            List<String> users = authQueryParamDTO.getUsernameSortAsc() ? serviceRoleDOS.keySet().stream().sorted()
                        .skip((authQueryParamDTO.getPageNum() - 1) * authQueryParamDTO.getPageSize())
                        .limit(authQueryParamDTO.getPageSize()).collect(Collectors.toList())
                    : serviceRoleDOS.keySet().stream().sorted(String::compareTo)
                            .skip((authQueryParamDTO.getPageNum() - 1) * authQueryParamDTO.getPageSize())
                            .limit(authQueryParamDTO.getPageSize()).collect(Collectors.toList());
            Set<String> sigs = new HashSet<>();
            for (String user : users) {
                serviceRoleDOS.get(user).forEach(s -> {
                    if (s.getService().endsWith(CommonConstant.AUTH_TABLE_SIG)) {
                        sigs.add(s.getObj());
                    }
                });
            }
            Map<String, List<ServiceRoleDO>> sigResources = managerAuthGateway.queryRolesByService(
                    authQueryParamDTO.getCommunity().split("_")[0] + CommonConstant.AUTH_TABLE_SIG_RESOURCE, sigs);
            List<ManagerAuthDetailVO> managerAuthDetailVOS = new ArrayList<>();
            for (String user : users) {
                ManagerAuthDetailVO managerAuthDetailVO = new ManagerAuthDetailVO();
                managerAuthDetailVO.setUsername(user);
                managerAuthDetailVO.setSigs(new HashSet<>());
                managerAuthDetailVO.setRoles(new HashSet<>());
                managerAuthDetailVO.setRepos(new HashSet<>());
                serviceRoleDOS.get(user).forEach(s -> {
                    if (s.getService().endsWith(CommonConstant.AUTH_TABLE_SIG)
                            && sigResources.containsKey(s.getObj())) {
                        managerAuthDetailVO.getSigs().add(s.getObj());
                        if (sigs.contains(s.getObj())) {
                            managerAuthDetailVO.getRepos().addAll(sigResources.get(s.getObj()).stream()
                                    .filter(r -> CommonConstant.SIG_RESOURCE_REPO.equals(r.getRole()))
                                    .map(r -> r.getObj()).collect(Collectors.toSet()));
                        }
                    }
                    managerAuthDetailVO.getRoles().add(s.getService() + ":" + s.getRole());
                });
                managerAuthDetailVOS.add(managerAuthDetailVO);
            }
            return ResultUtil.result(HttpStatus.OK, "success", managerAuthDetailVOS);
        } catch (Exception e) {
            LOGGER.error("query auth failed {}", e.getMessage());
            return ResultUtil.result(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", null);
        }
    }

    /**
     * 获取用户权限.
     * @param servletRequest
     * @return 权限列表
     */
    @Override
    public ResponseEntity getUserPermissions(HttpServletRequest servletRequest) {
        try {
            List<PermissionRoleOnlyVO> permissions = userAuthGateway.getRoleOnlyDetails(ALL_AUTHING_AUTHCENTER_SERVICE,
                    servletRequest.getAttribute("username").toString());
            List<CommunityRoleVO> communityRoles = new ArrayList<>();
            Map<String, CommunityRoleVO> communityRoleMap = new HashMap<>();
            for (PermissionRoleOnlyVO permission : permissions) {
                if (!communityRoleMap.containsKey(permission.getObj())) {
                    CommunityRoleVO communityRoleVO = new CommunityRoleVO();
                    communityRoleVO.setCommunity(permission.getObj());
                    communityRoleVO.setRoles(new ArrayList<>());
                    communityRoleVO.getRoles().add(permission.getRole());
                    communityRoles.add(communityRoleVO);
                    communityRoleMap.put(permission.getObj(), communityRoleVO);
                } else {
                    communityRoleMap.get(permission.getObj()).getRoles().add(permission.getRole());
                }
            }
            return ResultUtil.result(HttpStatus.OK, "success", communityRoles);
        } catch (Exception e) {
            LOGGER.error("get user auth failed {}", e.getMessage());
            return ResultUtil.result(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", null);
        }
    }

    private boolean hasPermission(String username, String community) {
        return userAuthGateway.hasPermission(ALL_AUTHING_AUTHCENTER_SERVICE,
                username, community, ALL_AUTHING_AUTHCENTER_ADMIN);
    }
}
