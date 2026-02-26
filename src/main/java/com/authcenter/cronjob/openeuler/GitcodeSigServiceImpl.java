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

@Service("openeuler_gitcode_sig")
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
    @Value("${datastat.sig.info.url:}")
    private String sigUrl;

    /**
     * CasbinServiceContext 对象.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * Casbin 服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "openeuler_gitcode_sig";

    /**
     * Casbin 服务名称.
     */
    private static final String CASBIN_GITEE_SERVICE_NAME = "openeuler_gitee_sig";

    /**
     * 启动 Cronjob 服务.
     */
    @Override
    public void start() {
        syncSig();
    }

    private void syncSig() {
        LOGGER.info("sync openeuler gitcode sig start");
        try {
            HttpResponse<JsonNode> responseUser = Unirest.get(sigUrl + "openeuler")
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
            LOGGER.error("parse openeuler gitcode sig failed: " + e.getMessage());
        }
        LOGGER.info("sync openeuler gitcode sig end");
    }

    private void parseSigList(JSONArray sigList) {
        if (sigList == null) {
            return;
        }
        for (int i = 0; i < sigList.length(); i++) {
            String sigName = sigList.getJSONObject(i).getString("name");
            if (sigList.getJSONObject(i).has("committer_info") && !sigList.getJSONObject(i).isNull("committer_info")) {
                JSONArray committers = sigList.getJSONObject(i).getJSONArray("committer_info");
                parseCommitters(sigName, committers);
            }
            if (sigList.getJSONObject(i).has("maintainer_info") && !sigList.getJSONObject(i).isNull("maintainer_info")) {
                JSONArray maintainers = sigList.getJSONObject(i).getJSONArray("maintainer_info");
                parseMaintainers(sigName, maintainers);
            }
        }
    }

    private void parseCommitters(String sigName, JSONArray committers) {
        if (committers == null || committers.length() == 0) {
            return;
        }
        for (int j = 0; j < committers.length(); j++) {
            JSONObject jsonObject = committers.getJSONObject(j);
            String giteeId = "";
            if (jsonObject.has("gitee_id") && !jsonObject.isNull("gitee_id")) {
                giteeId = jsonObject.getString("gitee_id");
            }
            String gitcodeId = "";
            if (jsonObject.has("atomgit_id") && !jsonObject.isNull("atomgit_id")) {
                gitcodeId = jsonObject.getString("atomgit_id");
            }
            if (!StringUtils.isBlank(gitcodeId)) {
                saveCommitter(CASBIN_SERVICE_NAME, sigName, gitcodeId);
            }
            if (!StringUtils.isBlank(giteeId)) {
                saveCommitter(CASBIN_GITEE_SERVICE_NAME, sigName, giteeId);
            }
        }
    }

    private void saveCommitter(String service ,String sigName, String gitcodeId) {
        Enforcer enforcerService = casbinServiceContext.getService(service);
        if (!enforcerService.enforce(gitcodeId, service, sigName, SIG_COMMITTER)) {
            if (enforcerService.addPolicy(gitcodeId, service, sigName, SIG_COMMITTER)) {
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

    private void parseMaintainers(String sigName, JSONArray maintainers) {
        if (maintainers == null || maintainers.length() == 0) {
            return;
        }
        for (int j = 0; j < maintainers.length(); j++) {
            JSONObject jsonObject = maintainers.optJSONObject(j);
            if (jsonObject == null) {
                continue;
            }
            
            String giteeId = "";
            if (jsonObject.has("gitee_id") && !jsonObject.isNull("gitee_id")) {
                giteeId = jsonObject.getString("gitee_id");
            }
            String gitcodeId = "";
            if (jsonObject.has("atomgit_id") && !jsonObject.isNull("atomgit_id")) {
                gitcodeId = jsonObject.getString("atomgit_id");
            }
            if (StringUtils.isBlank(gitcodeId)) {
                continue;
            }
            if (!StringUtils.isBlank(gitcodeId)) {
                saveMaintainer(CASBIN_SERVICE_NAME, sigName, gitcodeId);
            }
            if (!StringUtils.isBlank(giteeId)) {
                saveMaintainer(CASBIN_GITEE_SERVICE_NAME, sigName, giteeId);
            }
        }
    }

    private void saveMaintainer(String service ,String sigName, String gitcodeId) {
        Enforcer enforcerService = casbinServiceContext.getService(service);
        if (!enforcerService.enforce(gitcodeId, service, sigName, SIG_MAINTAINER)) {
            if (enforcerService.addPolicy(gitcodeId, service, sigName, SIG_MAINTAINER)) {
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
