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

package com.authcenter.domain.manager.gateway;

import com.authcenter.application.casbin.dto.AuthQueryParamDTO;
import com.authcenter.application.casbin.vo.PermissionRoleOnlyVO;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ManagerAuthGateway {
    /**
     * 根据社区查询服务列表.
     * @param community
     * @return 返回服务
     */
    List<String> getService(String community);

    /**
     * 根据角色查询服务列表.
     * @param roleMap
     * @param authQueryParamDTO
     * @param isLike
     * @return 返回角色
     */
    Map<String, List<ServiceRoleDO>> queryRoles(Map<String, List<String>> roleMap,
                                                AuthQueryParamDTO authQueryParamDTO, Boolean isLike);

    /**
     * 根据服务查询repo.
     * @param community
     * @param sigs
     * @return 返回角色
     */
    Map<String, Set<String>> getRepos(String community, Set<String> sigs);

    Set<String> getAllSigs(String community);

    Set<String> getAllRepos(String community);

    List<PermissionRoleOnlyVO> getPermissionAction(String service, String sub);

    Boolean hasPermission(String table, String sub, String obj, String role);
}
