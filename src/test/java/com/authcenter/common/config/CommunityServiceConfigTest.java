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

package com.authcenter.common.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CommunityServiceConfigTest {

    private CommunityServiceConfig communityServiceConfig;

    @BeforeEach
    public void setUp() {
        communityServiceConfig = new CommunityServiceConfig();
        Map<String, CommunityServiceProperties> instances = new HashMap<>();
        CommunityServiceProperties properties1 = new CommunityServiceProperties();
        instances.put("community1", properties1);

        CommunityServiceProperties properties2 = new CommunityServiceProperties();
        instances.put("community2", properties2);

        communityServiceConfig.setInstances(instances);
    }

    // 测试正常获取实例
    @Test
    public void testGetService_HappyPath() {
        CommunityServiceProperties community1 = communityServiceConfig.getService("community1");
        assertNotNull(community1);

        CommunityServiceProperties community2 = communityServiceConfig.getService("community2");
        assertNotNull(community2);
    }

    // 测试获取不存在的实例
    @Test
    public void testGetService_NotExists() {
        CommunityServiceProperties community = communityServiceConfig.getService("community3");
        assertNull(community);
    }

    // 测试获取空实例
    @Test
    public void testGetService_EmptyInstances() {
        communityServiceConfig.setInstances(new HashMap<>());
        CommunityServiceProperties community = communityServiceConfig.getService("community1");
        assertNull(community);
    }

    // 测试获取null实例
    @Test
    public void testGetService_NullKey() {
        CommunityServiceProperties community = communityServiceConfig.getService(null);
        assertNull(community);
    }
}
