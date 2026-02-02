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

package com.authcenter.cronjob;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CronjobServiceContext {
    /**
     * 自动注入用户中心服务映射.
     */
    @Autowired
    private Map<String, CronjobServiceInter> cronjobServiceInterMap;

    /**
     * 获取特定类型的用户中心服务.
     *
     * @param type 服务类型
     * @return 对应的用户中心服务接口
     */
    public CronjobServiceInter getUserCenterService(String type) {
        return cronjobServiceInterMap.get(type);
    }

    /**
     * 获取服务列表.
     * @return 服务列表
     */
    public Set<String> getAllServices() {
        return cronjobServiceInterMap.keySet();
    }

    /**
     * 获取同步服务列表.
     * @param community
     * @return 服务列表
     */
    public List<CronjobServiceInter> getServiceByCommunity(String community) {
        List<CronjobServiceInter> cronjobServiceInterList = new ArrayList<>();
        for (String service : cronjobServiceInterMap.keySet()) {
            if (service.contains(community)) {
                cronjobServiceInterList.add(cronjobServiceInterMap.get(service));
            }
        }
        return cronjobServiceInterList;
    }
}
