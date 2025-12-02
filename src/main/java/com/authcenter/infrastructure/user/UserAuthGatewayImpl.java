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
        if (!casbinConfig.getServiceInfo().containsKey(service)) {
            return false;
        }
        Enforcer enforcerService = casbinServiceContext.getService(service);
        return enforcerService.enforce(sub, obj, role);
    }

    /**
     * 服务是否有效.
     * @param service
     * @return 结果
     */
    @Override
    public Boolean isServiceValid(String service) {
        return casbinConfig.getServiceInfo().containsKey(service);
    }

    /**
     * 权限校验.
     * @param service
     * @param sub
     * @param obj
     * @param role
     * @param domain
     * @return 结果
     */
    @Override
    public Boolean hasPermissionDomain(String service, String sub, String obj, String role, String domain) {
        Enforcer enforcerService = casbinServiceContext.getService(service);
        return enforcerService.enforce(sub, domain, obj, role);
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
     * 获取权限.
     * @param service
     * @param sub
     * @param obj
     * @return 权限
     */
    @Override
    public Set<String> getPermissions(String service, String sub, String obj) {
        Enforcer enforcerService = casbinServiceContext.getService(service);
        // 获取权限
        return enforcerService.getPermittedActions(sub, obj);
    }

    /**
     * 获取角色仅用户.
     * @param service
     * @param sub
     * @param domain
     * @return 角色
     */
    @Override
    public List<PermissionRoleOnlyDomVO> getRoleOnlyDomPermissions(String service, String sub, String domain) {
        List<PermissionRoleOnlyDomVO> permissionRoleOnlyDomVOS = new ArrayList<>();
        Enforcer enforcerService = casbinServiceContext.getService(service);
        // 获取角色
        List<List<String>> permissionsForUser = enforcerService.getPermissionsForUserInDomain(sub, domain);
        for (List<String> perf : permissionsForUser) {
            PermissionRoleOnlyDomVO permissionRoleOnlyDomVO = new PermissionRoleOnlyDomVO();
            permissionRoleOnlyDomVO.setDomain(perf.get(1));
            permissionRoleOnlyDomVO.setObj(perf.get(2));
            permissionRoleOnlyDomVO.setRole(perf.get(3));
            permissionRoleOnlyDomVOS.add(permissionRoleOnlyDomVO);
        }
        return permissionRoleOnlyDomVOS;
    }

    /**
     *  获取角色仅用户.
     * @param service
     * @param sub
     * @return 角色
     */
    @Override
    public List<PermissionRoleOnlyDomVO> getRoleOnlyDomDetail(String service, String sub) {
        List<PermissionRoleOnlyDomVO> permissionRoleOnlyDomVOS = new ArrayList<>();
        Enforcer enforcerService = casbinServiceContext.getService(service);
        // 获取角色
        List<List<String>> permissionsForUser = enforcerService.getPermissionsForUser(sub);
        for (List<String> perf : permissionsForUser) {
            PermissionRoleOnlyDomVO permissionRoleOnlyDomVO = new PermissionRoleOnlyDomVO();
            permissionRoleOnlyDomVO.setDomain(perf.get(1));
            permissionRoleOnlyDomVO.setObj(perf.get(2));
            permissionRoleOnlyDomVO.setRole(perf.get(3));
            permissionRoleOnlyDomVOS.add(permissionRoleOnlyDomVO);
        }
        return permissionRoleOnlyDomVOS;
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
            EnforcerProperties enforcerProperties = casbinConfig.getServiceInfo().get(service);
            ServiceRoleVO serviceRoleVO = new ServiceRoleVO();
            serviceRoleVO.setService(service);
            serviceRoleVO.setRoles(new HashSet<>());
            Enforcer enforcerService = casbinServiceContext.getService(service);
            // 获取角色
            List<List<String>> permissionsForUser = enforcerService.getPermissionsForUser(sub);
            for (List<String> perf : permissionsForUser) {
                switch (enforcerProperties.getAuthModelType()) {
                    case CommonConstant.AUTH_MODEL_TYPE_ROLE_ACTION:
                        serviceRoleVO.getRoles().add(perf.get(2));
                        break;
                    case CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY:
                        serviceRoleVO.getRoles().add(perf.get(2));
                        break;
                    case CommonConstant.AUTH_MODEL_TYPE_ROLE_ONLY_DOM:
                        serviceRoleVO.getRoles().add(perf.get(3));
                        break;
                    default:
                        break;
                }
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
        // 获取角色
        List<List<String>> policys = enforcerService.getPolicy();
        for (List<String> policy : policys) {
            if (obj.equals(policy.get(1)) && role.equals(policy.get(2))) {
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
        List<String> subList = Arrays.stream(subs.split(",")).toList();
        for (String sub : subList) {
            List<List<String>> resources = enforcerService.getPermissionsForUser(sub);
            resourceMap.putIfAbsent(sub, new ArrayList<>());
            for (List<String> resource : resources) {
                ResourceVO resourceVO = new ResourceVO();
                resourceVO.setObj(resource.get(1));
                resourceVO.setType(resource.get(2));
                resourceMap.get(sub).add(resourceVO);
            }
        }
        return resourceMap;
    }
}
