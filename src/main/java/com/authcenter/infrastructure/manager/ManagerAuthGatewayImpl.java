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

package com.authcenter.infrastructure.manager;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.application.casbin.dto.AuthQueryParamDTO;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyVO;
import com.authcenter.common.constant.CommonConstant;
import com.authcenter.domain.manager.gateway.ManagerAuthGateway;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import org.apache.commons.lang3.StringUtils;
import org.casbin.jcasbin.main.Enforcer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class ManagerAuthGatewayImpl implements ManagerAuthGateway {
    private static final Logger LOGGER = LoggerFactory.getLogger(ManagerAuthGatewayImpl.class);

    /**
     * casbin上下文.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * 获取服务列表.
     * @param community
     * @return 服务列表
     */
    public List<String> getService(String community) {
        return casbinServiceContext.getAllServices().keySet().stream()
                .filter(key -> key.startsWith(community + "_")).toList();
    }

    /**
     * 查询角色.
     * @param roleMap
     * @param authQueryParamDTO
     * @param isLike
     * @return 角色
     */
    public Map<String, List<ServiceRoleDO>> queryRoles(Map<String, List<String>> roleMap,
                                                       AuthQueryParamDTO authQueryParamDTO, Boolean isLike) {
        Map<String, List<ServiceRoleDO>> serviceRoleVOList = new HashMap<>();
        String sub = authQueryParamDTO.getSub();
        Set<String> users = new HashSet<>();
        if (!CollectionUtils.isEmpty(authQueryParamDTO.getSigs())
                || !CollectionUtils.isEmpty(authQueryParamDTO.getRepos())) {
            users = getFilterUsers(authQueryParamDTO);
            if (users.isEmpty()) {
                return serviceRoleVOList;
            }
        }
        Enforcer enforcerService = casbinServiceContext.getService(authQueryParamDTO.getCommunity());
        List<List<String>> permissionsForUser = enforcerService.getPolicy();
        if (!CollectionUtils.isEmpty(roleMap)) {
            Set<String> roleUsers = new HashSet<>();
            for (List<String> perf : permissionsForUser) {
                if (!roleMap.containsKey(perf.get(1))) {
                    continue;
                }
                if (roleMap.get(perf.get(1)).contains(perf.get(3))) {
                    roleUsers.add(perf.get(0));
                }
            }
            if (roleUsers.isEmpty()) {
                return serviceRoleVOList;
            }
            if (!users.isEmpty()) {
                users.retainAll(roleUsers);
            } else {
                users = roleUsers;
            }
            if (users.isEmpty()) {
                return serviceRoleVOList;
            }
        }
        StringBuilder sigService = new StringBuilder();
        sigService.append(authQueryParamDTO.getCommunity()).append("_").append(authQueryParamDTO.getSubType());
        for (List<String> perf : permissionsForUser) {
            if (!perf.get(1).startsWith(sigService.toString())) {
                continue;
            }
            if (StringUtils.isNotBlank(sub) && isLike && !perf.get(0).contains(sub)) {
                continue;
            } else if (StringUtils.isNotBlank(sub) && !isLike && !perf.get(0).equals(sub)) {
                continue;
            } else if (!users.isEmpty() && !users.contains(perf.get(0))) {
                continue;
            }
            ServiceRoleDO serviceRoleDO = perf2ServiceRoleDO(perf);
            serviceRoleVOList.putIfAbsent(perf.get(0), new ArrayList<>());
            serviceRoleVOList.get(perf.get(0)).add(serviceRoleDO);
        }
        return serviceRoleVOList;
    }

    private Set<String> getFilterUsers(AuthQueryParamDTO authQueryParamDTO) {
        List<String> sigs = new ArrayList<>();
        Set<String> users = new HashSet<>();
        String sigResourceService = authQueryParamDTO.getCommunity() + CommonConstant.AUTH_TABLE_SIG_RESOURCE;
        Enforcer enforcerService = casbinServiceContext.getService(authQueryParamDTO.getCommunity());
        if (!CollectionUtils.isEmpty(authQueryParamDTO.getRepos())) {
            // 获取角色
            List<List<String>> permissionsForUser = enforcerService.getFilteredPolicy(0, "",
                    sigResourceService, "", CommonConstant.SIG_RESOURCE_REPO);
            for (List<String> perf : permissionsForUser) {
                if (!authQueryParamDTO.getRepos().contains(perf.get(2))) {
                    continue;
                }
                sigs.add(perf.get(0));
            }
            if (sigs.isEmpty()) {
                return users;
            }
        }
        if (!CollectionUtils.isEmpty(authQueryParamDTO.getSigs())) {
            if (sigs.isEmpty()) {
                sigs = authQueryParamDTO.getSigs();
            } else {
                sigs = sigs.stream().filter(sig -> authQueryParamDTO.getSigs().contains(sig)).toList();
            }
        }
        // sig或者repo不存在
        if (sigs.isEmpty()) {
            return users;
        }
        StringBuilder sigService = new StringBuilder();
        sigService.append(authQueryParamDTO.getCommunity()).append("_").append(authQueryParamDTO.getSubType())
                .append(CommonConstant.AUTH_TABLE_SIG);
        List<List<String>> permissionsForUser = enforcerService.getFilteredPolicy(0, "",
                sigService.toString(), "", "");
        for (List<String> perf : permissionsForUser) {
            if (!sigs.contains(perf.get(2))) {
                continue;
            }
            users.add(perf.get(0));
        }
        return users;
    }

    /**
     * 查询repos.
     * @param community
     * @param sigs
     * @return 返回角色
     */
    @Override
    public Map<String, Set<String>> getRepos(String community, Set<String> sigs) {
        Map<String, Set<String>> sigRepoMap = new HashMap<>();
        if (CollectionUtils.isEmpty(sigs)) {
            return sigRepoMap;
        }
        Enforcer enforcerService = casbinServiceContext.getService(community);
        // 获取角色
        List<List<String>> permissionsForUser = enforcerService.getPermissionsForUserInDomain("", community
                + CommonConstant.AUTH_TABLE_SIG_RESOURCE);

        for (List<String> perf : permissionsForUser) {
            if (!sigs.contains(perf.get(0)) || !CommonConstant.SIG_RESOURCE_REPO.equals(perf.get(3))) {
                continue;
            }
            sigRepoMap.putIfAbsent(perf.get(0), new HashSet<>());
            sigRepoMap.get(perf.get(0)).add(perf.get(2));
        }
        return sigRepoMap;
    }

    @Override
    public Set<String> getAllSigs(String community) {
        Enforcer enforcerService = casbinServiceContext.getService(community);
        List<List<String>> sigList = enforcerService.getFilteredPolicy(0, "", community
                + CommonConstant.AUTH_TABLE_SIG_RESOURCE, "", "");
        return sigList.stream().map(s -> s.get(0)).collect(Collectors.toSet());
    }

    @Override
    public Set<String> getAllRepos(String community) {
        Enforcer enforcerService = casbinServiceContext.getService(community);
        List<List<String>> repoList = enforcerService.getFilteredPolicy(0, "", community
                + CommonConstant.AUTH_TABLE_SIG_RESOURCE, "", CommonConstant.SIG_RESOURCE_REPO);
        return repoList.stream().map(s -> s.get(2)).collect(Collectors.toSet());
    }

    public Boolean hasPermission(String table, String sub, String obj, String role) {
        Enforcer enforcerService = casbinServiceContext.getAllServices().get(table);
        if (enforcerService == null) {
            return false;
        }
        return enforcerService.enforce(sub, obj, role);
    }

    public List<PermissionRoleOnlyVO> getPermissionAction(String service, String sub) {
        List<PermissionRoleOnlyVO> permissionActionVOS = new ArrayList<>();
        Enforcer enforcerService = casbinServiceContext.getAllServices().get(service);
        if (enforcerService == null) {
            return permissionActionVOS;
        }
        // 获取角色
        List<List<String>> permissionsForUser = enforcerService.getPermissionsForUser(sub);
        for (List<String> perf : permissionsForUser) {
            PermissionRoleOnlyVO permissionRoleOnlyVO = new PermissionRoleOnlyVO();
            permissionRoleOnlyVO.setObj(perf.get(1));
            permissionRoleOnlyVO.setRole(perf.get(2));
            permissionActionVOS.add(permissionRoleOnlyVO);
        }
        return permissionActionVOS;
    }

    private ServiceRoleDO perf2ServiceRoleDO(List<String> perf) {
        ServiceRoleDO serviceRoleDO = new ServiceRoleDO();
        serviceRoleDO.setRole(perf.get(3));
        serviceRoleDO.setObj(perf.get(2));
        serviceRoleDO.setService(perf.get(1));
        return serviceRoleDO;
    }
}
