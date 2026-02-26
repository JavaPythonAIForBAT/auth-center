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
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.casbin.jcasbin.main.Enforcer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service("ascend_gitcode_sig")
public class GitcodeSigServiceImpl implements CronjobServiceInter {
    /**
     * 日志对象.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(GitcodeSigServiceImpl.class);

    /**
     * SIG_MAINTAINER 权限.
     */
    private static final String SIG_MAINTAINER = "maintainer";

    /**
     * SIG_COMMITTER 权限.
     */
    private static final String SIG_COMMITTER = "committer";

    /**
     * tc_member 权限.
     */
    private static final String SIG_TC_MEMBER = "tc_member";

    /**
     * SIG 信息 URL.
     */
    @Value("${datastat.sig.url:}")
    private String sigUrl;

    /**
     * tc成员信息获取.
     */
    @Value("${datastat.sig.tc.url:}")
    private String sigTcUrl;

    /**
     * CasbinServiceContext 对象.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * Casbin 服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "ascend_gitcode_sig";

    /**
     * 启动同步 SIG 信息.
     */
    @Override
    public void start() {
        syncSig();
        syncTc();
    }

    private void syncSig() {
        LOGGER.info("sync ascend gitcode sig start");
        try {
            HttpResponse<JsonNode> responseUser = Unirest.get(sigUrl + "ascend")
                    .header("Accept", "application/json")
                    .asJson();

            JSONObject sigDatas = null;
            if (responseUser.getStatus() == 200) {
                sigDatas = responseUser.getBody().getObject();
            } else {
                LOGGER.error("get sig info from datastat failed: " + responseUser.getBody().toString());
                return;
            }
            if (!sigDatas.has("data")) {
                LOGGER.error("sig info is null: " + responseUser.getBody().toString());
                return;
            }
            JSONArray sigList = sigDatas.getJSONArray("data");
            parseSigList(sigList);
        } catch (Exception e) {
            LOGGER.error("parse ascend gitcode sig failed: " + e.getMessage());
        }
        LOGGER.info("sync ascend gitcode sig end");
    }

    private void syncTc() {
        LOGGER.info("sync ascend gitcode sig-tc start");
        try {
            HttpResponse<JsonNode> responseUser = Unirest.get(sigTcUrl + "?community=ascend")
                    .header("Accept", "application/json")
                    .asJson();

            JSONObject sigDatas = null;
            if (responseUser.getStatus() == 200) {
                sigDatas = responseUser.getBody().getObject();
            } else {
                LOGGER.error("get sig-tc info from datastat failed: " + responseUser.getBody().toString());
                return;
            }
            if (!sigDatas.has("data")) {
                LOGGER.error("sig-tc info is null: " + responseUser.getBody().toString());
                return;
            }
            JSONArray sigList = sigDatas.getJSONArray("data");
            for (int i = 0; i < sigList.length(); i++) {
                String projectName = sigList.getJSONObject(i).getString("project_name");
                projectName = "TC-" + projectName;
                List<String> tcMemberList = new ArrayList<>();
                List<String> sigNameList = new ArrayList<>();
                sigNameList.add(projectName);
                if (sigList.getJSONObject(i).has("tc_members") && !sigList.getJSONObject(i).isNull("tc_members")) {
                    JSONArray tcMembers = sigList.getJSONObject(i).getJSONArray("tc_members");
                    for (int j = 0; j < tcMembers.length(); j++) {
                        tcMemberList.add(tcMembers.getJSONObject(j).getString("user_login"));
                    }
                }
                if (sigList.getJSONObject(i).has("sig_names") && !sigList.getJSONObject(i).isNull("sig_names")) {
                    JSONArray sigNames = sigList.getJSONObject(i).getJSONArray("sig_names");
                    for (int j = 0; j < sigNames.length(); j++) {
                        sigNameList.add("sig-" + sigNames.getString(j));
                    }
                }
                for (String sigName : sigNameList) {
                    for (String gitcodeId : tcMemberList) {
                        addTcMember(sigName, gitcodeId);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("parse ascend gitcode sig-tc failed: " + e.getMessage());
        }
        LOGGER.info("sync ascend gitcode sig-tc end");
    }

    private void addTcMember(String sigName, String gitcodeId) {
        Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
        if (!enforcerService.enforce(gitcodeId, CASBIN_SERVICE_NAME, sigName, SIG_TC_MEMBER)) {
            if (enforcerService.addPolicy(gitcodeId, CASBIN_SERVICE_NAME, sigName, SIG_TC_MEMBER)) {
                LogUtil.createLogs("system", "add committer", "auth-center",
                        "add " + gitcodeId,
                        "localhost", "success");
            } else {
                LogUtil.createLogs("system", "add committer", "auth-center",
                        "add " + gitcodeId,
                        "localhost", "false");
            }
        }
    }

    private void parseSigList(JSONArray sigList) {
        if (sigList == null) {
            return;
        }
        for (int i = 0; i < sigList.length(); i++) {
            String sigName = sigList.getJSONObject(i).getString("name");
            sigName = "sig-" + sigName;
            if (sigList.getJSONObject(i).has("committers") && !sigList.getJSONObject(i).isNull("committers")) {
                JSONArray committers = sigList.getJSONObject(i).getJSONArray("committers");
                parseCommitters(sigName, committers);
            }
            if (sigList.getJSONObject(i).has("maintainers") && !sigList.getJSONObject(i).isNull("maintainers")) {
                JSONArray maintainers = sigList.getJSONObject(i).getJSONArray("maintainers");
                parseMaintainers(sigName, maintainers);
            }
        }
    }

    private void parseCommitters(String sigName, JSONArray committers) {
        if (committers == null || committers.length() == 0) {
            return;
        }
        for (int j = 0; j < committers.length(); j++) {
            String gitcodeId = committers.getString(j);
            if (StringUtils.isBlank(gitcodeId)) {
                continue;
            }
            Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
            if (!enforcerService.enforce(gitcodeId, CASBIN_SERVICE_NAME, sigName, SIG_COMMITTER)) {
                if (enforcerService.addPolicy(gitcodeId, CASBIN_SERVICE_NAME, sigName, SIG_COMMITTER)) {
                    LogUtil.createLogs("system", "add committer", "auth-center",
                            "add " + gitcodeId,
                            "localhost", "success");
                } else {
                    LogUtil.createLogs("system", "add committer", "auth-center",
                            "add " + gitcodeId,
                            "localhost", "false");
                }
            }
        }
    }

    private void parseMaintainers(String sigName, JSONArray maintainers) {
        if (maintainers == null || maintainers.length() == 0) {
            return;
        }
        for (int j = 0; j < maintainers.length(); j++) {
            String gitcodeId = null;
            try {  
                gitcodeId = maintainers.getString(j);
            } catch (Exception e) {
                continue;
            }
            if (StringUtils.isBlank(gitcodeId)) {
                continue;
            }
            Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
            if (!enforcerService.enforce(gitcodeId, CASBIN_SERVICE_NAME, sigName, SIG_MAINTAINER)) {
                if (enforcerService.addPolicy(gitcodeId, CASBIN_SERVICE_NAME, sigName, SIG_MAINTAINER)) {
                    LogUtil.createLogs("system", "add maintainer", "auth-center",
                            "add " + gitcodeId,
                            "localhost", "success");
                } else {
                    LogUtil.createLogs("system", "add maintainer", "auth-center",
                            "add " + gitcodeId,
                            "localhost", "false");
                }
            }
        }
    }
}
