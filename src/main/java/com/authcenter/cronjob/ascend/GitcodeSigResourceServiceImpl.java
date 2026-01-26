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
import com.authcenter.common.constant.CommonConstant;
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

import java.util.List;

@Service("ascend_sig_resource")
public class GitcodeSigResourceServiceImpl implements CronjobServiceInter {
    /**
     * 日志对象.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(GitcodeSigResourceServiceImpl.class);

    /**
     * SIG 邮件列表属性名.
     */
    private static final String SIG_MAILING_LIST = "mailing_list";

    /**
     * SIG 会议链接属性名.
     */
    private static final String SIG_MEETING_URL = "meeting_url";

    /**
     * SIG 会议链接属性名.
     */
    private static final String SIG_MEETING_WHITEBOARD_URL = "meeting_whiteboard_url";

    /**
     * SIG 仓库列表属性名.
     */
    private static final String SIG_REPOS = "repos";

    /**
     * SIG 信息 URL 属性名.
     */
    @Value("${datastat.sig.url:}")
    private String sigUrl;

    /**
     * tc成员信息获取.
     */
    @Value("${datastat.sig.tc.url:}")
    private String sigTcUrl;

    /**
     * Etherpad URL 属性名.
     */
    @Value("${ascend.meeting.etherpad.url:}")
    private String etherpadUrl;

    /**
     * Casbin 服务上下文对象.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * Casbin 服务名称属性名.
     */
    private static final String CASBIN_SERVICE_NAME = "ascend_sig_resource";

    /**
     * 启动 SIG 同步任务.
     */
    @Override
    public void start() {
        syncSig();
        syncTc();
    }

    /**
     * 同步 SIG 信息.
     */
    private void syncSig() {
        LOGGER.info("sync ascend gitcode sig resource start");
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
            LOGGER.error("parse ascend gitcode sig resource failed: " + e.getMessage());
        }
        LOGGER.info("sync ascend gitcode sig resource end");
    }

    private void parseSigList(JSONArray sigList) {
        if (sigList == null) {
            return;
        }
        for (int i = 0; i < sigList.length(); i++) {
            String sigName = sigList.getJSONObject(i).getString("name");
            sigName = "sig-" + sigName;
            if (sigList.getJSONObject(i).has(SIG_MAILING_LIST) && !sigList.getJSONObject(i).isNull(SIG_MAILING_LIST)) {
                String mailList = sigList.getJSONObject(i).getString(SIG_MAILING_LIST);
                if (isDeleteOthers(sigName, mailList, SIG_MAILING_LIST)) {
                    Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
                    enforcerService.removeFilteredPolicy(0, sigName, CASBIN_SERVICE_NAME,
                            "", SIG_MAILING_LIST);
                }
                saveResource(sigName, mailList, SIG_MAILING_LIST);
            }
            boolean isWhiteBoard = false;
            if (sigList.getJSONObject(i).has(SIG_MEETING_WHITEBOARD_URL)) {
                String meetingUrl = sigList.getJSONObject(i).getString(SIG_MEETING_WHITEBOARD_URL);
                if (StringUtils.isBlank(meetingUrl) || "NA".equals(meetingUrl)) {
                    meetingUrl = etherpadUrl + sigName;
                }
                if (isDeleteOthers(sigName, meetingUrl, SIG_MEETING_URL)) {
                    Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
                    enforcerService.removeFilteredPolicy(0, sigName, CASBIN_SERVICE_NAME,
                            "", SIG_MEETING_URL);
                }
                saveResource(sigName, meetingUrl, SIG_MEETING_URL);
                isWhiteBoard = true;
            }
            if (!isWhiteBoard && sigList.getJSONObject(i).has(SIG_MEETING_URL)
                    && !sigList.getJSONObject(i).isNull(SIG_MEETING_URL)) {
                String meetingUrl = sigList.getJSONObject(i).getString(SIG_MEETING_URL);
                if (StringUtils.isBlank(meetingUrl) || "NA".equals(meetingUrl)) {
                    meetingUrl = etherpadUrl + sigName;
                }
                if (isDeleteOthers(sigName, meetingUrl, SIG_MEETING_URL)) {
                    Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
                    enforcerService.removeFilteredPolicy(0, sigName, CASBIN_SERVICE_NAME,
                            "", SIG_MEETING_URL);
                }
                saveResource(sigName, meetingUrl, SIG_MEETING_URL);
            }
            if (sigList.getJSONObject(i).has(SIG_REPOS) && !sigList.getJSONObject(i).isNull(SIG_REPOS)) {
                JSONArray repos = sigList.getJSONObject(i).getJSONArray(SIG_REPOS);
                for (int j = 0; j < repos.length(); j++) {
                    saveResource(sigName, repos.getString(j), CommonConstant.SIG_RESOURCE_REPO);
                }
            }
        }
    }

    private boolean isDeleteOthers(String sigName, String obj, String type) {
        if (StringUtils.isAnyBlank(sigName, obj, type) || "NA".equals(obj)) {
            return false;
        }
        Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
        List<List<String>> filteredPolicy = enforcerService.getFilteredPolicy(0, sigName,
                CASBIN_SERVICE_NAME, "", type);
        if (filteredPolicy.size() > 0 && !enforcerService.enforce(sigName, CASBIN_SERVICE_NAME, obj, type)) {
            return true;
        }
        return false;
    }

    private void saveResource(String sigName, String obj, String type) {
        if (StringUtils.isAnyBlank(sigName, obj, type) || "NA".equals(obj)) {
            return;
        }

        Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
        if (!enforcerService.enforce(sigName, CASBIN_SERVICE_NAME, obj, type)) {
            if (enforcerService.addPolicy(sigName, CASBIN_SERVICE_NAME, obj, type)) {
                LogUtil.createLogs("system", "add sig resource", "auth-center",
                        "add " + sigName,
                        "localhost", "success");
            } else {
                LogUtil.createLogs("system", "add sig resource", "auth-center",
                        "add " + sigName,
                        "localhost", "false");
            }
        }
    }

    private void syncTc() {
        LOGGER.info("sync ascend gitcode sig-tc resource start");
        try {
            HttpResponse<JsonNode> responseUser = Unirest.get(sigTcUrl + "?community=ascend")
                    .header("Accept", "application/json")
                    .asJson();

            JSONObject sigDatas = null;
            if (responseUser.getStatus() == 200) {
                sigDatas = responseUser.getBody().getObject();
            } else {
                LOGGER.error("get sig-tc resource info from datastat failed: " + responseUser.getBody().toString());
                return;
            }
            if (!sigDatas.has("data")) {
                LOGGER.error("sig-tc resource info is null: " + responseUser.getBody().toString());
                return;
            }
            JSONArray sigList = sigDatas.getJSONArray("data");
            for (int i = 0; i < sigList.length(); i++) {
                String projectName = sigList.getJSONObject(i).getString("project_name");
                projectName = "TC-" + projectName;
                String meetingUrl = etherpadUrl + projectName;
                saveResource(projectName, meetingUrl, SIG_MEETING_URL);
            }
        } catch (Exception e) {
            LOGGER.error("parse ascend gitcode sig-tc resource failed: " + e.getMessage());
        }
        LOGGER.info("sync ascend gitcode sig-tc resource end");
    }
}
