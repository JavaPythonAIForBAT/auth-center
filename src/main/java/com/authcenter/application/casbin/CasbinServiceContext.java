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

import org.casbin.jcasbin.main.Enforcer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CasbinServiceContext {
    private static final String ALL_DOMAIN = "_all_domain";

    /**
     * 自动注入用户中心服务映射.
     */
    @Autowired
    private Map<String, Enforcer> casbinServiceMap;

    /**
     * 获取特定类型的用户中心服务.
     *
     * @param type 服务类型
     * @return 对应的用户中心服务接口
     */
    public Enforcer getService(String type) {
        return casbinServiceMap.get(type.split("_")[0] + ALL_DOMAIN);
    }

    /**
     * 获取所有用户中心服务.
     *
     * @return 所有用户中心服务接口
     */
    public Map<String, Enforcer> getAllServices() {
        return casbinServiceMap;
    }
}
