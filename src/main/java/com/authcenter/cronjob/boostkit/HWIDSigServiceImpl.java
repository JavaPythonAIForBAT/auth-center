/* This project is licensed under the Mulan PSL v2.
 You can use this software according to the terms and conditions of the Mulan PSL v2.
 You may obtain a copy of Mulan PSL v2 at:
     http://license.coscl.org.cn/MulanPSL2
 THIS SOFTWARE IS PROVIDED ON AN "AS IS" BASIS, WITHOUT WARRANTIES OF ANY KIND, EITHER EXPRESS OR
 IMPLIED, INCLUDING BUT NOT LIMITED TO NON-INFRINGEMENT, MERCHANTABILITY OR FIT FOR A PARTICULAR
 PURPOSE.
 See the Mulan PSL v2 for more details.
 Create: 2026
*/

package com.authcenter.cronjob.boostkit;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.common.utils.LogUtil;
import com.authcenter.cronjob.CronjobServiceInter;
import com.authcenter.cronjob.QueryUsers;
import com.authcenter.cronjob.SyncAuthMessage;
import org.apache.commons.lang3.StringUtils;
import org.casbin.jcasbin.main.Enforcer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service("boostkit_hwid_sig")
public class HWIDSigServiceImpl implements CronjobServiceInter {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(HWIDSigServiceImpl.class);

    /**
     * casbin服务上下文.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * 查询用户服务.
     */
    @Autowired
    private QueryUsers queryUsers;

    /**
     * 工作台地址.
     */
    @Value("${boostkit.workbench.url:}")
    private String workbenchUrl;

    /**
     * 工作台token.
     */
    @Value("${boostkit.workbench.token:}")
    private String workbenchToken;

    /**
     * casbin-sig服务名称.
     */
    private static final String CASBIN_GITCODE_SERVICE_NAME = "boostkit_gitcode_sig";

    /**
     * casbin-hwid服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "boostkit_hwid_sig";

    /**
     * 启动同步.
     */
    @Override
    public void start() {
        syncHwidSig();
    }

    @Override
    public void syncUserAuth(SyncAuthMessage message) {
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_GITCODE_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain(message.getGitcodeId(),
                    CASBIN_GITCODE_SERVICE_NAME);
            addData(policy);
        } catch (Exception e) {
            LOGGER.error("sync ascend huaweiID sig failed: " + e.getMessage());
        }
    }

    private void syncHwidSig() {
        LOGGER.info("sync boostkit huaweiID sig start");
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_GITCODE_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain("", CASBIN_GITCODE_SERVICE_NAME);
            addData(policy);
        } catch (Exception e) {
            LOGGER.error("parse boostkit huaweiID sig failed: " + e.getMessage());
        }
        LOGGER.info("sync boostkit huaweiID sig end");
    }

    private void addData(List<List<String>> policy) {
        if (CollectionUtils.isEmpty(policy)) {
            return;
        }
        Map<String, String> hwidMap = new HashMap<>();
        Set<String> gitcodeIds = new HashSet<>();
        for (List<String> perf : policy) {
            gitcodeIds.add(perf.get(0));
        }
        for (String gitcodeId : gitcodeIds) {
            String hwId = queryUsers.getHwidByGitcodeId(gitcodeId, workbenchUrl, workbenchToken);
            if (StringUtils.isBlank(hwId)) {
                continue;
            }
            hwidMap.put(gitcodeId, hwId);
        }
        for (List<String> perf : policy) {
            addUserAuth(hwidMap.get(perf.get(0)), perf.get(2), perf.get(3));
        }
    }

    private void addUserAuth(String userName, String sig, String role) {
        try {
            if (StringUtils.isAnyBlank(userName, sig, role)) {
                return;
            }
            Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
            if (!enforcerService.enforce(userName, CASBIN_SERVICE_NAME, sig, role)) {
                if (enforcerService.addPolicy(userName, CASBIN_SERVICE_NAME, sig, role)) {
                    LogUtil.createLogs("system", "add hwid sig", "auth-center",
                            "add " + userName,
                            "localhost", "success");
                } else {
                    LogUtil.createLogs("system", "add hwid sig", "auth-center",
                            "add " + userName,
                            "localhost", "false");
                }
            }
        } catch (Exception e) {
            LOGGER.error("add boostkit hwid sig-{} failed {}", userName, e.getMessage());
        }
    }
}
