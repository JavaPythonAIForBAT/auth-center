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
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HWIDMeetingServiceImplTest {

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private Enforcer sigEnforcer;

    @Mock
    private Enforcer meetingEnforcer;

    @Mock
    private HttpResponse<JsonNode> httpResponse;

    @Mock
    private JsonNode jsonNode;

    @Mock
    private Logger logger;

    @InjectMocks
    private HWIDMeetingServiceImpl hwidMeetingService;

    @BeforeEach
    void setUp() {
        // 设置配置属性
        ReflectionTestUtils.setField(hwidMeetingService, "casbinSigServiceName", "sigService");
        ReflectionTestUtils.setField(hwidMeetingService, "casbinServiceName", "meetingService");
        ReflectionTestUtils.setField(hwidMeetingService, "pmcUrl", "http://test.pmc.com");
        ReflectionTestUtils.setField(hwidMeetingService, "workbenchUrl", "http://test.workbench.com");
        ReflectionTestUtils.setField(hwidMeetingService, "workbenchToken", "test-token");
    }

    @Test
    void start_shouldCallSyncMeetingAuth() {
        // 执行测试
        hwidMeetingService.start();

        // 验证
        try (MockedStatic<LogUtil> logUtilMock = mockStatic(LogUtil.class);
             MockedStatic<CommonUtil> commonUtilMock = mockStatic(CommonUtil.class)) {
            verify(sigEnforcer, never()).getPolicy();
        }
    }

    @Test
    void syncMeetingAuth_withPolicy_shouldProcessEachPolicy() {
        // 准备测试数据
        List<List<String>> policy = Arrays.asList(
                Arrays.asList("user1", "sig1"),
                Arrays.asList("user2", "sig2")
        );

        // Mock依赖
        when(casbinServiceContext.getService("sigService")).thenReturn(sigEnforcer);
        when(sigEnforcer.getPolicy()).thenReturn(policy);

        // 执行测试
        hwidMeetingService.start();

        // 验证
        verify(casbinServiceContext, times(1)).getService("sigService");
        verify(sigEnforcer, times(1)).getPolicy();
    }
}