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
import com.authcenter.common.constant.MessageCodeConstant;
import com.authcenter.common.utils.ResultUtil;
import com.authcenter.domain.manager.gateway.ManagerAuthGateway;
import com.authcenter.infrastructure.manager.dataobject.ServiceRoleDO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ManagerAuthServiceImpl implements ManagerAuthService {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(ManagerAuthServiceImpl.class);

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
     * 查询权限.
     * @param authQueryParamDTO authQueryParamDTO
     * @return 返回值
     */
    public ResponseEntity queryAuth(AuthQueryParamDTO authQueryParamDTO) {
        try {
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
            List<ServiceRoleDO> serviceRoleDOS = new ArrayList<>();
            switch (authQueryParamDTO.getSubType()) {
                case SUB_TYPE_USERNAME:
                    serviceRoleDOS = managerAuthGateway.queryRoles(roleMap, authQueryParamDTO.getSub(), false);
                    break;
                default:
                    serviceRoleDOS = new ArrayList<>();
                    break;
            }

            return ResultUtil.result(HttpStatus.OK, "success", serviceRoleDOS);
        } catch (Exception e) {
            LOGGER.error("query auth failed {}", e.getMessage());
            return ResultUtil.result(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", null);
        }
    }
}
