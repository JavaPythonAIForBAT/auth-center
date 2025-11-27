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
    Boolean hasPermission(String service, String sub, String obj, String role);

    Boolean isServiceValid(String service);

    Boolean hasPermissionDomain(String service, String sub, String obj, String role, String domain);

    List<String> getRoles(String service, String sub);

    Set<String> getPermissions(String service, String sub, String obj);

    Set<String> getRoleOnlyUsers(String service, String obj, String role);

    List<PermissionRoleOnlyVO> getRoleOnlyDetails(String service, String sub);

    Map<String, List<ResourceVO>> getAllResources(String service, String subs);

    List<PermissionRoleOnlyDomVO> getRoleOnlyDomPermissions(String service, String sub, String domain);

    List<PermissionRoleOnlyDomVO> getRoleOnlyDomDetail(String service, String sub);

    List<ServiceRoleVO> getRolesByCommunity(CommunityServiceProperties serviceProperties, String sub);
}
