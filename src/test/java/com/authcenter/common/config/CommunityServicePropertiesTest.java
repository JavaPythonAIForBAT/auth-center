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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CommunityServicePropertiesTest {

    private CommunityServiceProperties properties;

    @BeforeEach
    public void setUp() {
        properties = new CommunityServiceProperties();
    }

    @Test
    @DisplayName("测试正常路径 - 设置和获取非空服务列表")
    public void testSetAndGetServicesHappyPath() {
        List<String> services = Arrays.asList("service1", "service2", "service3");
        properties.setServices(services);
        assertEquals(services, properties.getServices(), "服务列表设置和获取失败");
    }

    @Test
    @DisplayName("测试边缘情况 - 设置和获取空服务列表")
    public void testSetAndGetEmptyServices() {
        List<String> services = Collections.emptyList();
        properties.setServices(services);
        assertEquals(services, properties.getServices(), "空服务列表设置和获取失败");
    }

    @Test
    @DisplayName("测试边缘情况 - 设置null服务列表")
    public void testSetAndGetNullServices() {
        properties.setServices(null);
        assertNull(properties.getServices(), "null服务列表设置和获取失败");
    }

    @Test
    @DisplayName("测试边缘情况 - 设置包含单个元素的服务列表")
    public void testSetAndGetSingleService() {
        List<String> services = Collections.singletonList("service1");
        properties.setServices(services);
        assertEquals(services, properties.getServices(), "单个元素服务列表设置和获取失败");
    }

    @Test
    @DisplayName("测试边缘情况 - 设置包含重复元素的服务列表")
    public void testSetAndGetDuplicateServices() {
        List<String> services = Arrays.asList("service1", "service2", "service1");
        properties.setServices(services);
        assertEquals(services, properties.getServices(), "重复元素服务列表设置和获取失败");
    }

    @Test
    @DisplayName("测试边缘情况 - 设置包含不同字符类型的服务列表")
    public void testSetAndGetVariousCharacterServices() {
        List<String> services = Arrays.asList("123", "!", "中文服务");
        properties.setServices(services);
        assertEquals(services, properties.getServices(), "不同字符类型服务列表设置和获取失败");
    }
}
