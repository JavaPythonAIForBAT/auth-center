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

package com.authcenter.cronjob.openeuler;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.common.utils.CommonUtil;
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

@Service("openeuler_authing_sig")
public class AuthingSigServiceImpl implements CronjobServiceInter {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthingSigServiceImpl.class);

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
     * 地址.
     */
    @Value("${openeuler.authing.url:}")
    private String authingUrl;

    /**
     * appID.
     */
    @Value("${openeuler.authing.app:}")
    private String appID;

    /**
     * appID.
     */
    @Value("${openeuler.authing.secret:}")
    private String secret;

    /**
     * casbin-sig服务名称.
     */
    private static final String CASBIN_GITCODE_SERVICE_NAME = "openeuler_gitcode_sig";

    /**
     * Casbin 服务名称.
     */
    private static final String CASBIN_GITEE_SERVICE_NAME = "openeuler_gitee_sig";

    /**
     * casbin-authing服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "openeuler_authing_sig";

    /**
     * 启动同步.
     */
    @Override
    public void start() {
        syncAuthingSig();
    }

    @Override
    public void syncUserAuth(SyncAuthMessage message) {
        try {
            LOGGER.error("-------sync-------");
            LOGGER.error("--------------" + message.toString());
            if (StringUtils.isNotBlank(message.getGitcodeId())) {
                Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_GITCODE_SERVICE_NAME);
                List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain(message.getGitcodeId(),
                        CASBIN_GITCODE_SERVICE_NAME);
                addData(policy, "gitcode");
            }
            if (StringUtils.isNotBlank(message.getGiteeId())) {
                Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_GITEE_SERVICE_NAME);
                List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain(message.getGiteeId(),
                        CASBIN_GITEE_SERVICE_NAME);
                addData(policy, "gitee");
            }
        } catch (Exception e) {
            LOGGER.error("sync ascend authing sig failed: " + e.getMessage());
        }
    }

    private void syncAuthingSig() {
        LOGGER.info("sync openeuler authing sig start");
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_GITCODE_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain("", CASBIN_GITCODE_SERVICE_NAME);
            Enforcer giteeEnforcer = casbinServiceContext.getService(CASBIN_GITEE_SERVICE_NAME);
            List<List<String>> policyGitee = giteeEnforcer.getPermissionsForUserInDomain("",
                    CASBIN_GITEE_SERVICE_NAME);
            addData(policy, "gitcode");
            addData(policyGitee, "gitee");
        } catch (Exception e) {
            LOGGER.error("parse openeuler authing sig failed: " + e.getMessage());
        }
        LOGGER.info("sync openeuler authing sig end");
    }

    private void addData(List<List<String>> policy, String type) {
        if (CollectionUtils.isEmpty(policy)) {
            return;
        }
        Map<String, String> authingMap = new HashMap<>();
        Set<String> gitcodeIds = new HashSet<>();
        for (List<String> perf : policy) {
            gitcodeIds.add(perf.get(0));
        }
        List<List<String>> idSplit = CommonUtil.splitList(gitcodeIds.stream().toList(), 50);
        for (List<String> ids : idSplit) {
            Map<String, String> authingId = "gitcode".equals(type) ?
                    queryUsers.getAuthingNameByGitcodeIds(ids, authingUrl, appID, secret) :
                    queryUsers.getAuthingNameByGiteeIds(ids, authingUrl, appID, secret);
            authingMap.putAll(authingId);
        }
        for (List<String> perf : policy) {
            addUserAuth(authingMap.get(perf.get(0)), perf.get(2), perf.get(3));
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
                    LogUtil.createLogs("system", "add authing sig", "auth-center",
                            "add " + userName,
                            "localhost", "success");
                } else {
                    LogUtil.createLogs("system", "add authing sig", "auth-center",
                            "add " + userName,
                            "localhost", "false");
                }
            }
        } catch (Exception e) {
            LOGGER.error("add openeuler authing sig-{} failed {}", userName, e.getMessage());
        }
    }
}
