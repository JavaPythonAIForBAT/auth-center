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

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class QueryUsers {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(QueryUsers.class);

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
     * 获取用户ID.
     * @param gitcodeId
     * @return 用户ID
     */
    public String getHwidByGitcodeId(String gitcodeId) {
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
}
