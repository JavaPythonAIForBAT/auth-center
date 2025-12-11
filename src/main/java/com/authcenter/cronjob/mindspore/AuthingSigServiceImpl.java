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

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service("mindspore_authing_sig")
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
     * mindspore_gitcode_sig casbin服务名称.
     */
    private static final String CASBIN_SIG_SERVICE_NAME = "mindspore_gitcode_sig";

    /**
     * mindspore_authing_sig casbin服务名称.
     */
    private static final String CASBIN_SERVICE_NAME = "mindspore_authing_sig";

    /**
     * 地址.
     */
    @Value("${mindspore.authing.url:}")
    private String authingUrl;

    /**
     * appID.
     */
    @Value("${mindspore.authing.app:}")
    private String appID;

    /**
     * appID.
     */
    @Value("${mindspore.authing.secret:}")
    private String secret;

    /**
     * 启动.
     */
    @Override
    public void start() {
        syncHwidSig();
    }

    private void syncHwidSig() {
        LOGGER.info("sync mindspore huaweiID sig start");
        try {
            Enforcer sigEnforcer = casbinServiceContext.getService(CASBIN_SIG_SERVICE_NAME);
            List<List<String>> policy = sigEnforcer.getPermissionsForUserInDomain("", CASBIN_SIG_SERVICE_NAME);
            if (CollectionUtils.isEmpty(policy)) {
                LOGGER.info("sync mindspore huaweiID sig end: no data");
                return;
            }
            Map<String, String> hwidMap = new HashMap<>();
            Set<String> gitcodeIds = new HashSet<>();
            for (List<String> perf : policy) {
                gitcodeIds.add(perf.get(0));
            }
            String token = getToken();
            if (StringUtils.isBlank(token)) {
                LOGGER.error("sync mindspore huaweiID sig failed: get token failed");
                return;
            }
            for (String gitcodeId : gitcodeIds) {
                String hwId = getAuthingIdByGitcodeId(gitcodeId, token);
                if (StringUtils.isBlank(hwId)) {
                    continue;
                }
                hwidMap.put(gitcodeId, hwId);
            }
            for (List<String> perf : policy) {
                addUserAuth(hwidMap.get(perf.get(0)), perf.get(2), perf.get(3));
            }
        } catch (Exception e) {
            LOGGER.error("parse mindspore huaweiID sig failed: " + e.getMessage());
        }
        LOGGER.info("sync mindspore huaweiID sig end");
    }

    private String getToken() {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("grant_type", "token");
            body.put("app_id", appID);
            body.put("app_secret", secret);
            HttpResponse<JsonNode> response = Unirest.post(authingUrl + "manager/token")
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .body(body)
                    .asJson();
            if (response.getStatus() != 200) {
                LOGGER.error("get token failed {}", response.getBody().toString());
                return null;
            }
            return response.getBody().getObject().getString("token");
        } catch (Exception e) {
            LOGGER.error("get token failed {}", e.getMessage());
        }
        return null;
    }

    private void addUserAuth(String userName, String sig, String role) {
        try {
            if (StringUtils.isAnyBlank(userName, sig, role)) {
                return;
            }
            Enforcer enforcerService = casbinServiceContext.getService(CASBIN_SERVICE_NAME);
            if (!enforcerService.enforce(userName, CASBIN_SERVICE_NAME, sig, role)) {
                if (enforcerService.addPolicy(userName, CASBIN_SERVICE_NAME, sig, role)) {
                    LogUtil.createLogs("system", "add hwid sig", "auth-center",
                            "add " + userName,
                            "localhost", "success");
                } else {
                    LogUtil.createLogs("system", "add hwid sig", "auth-center",
                            "add " + userName,
                            "localhost", "false");
                }
            }
        } catch (Exception e) {
            LOGGER.error("add mindspore hwid sig-{} failed {}", userName, e.getMessage());
        }
    }

    private String getAuthingIdByGitcodeId(String gitcodeId, String token) {
        try {
            HttpResponse<JsonNode> response = Unirest.get(authingUrl
                            + "manager/getuserinfo?giteeLogin=" + gitcodeId)
                    .header("token", token)
                    .asJson();
            if (response.getStatus() == 404) {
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
}
