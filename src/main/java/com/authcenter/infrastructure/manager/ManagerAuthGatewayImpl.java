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
import com.authcenter.common.config.CasbinConfig;
import com.authcenter.common.config.EnforcerProperties;
import com.authcenter.common.constant.CommonConstant;
import com.authcenter.domain.manager.gateway.ManagerAuthGateway;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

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
     * @param sub
     * @param isLike
     * @return 角色
     */
    public List<ServiceRoleDO> queryRoles(Map<String, List<String>> roleMap, String sub, Boolean isLike) {
        List<ServiceRoleDO> serviceRoleVOList = new ArrayList<>();
        for (String service : roleMap.keySet()) {
            EnforcerProperties enforcerProperties = casbinConfig.getServiceInfo().get(service);
            ServiceRoleDO serviceRoleDO = new ServiceRoleDO();
            serviceRoleDO.setService(service);
            serviceRoleDO.setRoles(new HashSet<>());
            Enforcer enforcerService = casbinServiceContext.getService(service);
            // 获取角色
            List<List<String>> permissionsForUser = enforcerService.getPolicy();
            for (List<String> perf : permissionsForUser) {
                if (isLike && !perf.get(0).contains(sub)) {
                    continue;
                } else if (!isLike && !perf.get(0).equals(sub)) {
                    continue;
                }
                serviceRoleDO.setUsername(perf.get(0));
                String role = "";
                switch (enforcerProperties.getAuthModelType()) {
                    case CommonConstant.AUTH_MODEL_TYPE_ROLE_ACTION:
                        role = perf.get(2);
                        break;
                    case CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY:
                        role = perf.get(2);
                        break;
                    case CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY_DOM:
                        role = perf.get(3);
                        break;
                    default:
                        break;
                }
                if (CollectionUtils.isEmpty(roleMap.get(service)) || roleMap.get(service).contains(role)) {
                    serviceRoleDO.getRoles().add(role);
                }
            }
            if (serviceRoleDO.getRoles().size() > 0) {
                serviceRoleVOList.add(serviceRoleDO);
            }
        }
        return serviceRoleVOList;
    }
}
