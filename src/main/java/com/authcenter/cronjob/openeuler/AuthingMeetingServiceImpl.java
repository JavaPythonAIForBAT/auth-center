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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service("openeuler_authing_meeting")
public class AuthingMeetingServiceImpl implements CronjobServiceInter {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthingMeetingServiceImpl.class);

    /**
     * meeting创建者.
     */
    private static final String MEETING_CREATOR = "creator";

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
     * casbin_sig服务名称.
     */
    private static final String CASBIN_SIG_SERVICE_NAME = "openeuler_authing_sig";

    /**
     * casbin服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "openeuler_authing_meeting";

    /**
     * 自动转化为 ascend_authing_meeting 权限的角色列表.
     */
    private static final List<String> sigRoleList = Collections.unmodifiableList(new ArrayList<>() {
        {
            add("maintainer");
            add("committer");
        }
    });

    /**
     * 启动任务.
     */
    @Override
    public void start() {
        syncMeetingAuth();
    }

    @Override
    public void syncUserAuth(SyncAuthMessage message) {
        try {
            LOGGER.error("-------sync-------");
            LOGGER.error("--------------" + message.toString());
            Map<String, String> authingMap = new HashMap<>();
            List<List<String>> policy = new ArrayList<>();
            if (StringUtils.isNotBlank(message.getGitcodeId())) {
                Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_GITCODE_SERVICE_NAME);
                List<List<String>> policyGitcode = sigEnforcer.getPermissionsForUserInDomain(message.getGitcodeId(),
                        CASBIN_GITCODE_SERVICE_NAME);
                if (CollectionUtils.isEmpty(policyGitcode)) {
                    return;
                }
                Set<String> gitcodeIds = new HashSet<>();
                for (List<String> perf : policyGitcode) {
                    gitcodeIds.add(perf.get(0));
                }
                List<List<String>> idSplit = CommonUtil.splitList(gitcodeIds.stream().toList(), 50);
                for (List<String> ids : idSplit) {
                    Map<String, String> authingId = queryUsers.getAuthingNameByGitcodeIds(ids, authingUrl, appID, secret);
                    authingMap.putAll(authingId);
                }
                policy.addAll(policyGitcode);
            }
            if (StringUtils.isNotBlank(message.getGiteeId())) {
                Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_GITEE_SERVICE_NAME);
                List<List<String>> policyGitee = sigEnforcer.getPermissionsForUserInDomain(message.getGiteeId(),
                        CASBIN_GITEE_SERVICE_NAME);
                if (CollectionUtils.isEmpty(policyGitee)) {
                    return;
                }
                Set<String> giteeIds = new HashSet<>();
                for (List<String> perf : policyGitee) {
                    giteeIds.add(perf.get(0));
                }
                List<List<String>> idSplit = CommonUtil.splitList(giteeIds.stream().toList(), 50);
                for (List<String> ids : idSplit) {
                    Map<String, String> authingId = queryUsers.getAuthingNameByGiteeIds(ids, authingUrl, appID, secret);
                    authingMap.putAll(authingId);
                }
                policy.addAll(policyGitee);
            }

            for (List<String> perf : policy) {
                if (sigRoleList.contains(perf.get(3))) {
                    addUserAuth(perf.get(2), authingMap.get(perf.get(0)));
                }
            }
        } catch (Exception e) {
            LOGGER.error("sync ascend authing meeting failed: " + e.getMessage());
        }
    }

    private void syncMeetingAuth() {
        LOGGER.info("sync openeuler authing meeting start");
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_SIG_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain("", CASBIN_SIG_SERVICE_NAME);
            if (CollectionUtils.isEmpty(policy)) {
                return;
            }
            for (List<String> perf : policy) {
                if (sigRoleList.contains(perf.get(3))) {
                    addUserAuth(perf.get(2), perf.get(0));
                }
            }
        } catch (Exception e) {
            LOGGER.error("parse openeuler authing meeting failed: " + e.getMessage());
        }
        LOGGER.info("sync openeuler authing meeting end");
    }

    private void addUserAuth(String sig, String userName) {
        try {
            if (StringUtils.isAnyBlank(sig, userName)) {
                return;
            }
            Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
            if (!enforcerService.enforce(userName, CASBIN_SERVICE_NAME, sig, MEETING_CREATOR)) {
                if (enforcerService.addPolicy(userName, CASBIN_SERVICE_NAME, sig, MEETING_CREATOR)) {
                    LogUtil.createLogs("system", "add auth", "auth-center",
                            "add " + userName,
                            "localhost", "success");
                } else {
                    LogUtil.createLogs("system", "add auth", "auth-center",
                            "add " + userName,
                            "localhost", "false");
                }
            }
        } catch (Exception e) {
            LOGGER.error("add openeuler meeting auth failed {}", e.getMessage());
        }
    }
}
