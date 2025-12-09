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

package com.authcenter.domain.user.gateway;

import com.authcenter.application.casbin.vo.PermissionRoleOnlyDomVO;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyVO;
import com.authcenter.application.casbin.vo.ResourceVO;
import com.authcenter.application.casbin.vo.ServiceRoleVO;
import com.authcenter.common.config.CommunityServiceProperties;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface UserAuthGateway {
    /**
     * hasPermission.
     * @param service
     * @param sub
     * @param obj
     * @param role
     * @return 返回权限
     */
    Boolean hasPermission(String service, String sub, String obj, String role);

    /**
     * getRoles.
     * @param service
     * @param sub
     * @return 角色
     */
    List<String> getRoles(String service, String sub);

    /**
     * getRoleOnlyUsers.
     * @param service
     * @param obj
     * @param role
     * @return 用户
     */
    Set<String> getRoleOnlyUsers(String service, String obj, String role);

    /**
     * getRoleOnlyDetails.
     * @param service
     * @param sub
     * @return 权限
     */
    List<PermissionRoleOnlyVO> getRoleOnlyDetails(String service, String sub);

    /**
     * getRoleOnlyDetailsByDomain.
     * @param service
     * @param subs
     * @return 权限
     */
    Map<String, List<ResourceVO>> getAllResources(String service, String subs);

    /**
     *  getAllResourcesByCommunity.
     * @param serviceProperties
     * @param sub
     * @return 权限
     */
    List<ServiceRoleVO> getRolesByCommunity(CommunityServiceProperties serviceProperties, String sub);
}
