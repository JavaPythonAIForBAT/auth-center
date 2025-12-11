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

package com.authcenter.cronjob.mindspore;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.common.utils.LogUtil;
import com.authcenter.cronjob.CronjobServiceInter;
import org.apache.commons.lang3.StringUtils;
import org.casbin.jcasbin.main.Enforcer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Service("mindspore_authing_meeting")
public class AuthingMeetingServiceImpl implements CronjobServiceInter {
    /**
     * 日志对象.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthingMeetingServiceImpl.class);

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
     * mindspore_authing_sig casbin 服务名称.
     */
    private static final String CASBIN_HWID_SIG_SERVICE_NAME = "mindspore_authing_sig";

    /**
     * mindspore_authing_meeting casbin 服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "mindspore_authing_meeting";

    /**
     * 启动 mindspore huaweiID meeting 权限同步.
     */
    @Override
    public void start() {
        syncMeetingAuth();
    }

    private void syncMeetingAuth() {
        LOGGER.info("sync mindspore huaweiID meeting start");
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_HWID_SIG_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain("", CASBIN_HWID_SIG_SERVICE_NAME);
            if (CollectionUtils.isEmpty(policy)) {
                return;
            }
            for (List<String> perf : policy) {
                addUserAuth(perf.get(2), perf.get(0));
            }
        } catch (Exception e) {
            LOGGER.error("parse mindspore huaweiID meeting failed: " + e.getMessage());
        }
        LOGGER.info("sync mindspore huaweiID meeting end");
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
            LOGGER.error("add mindspore meeting auth failed {}", e.getMessage());
        }
    }
}
