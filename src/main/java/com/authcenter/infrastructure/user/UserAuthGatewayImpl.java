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

package com.authcenter.infrastructure.user;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyDomVO;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyVO;
import com.authcenter.application.casbin.vo.ResourceVO;
import com.authcenter.application.casbin.vo.ServiceRoleVO;
import com.authcenter.common.config.CasbinConfig;
import com.authcenter.common.config.CommunityServiceProperties;
import com.authcenter.common.config.EnforcerProperties;
import com.authcenter.common.constant.CommonConstant;
import com.authcenter.domain.user.gateway.UserAuthGateway;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Repository
public class UserAuthGatewayImpl implements UserAuthGateway {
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
     * 权限校验.
     * @param service
     * @param sub
     * @param obj
     * @param role
     * @return 结果
     */
    @Override
    public Boolean hasPermission(String service, String sub, String obj, String role) {
        Enforcer enforcerService = casbinServiceContext.getService(service);
        if (enforcerService == null) {
            return false;
        }
        return enforcerService.enforce(sub, service, obj, role);
    }

    /**
     * 获取角色.
     * @param service
     * @param sub
     * @return 角色
     */
    @Override
    public List<String> getRoles(String service, String sub) {
        Enforcer enforcerService = casbinServiceContext.getService(service);
        // 获取角色
        return enforcerService.getImplicitRolesForUser(sub);
    }

    /**
     * 获取角色仅用户.
     * @param serviceProperties
     * @param sub
     * @return 角色
     */
    @Override
    public List<ServiceRoleVO> getRolesByCommunity(CommunityServiceProperties serviceProperties, String sub) {
        List<ServiceRoleVO> serviceRoleVOS = new ArrayList<>();
        for (String service : serviceProperties.getServices()) {
            ServiceRoleVO serviceRoleVO = new ServiceRoleVO();
            serviceRoleVO.setService(service);;
            serviceRoleVO.setRoles(new HashSet<>());
            Enforcer enforcerService = casbinServiceContext.getService(service);
            if (enforcerService == null) {
                continue;
            }
            // 获取角色
            List<List<String>> permissionsForUser = enforcerService.getPermissionsForUserInDomain(sub, service);
            for (List<String> perf : permissionsForUser) {
                serviceRoleVO.getRoles().add(perf.get(3));
            }
            if (serviceRoleVO.getRoles().size() > 0) {
                serviceRoleVOS.add(serviceRoleVO);
            }
        }
        return serviceRoleVOS;
    }

    /**
     * 获取角色仅用户.
     * @param service
     * @param obj
     * @param role
     * @return 角色
     */
    @Override
    public Set<String> getRoleOnlyUsers(String service, String obj, String role) {
        Set<String> users = new HashSet<>();
        Enforcer enforcerService = casbinServiceContext.getService(service);
        if (enforcerService == null) {
            return users;
        }
        // 获取角色
        List<List<String>> policys = enforcerService.getPermissionsForUserInDomain("", service);
        for (List<String> policy : policys) {
            if (obj.equals(policy.get(2)) && role.equals(policy.get(3))) {
                users.add(policy.get(0));
            }
        }
        return users;
    }

    /**
     * 获取角色仅用户.
     * @param service
     * @param sub
     * @return 角色
     */
    @Override
    public List<PermissionRoleOnlyVO> getRoleOnlyDetails(String service, String sub) {
        List<PermissionRoleOnlyVO> permissionActionVOS = new ArrayList<>();
        Enforcer enforcerService = casbinServiceContext.getService(service);
        if (enforcerService == null) {
            return permissionActionVOS;
        }
        // 获取角色
        List<List<String>> permissionsForUser = enforcerService.getPermissionsForUserInDomain(sub, service);
        for (List<String> perf : permissionsForUser) {
            PermissionRoleOnlyVO permissionRoleOnlyVO = new PermissionRoleOnlyVO();
            permissionRoleOnlyVO.setObj(perf.get(2));
            permissionRoleOnlyVO.setRole(perf.get(3));
            permissionActionVOS.add(permissionRoleOnlyVO);
        }
        return permissionActionVOS;
    }

    /**
     * 获取角色仅用户.
     * @param service
     * @param subs
     * @return 角色
     */
    @Override
    public Map<String, List<ResourceVO>> getAllResources(String service, String subs) {
        Map<String, List<ResourceVO>> resourceMap = new HashMap<>();
        Enforcer enforcerService = casbinServiceContext.getService(service);
        if (enforcerService == null) {
            return resourceMap;
        }
        List<String> subList = Arrays.stream(subs.split(",")).toList();
        for (String sub : subList) {
            List<List<String>> resources = enforcerService.getPermissionsForUserInDomain(sub, service);
            resourceMap.putIfAbsent(sub, new ArrayList<>());
            for (List<String> resource : resources) {
                ResourceVO resourceVO = new ResourceVO();
                resourceVO.setObj(resource.get(2));
                // resourceVO.setType(resource.get(3));
                resourceVO.setType(getSafe(resource, 3, ""));
                resourceMap.get(sub).add(resourceVO);
            }
        }
        return resourceMap;
    }

    private String getSafe(List<String> list, int index, String defaultValue) {
        return list != null && index >= 0 && index < list.size() ? list.get(index) : defaultValue;
    }
}
