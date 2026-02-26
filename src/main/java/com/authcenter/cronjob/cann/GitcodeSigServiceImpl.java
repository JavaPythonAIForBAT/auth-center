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
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.casbin.jcasbin.main.Enforcer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.Yaml;

import java.util.List;
import java.util.Map;

@Service("cann_gitcode_sig")
public class GitcodeSigServiceImpl implements CronjobServiceInter {
    /**
     * 日志对象.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(GitcodeSigServiceImpl.class);

    /**
     * SIG_COMMITTER 权限.
     */
    private static final String SIG_MAINTAINER = "maintainer";

    /**
     * SIG_COMMITTER 权限.
     */
    private static final String SIG_COMMITTER = "committer";

    /**
     * tc_member 权限.
     */
    private static final String SIG_PMC_MEMBER = "pmc_member";

    /**
     * SIG 信息 URL.
     */
    @Value("${datastat.sig.url:}")
    private String sigUrl;

    /**
     * PMC地址.
     */
    @Value("${cann.gitcode.pmc.url:}")
    private String pmcUrl;

    /**
     * CasbinServiceContext 对象.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * Casbin 服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "cann_gitcode_sig";

    /**
     * 启动 Cronjob 服务.
     */
    @Override
    public void start() {
        syncSig();
        addPMCMembers();
    }

    private void syncSig() {
        LOGGER.info("sync cann gitcode sig start");
        try {
            HttpResponse<JsonNode> responseUser = Unirest.get(sigUrl + "cann")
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
            LOGGER.error("parse cann gitcode sig failed: " + e.getMessage());
        }
        LOGGER.info("sync cann gitcode sig end");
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
                addTcMember("PMC", gitcodeId);
            }
        } catch (Exception e) {
            LOGGER.error("parse pmc yaml failed {}", e.getMessage());
        }
    }

    private void addTcMember(String sigName, String gitcodeId) {
        Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
        if (!enforcerService.enforce(gitcodeId, CASBIN_SERVICE_NAME, sigName, SIG_PMC_MEMBER)) {
            if (enforcerService.addPolicy(gitcodeId, CASBIN_SERVICE_NAME, sigName, SIG_PMC_MEMBER)) {
                LogUtil.createLogs("system", "add pmc_member", "auth-center",
                        "add " + gitcodeId,
                        "localhost", "success");
            } else {
                LogUtil.createLogs("system", "add pmc_member", "auth-center",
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
