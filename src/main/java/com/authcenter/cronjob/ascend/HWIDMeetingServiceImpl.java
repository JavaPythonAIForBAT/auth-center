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

package com.authcenter.cronjob.ascend;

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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service("ascend_hwid_meeting")
public class HWIDMeetingServiceImpl implements CronjobServiceInter {
    /**
     * 日志对象.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(HWIDMeetingServiceImpl.class);

    /**
     * meeting 权限.
     */
    private static final String MEETING_CREATOR = "creator";

    /**
     * casbin 服务上下文.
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
    @Value("${ascend.workbench.url:}")
    private String workbenchUrl;

    /**
     * 工作台token.
     */
    @Value("${ascend.workbench.token:}")
    private String workbenchToken;

    /**
     * ascend_hwid_sig casbin 服务名称.
     */
    private static final String CASBIN_HWID_SIG_SERVICE_NAME = "ascend_hwid_sig";

    /**
     * ascend_hwid_meeting casbin 服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "ascend_hwid_meeting";

    /**
     * ascend_gitcode_sig casbin服务名称.
     */
    private static final String CASBIN_SIG_SERVICE_NAME = "ascend_gitcode_sig";

    /**
     * 自动转化为 ascend_hwid_meeting 权限的角色列表.
     */
    private static final List<String> sigRoleList = Collections.unmodifiableList(new ArrayList<>() {
        {
            add("maintainer");
            add("committer");
            add("tc_member");
        }
    });

    /**
     * 启动 ascend huaweiID meeting 权限同步.
     */
    @Override
    public void start() {
        syncMeetingAuth();
    }

    @Override
    public void syncUserAuth(SyncAuthMessage message) {
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_SIG_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain(message.getGitcodeId(),
                    CASBIN_SIG_SERVICE_NAME);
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
                if (sigRoleList.contains(perf.get(3))) {
                    addUserAuth(perf.get(2), hwidMap.get(perf.get(0)));
                }
            }
        } catch (Exception e) {
            LOGGER.error("sync ascend huaweiID meeting failed: " + e.getMessage());
        }
    }

    private void syncMeetingAuth() {
        LOGGER.info("sync ascend huaweiID meeting start");
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_HWID_SIG_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain("", CASBIN_HWID_SIG_SERVICE_NAME);
            if (CollectionUtils.isEmpty(policy)) {
                return;
            }
            for (List<String> perf : policy) {
                if (sigRoleList.contains(perf.get(3))) {
                    addUserAuth(perf.get(2), perf.get(0));
                }
            }
        } catch (Exception e) {
            LOGGER.error("parse ascend huaweiID meeting failed: " + e.getMessage());
        }
        LOGGER.info("sync ascend huaweiID meeting end");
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
            LOGGER.error("add ascend meeting auth failed {}", e.getMessage());
        }
    }
}
