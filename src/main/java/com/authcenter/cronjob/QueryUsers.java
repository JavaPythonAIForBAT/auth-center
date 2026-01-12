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

package com.authcenter.cronjob;

import com.authcenter.application.casbin.CasbinServiceContext;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import org.apache.commons.lang3.StringUtils;
import org.casbin.jcasbin.main.Enforcer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class QueryUsers {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(QueryUsers.class);

    /**
     * 地址.
     */
    @Value("${api.host.gitcode:}")
    private String gitcodeUrl;

    @Value("${api.token.gitcode:}")
    private String gitcodeToken;

    /**
     * 地址.
     */
    @Value("${api.host.gitee:}")
    private String giteeUrl;

    @Value("${api.token.gitee:}")
    private String giteeToken;

    /**
     * CasbinServiceContext 对象.
     */
    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * 获取用户ID.
     * @param gitcodeId
     * @param url
     * @param token
     * @return 用户ID
     */
    public String getHwidByGitcodeId(String gitcodeId, String url, String token) {
        try {
            HttpResponse<JsonNode> response = Unirest.get(url
                            + "/profile/getUserByThird?provider=gitcode&loginName=" + gitcodeId)
                    .header("token", token)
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

    /**
     * 获取用户ID.
     * @param gitcodeIds
     * @param url
     * @param ak
     * @param sk
     * @return 用户ID
     */
    public Map<String, String> getAuthingNameByGitcodeIds(List<String> gitcodeIds, String url, String ak, String sk) {
        try {
            Map<String, String> gitcodeUUIDMap = new HashMap<>();
            for (String gitcodeId : gitcodeIds) {
                String uuidByGitcodeId = getUUIDByGitcodeId(gitcodeId);
                if (StringUtils.isNotBlank(uuidByGitcodeId)) {
                    gitcodeUUIDMap.put(uuidByGitcodeId, gitcodeId);
                }
            }
            if (gitcodeUUIDMap.isEmpty()) {
                return new HashMap<>();
            }
            String token = getToken(ak, sk, url);
            Map<String, String> result = getAuthingNameByThirdId(gitcodeUUIDMap.keySet(), token, url, "gitcodeIds");
            Map<String, String> userIdMap = new HashMap<>();
            for (String uuid : result.keySet()) {
                userIdMap.put(gitcodeUUIDMap.get(uuid), result.get(uuid));
            }
            return userIdMap;
        } catch (Exception e) {
            LOGGER.error("get authing Id by gitcodeIds-{} failed {}", gitcodeIds.toString(), e.getMessage());
        }
        return new HashMap<>();
    }

    /**
     * 获取用户ID.
     * @param giteeIds
     * @param url
     * @param ak
     * @param sk
     * @return 用户ID
     */
    public Map<String, String> getAuthingNameByGiteeIds(List<String> giteeIds, String url, String ak, String sk) {
        try {
            Map<String, String> giteeUUIDMap = new HashMap<>();
            for (String giteeId : giteeIds) {
                String uuidByGiteeId = getUUIDByGiteeId(giteeId);
                if (StringUtils.isNotBlank(uuidByGiteeId)) {
                    giteeUUIDMap.put(uuidByGiteeId, giteeId);
                }
            }
            if (giteeUUIDMap.isEmpty()) {
                return new HashMap<>();
            }
            String token = getToken(ak, sk, url);
            Map<String, String> result = getAuthingNameByThirdId(giteeUUIDMap.keySet(), token, url, "giteeIds");
            Map<String, String> userIdMap = new HashMap<>();
            for (String uuid : result.keySet()) {
                userIdMap.put(giteeUUIDMap.get(uuid), result.get(uuid));
            }
            return userIdMap;
        } catch (Exception e) {
            LOGGER.error("get authing Id by gitcodeIds-{} failed {}", giteeIds.toString(), e.getMessage());
        }
        return new HashMap<>();
    }

    private String getUUIDByGiteeId(String giteeId) {
        try {
            Enforcer enforcerService = casbinServiceContext.getAllServices().get("all_third_userinfo");
            if (enforcerService == null) {
                return null;
            }
            List<List<String>> filteredPolicy = enforcerService.getFilteredPolicy(0, giteeId,
                    "", "gitee");
            if (!CollectionUtils.isEmpty(filteredPolicy)) {
                return filteredPolicy.get(0).get(1);
            }
            HttpResponse<JsonNode> response = Unirest.get(giteeUrl + "users/" + giteeId + "?access_token=" + giteeToken)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .asJson();
            // 防止高频调用，接口被屏蔽
            Thread.sleep(500);
            if (response.getStatus() != 200) {
                LOGGER.error("get GiteeId- {} failed {}", giteeId, response.getBody().toString());
                return null;
            }
            String id = response.getBody().getObject().getString("id");
            if (StringUtils.isNotBlank(id)) {
                enforcerService.addPolicy(giteeId, id, "gitee");
            }
            return id;
        } catch (Exception e) {
            LOGGER.error("get GiteeId failed {}", e.getMessage());
        }
        return null;
    }

    private String getUUIDByGitcodeId(String gitcodeId) {
        try {
            Enforcer enforcerService = casbinServiceContext.getAllServices().get("all_third_userinfo");
            if (enforcerService == null) {
                return null;
            }
            List<List<String>> filteredPolicy = enforcerService.getFilteredPolicy(0, gitcodeId,
                    "", "gitcode");
            if (!CollectionUtils.isEmpty(filteredPolicy)) {
                return filteredPolicy.get(0).get(1);
            }
            HttpResponse<JsonNode> response = Unirest.get(gitcodeUrl + "users/" + gitcodeId +
                            "?access_token=" + gitcodeToken)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .asJson();
            // 防止高频调用，接口被屏蔽
            Thread.sleep(500);
            if (response.getStatus() != 200) {
                LOGGER.error("get GitcodeId- {} failed {}", gitcodeId, response.getBody().toString());
                return null;
            }
            String id = response.getBody().getObject().getString("id");
            if (StringUtils.isNotBlank(id)) {
                enforcerService.addPolicy(gitcodeId, id, "gitcode");
            }
            return id;
        } catch (Exception e) {
            LOGGER.error("get GitcodeId failed {}", e.getMessage());
        }
        return null;
    }

    private String getToken(String appID, String secret, String authingUrl) {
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

    private Map<String, String> getAuthingNameByThirdId(Set<String> thirdIds, String token, String authingUrl,
                                                      String type) {
        Map<String, String> result = new HashMap<>();
        try {
            Map<String, Set<String>> body = new HashMap<>();
            body.put(type, thirdIds);
            HttpResponse<JsonNode> response = Unirest.post(authingUrl + "manager/query/users")
                    .header("token", token)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .body(body)
                    .asJson();
            if (response.getStatus() != 200) {
                LOGGER.error("get user failed {}", response.getBody().toString());
                return result;
            }
            JSONArray data = response.getBody().getObject().getJSONArray("data");
            for (int i = 0; i < data.length(); i++) {
                String userIdInIdp = data.getJSONObject(i).has("userIdInIdp") ?
                        data.getJSONObject(i).getString("userIdInIdp") : "";
                String username = data.getJSONObject(i).has("username") ?
                        data.getJSONObject(i).getString("username") : "";
                if (!StringUtils.isAnyBlank(userIdInIdp, username)) {
                    result.put(userIdInIdp, username);
                }
            }
        } catch (Exception e) {
            LOGGER.error("get authing Id by thirdIds-{} failed {}", thirdIds, e.getMessage());
        }
        return result;
    }
}
