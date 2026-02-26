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

@Service("boostkit_gitcode_sig")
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
     * SIG 信息 URL.
     */
    @Value("${datastat.sig.url:}")
    private String sigUrl;

    /**
     * CasbinServiceContext 对象.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * Casbin 服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "boostkit_gitcode_sig";

    /**
     * 启动 Cronjob 服务.
     */
    @Override
    public void start() {
        syncSig();
    }

    private void syncSig() {
        LOGGER.info("sync boostkit gitcode sig start");
        try {
            HttpResponse<JsonNode> responseUser = Unirest.get(sigUrl + "boostkit")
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
            LOGGER.error("parse boostkit gitcode sig failed: " + e.getMessage());
        }
        LOGGER.info("sync boostkit gitcode sig end");
    }

    private void parseSigList(JSONArray sigList) {
        if (sigList == null) {
            return;
        }
        for (int i = 0; i < sigList.length(); i++) {
            String sigName = sigList.getJSONObject(i).getString("name");
            if (sigList.getJSONObject(i).has("committers")) {
                JSONArray committers = sigList.getJSONObject(i).getJSONArray("committers");
                parseCommitters(sigName, committers);
            }
            if (sigList.getJSONObject(i).has("maintainers")) {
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
