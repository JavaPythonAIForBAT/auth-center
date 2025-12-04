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
import com.authcenter.common.config.CasbinConfig;
import com.authcenter.common.config.EnforcerProperties;
import com.authcenter.common.constant.CommonConstant;
import com.authcenter.domain.manager.gateway.ManagerAuthGateway;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import org.apache.commons.lang3.StringUtils;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Repository
public class ManagerAuthGatewayImpl implements ManagerAuthGateway {
    /**
     * casbin上下文.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * casbin配置.
     */
    @Autowired
    private CasbinConfig casbinConfig;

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
        List<String> users = new ArrayList<>();
        if (!CollectionUtils.isEmpty(authQueryParamDTO.getSigs())
                || !CollectionUtils.isEmpty(authQueryParamDTO.getRepos())) {
            users = getFilterUsers(authQueryParamDTO);
            if (users.isEmpty()) {
                return serviceRoleVOList;
            }
        }
        for (String service : roleMap.keySet()) {
            EnforcerProperties enforcerProperties = casbinConfig.getServiceInfo().get(service);
            Enforcer enforcerService = casbinServiceContext.getService(service);
            // 获取角色
            List<List<String>> permissionsForUser = enforcerService.getPolicy();

            for (List<String> perf : permissionsForUser) {
                if (StringUtils.isNotBlank(sub) && isLike && !perf.get(0).contains(sub)) {
                    continue;
                } else if (StringUtils.isNotBlank(sub) && !isLike && !perf.get(0).equals(sub)) {
                    continue;
                } else if (!users.isEmpty() && !users.contains(perf.get(0))) {
                    continue;
                }
                ServiceRoleDO serviceRoleDO = perf2ServiceRoleDO(perf, enforcerProperties.getAuthModelType());
                if (!CollectionUtils.isEmpty(roleMap.get(service))
                        && !roleMap.get(service).contains(serviceRoleDO.getRole())) {
                    continue;
                }
                serviceRoleVOList.putIfAbsent(perf.get(0), new ArrayList<>());
                serviceRoleDO.setService(service);
                serviceRoleVOList.get(perf.get(0)).add(serviceRoleDO);
            }
        }
        return serviceRoleVOList;
    }

    private List<String> getFilterUsers(AuthQueryParamDTO authQueryParamDTO) {
        List<String> sigs = new ArrayList<>();
        List<String> users = new ArrayList<>();
        if (!CollectionUtils.isEmpty(authQueryParamDTO.getRepos())) {
            Enforcer enforcerService = casbinServiceContext.getService(
                    authQueryParamDTO.getCommunity().split("_")[0] + CommonConstant.AUTH_TABLE_SIG_RESOURCE);
            // 获取角色
            List<List<String>> permissionsForUser = enforcerService.getPolicy();
            for (List<String> perf : permissionsForUser) {
                if (!CommonConstant.SIG_RESOURCE_REPO.equals(perf.get(2))
                        || !authQueryParamDTO.getRepos().contains(perf.get(1))) {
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
        if (sigs.isEmpty()) {
            return users;
        }
        Enforcer enforcerService = casbinServiceContext.getService(
                authQueryParamDTO.getCommunity() + CommonConstant.AUTH_TABLE_SIG);
        // 获取角色
        List<List<String>> permissionsForUser = enforcerService.getPolicy();
        for (List<String> perf : permissionsForUser) {
            if (!sigs.contains(perf.get(1))) {
                continue;
            }
            users.add(perf.get(0));
        }
        return users;
    }

    /**
     * 根据服务查询角色列表.
     * @param service
     * @param subs
     * @return 返回角色
     */
    @Override
    public Map<String, List<ServiceRoleDO>> queryRolesByService(String service, Set<String> subs) {
        Map<String, List<ServiceRoleDO>> serviceRoleVOMap = new HashMap<>();
        if (CollectionUtils.isEmpty(subs)) {
            return serviceRoleVOMap;
        }
        EnforcerProperties enforcerProperties = casbinConfig.getServiceInfo().get(service);
        Enforcer enforcerService = casbinServiceContext.getService(service);
        // 获取角色
        List<List<String>> permissionsForUser = enforcerService.getPolicy();

        for (List<String> perf : permissionsForUser) {
            if (!subs.contains(perf.get(0))) {
                continue;
            }
            serviceRoleVOMap.putIfAbsent(perf.get(0), new ArrayList<>());
            ServiceRoleDO serviceRoleDO = perf2ServiceRoleDO(perf, enforcerProperties.getAuthModelType());
            serviceRoleDO.setService(service);
            serviceRoleVOMap.get(perf.get(0)).add(serviceRoleDO);
        }
        return serviceRoleVOMap;
    }

    private ServiceRoleDO perf2ServiceRoleDO(List<String> perf, String modelType) {
        String role = "";
        String obj = "";
        if (CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY_DOM.equals(modelType)) {
            role = perf.get(3);
            obj = perf.get(2);
        } else {
            role = perf.get(2);
            obj = perf.get(1);
        }
        ServiceRoleDO serviceRoleDO = new ServiceRoleDO();
        serviceRoleDO.setRole(role);
        serviceRoleDO.setObj(obj);
        return serviceRoleDO;
    }
}
