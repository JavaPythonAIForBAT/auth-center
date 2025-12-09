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

package com.authcenter.cronjob.cann;

import com.authcenter.application.casbin.CasbinServiceContext;
import com.authcenter.common.utils.CommonUtil;
import com.authcenter.common.utils.LogUtil;
import com.authcenter.cronjob.CronjobServiceInter;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import org.apache.commons.lang3.StringUtils;
import org.casbin.jcasbin.main.Enforcer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.yaml.snakeyaml.Yaml;

import java.util.List;
import java.util.Map;

@Service("cann_hwid_meeting")
public class HWIDMeetingServiceImpl implements CronjobServiceInter {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(HWIDMeetingServiceImpl.class);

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
     * casbin_sig服务名称.
     */
    private static final String CASBIN_SIG_SERVICE_NAME = "cann_hwid_sig";

    /**
     * casbin服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "cann_hwid_meeting";

    /**
     * PMC地址.
     */
    @Value("${cann.gitcode.pmc.url:}")
    private String pmcUrl;

    /**
     * 工作台地址.
     */
    @Value("${workbench.url:}")
    private String workbenchUrl;

    /**
     * 工作台token.
     */
    @Value("${workbench.token:}")
    private String workbenchToken;

    /**
     * 启动任务.
     */
    @Override
    public void start() {
        syncMeetingAuth();
    }

    private void syncMeetingAuth() {
        LOGGER.info("sync cann huaweiID meeting start");
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_SIG_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain("", CASBIN_SIG_SERVICE_NAME);
            if (CollectionUtils.isEmpty(policy)) {
                return;
            }
            for (List<String> perf : policy) {
                addUserAuth(perf.get(2), perf.get(0));
            }
            addPMCMembers();
        } catch (Exception e) {
            LOGGER.error("parse cann huaweiID meeting failed: " + e.getMessage());
        }
        LOGGER.info("sync cann huaweiID meeting end");
    }

    private void addPMCMembers() {
        try {
            String pmcContent = CommonUtil.downloadFile(pmcUrl);
            if (StringUtils.isBlank(pmcContent)) {
                return;
            }
            Yaml yaml = new Yaml();
            Map<String, List<Map<String, String>>> data = yaml.load(pmcContent);
            if (!data.containsKey("pmc_members") || data.get("pmc_members") == null) {
                return;
            }
            for (Map<String, String> pmcMember : data.get("pmc_members")) {
                String gitcodeId = pmcMember.get("gitcode_id");
                String hwId = getHwidByGitcodeId(gitcodeId);
                addUserAuth("PMC", hwId);
            }
        } catch (Exception e) {
            LOGGER.error("parse pmc yaml failed {}", e.getMessage());
        }
    }

    private String getHwidByGitcodeId(String gitcodeId) {
        try {
            HttpResponse<JsonNode> response = Unirest.get(workbenchUrl
                            + "/profile/getUserByThird?provider=gitcode&loginName=" + gitcodeId)
                    .header("token", workbenchToken)
                    .asJson();
            if (response.getStatus() == 400) {
                // 用户没绑定gitcode
                return null;
            }
            if (response.getStatus() != 200) {
                LOGGER.error("get user failed {}", response.getBody().toString());
                return null;
            }
            return response.getBody().getObject().getJSONObject("data").getString("username");
        } catch (Exception e) {
            LOGGER.error("get huweiId by gitcodeId-{} failed {}", gitcodeId, e.getMessage());
        }
        return null;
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
            LOGGER.error("add cann meeting auth failed {}", e.getMessage());
        }
    }
}
