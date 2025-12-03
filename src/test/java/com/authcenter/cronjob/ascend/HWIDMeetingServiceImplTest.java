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
import org.casbin.jcasbin.main.Enforcer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class HWIDMeetingServiceImplTest {

    @InjectMocks
    private HWIDMeetingServiceImpl service;

    @Mock
    private CasbinServiceContext casbinServiceContext;

    @Mock
    private Enforcer sigEnforcer; // 用于读取 source policy (ascend_hwid_sig)

    @Mock
    private Enforcer meetingEnforcer; // 用于写入 target policy (ascend_hwid_meeting)

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // 设置 @Value 字段
        setPrivateField(service, "casbinSigServiceName", "ascend_hwid_sig");
        setPrivateField(service, "casbinServiceName", "ascend_hwid_meeting");
    }

    @Test
    void testSyncMeetingAuth_Success() {
        // 模拟 SIG 策略：[["user1", "sig-ai"], ["user2", "sig-compiler"]]
        List<List<String>> sigPolicy = Arrays.asList(
                Arrays.asList("user1", "sig-ai"),
                Arrays.asList("user2", "sig-compiler")
        );

        when(casbinServiceContext.getService("ascend_hwid_sig")).thenReturn(sigEnforcer);
        when(sigEnforcer.getPolicy()).thenReturn(sigPolicy);

        when(casbinServiceContext.getService("ascend_hwid_meeting")).thenReturn(meetingEnforcer);

        // 模拟两个用户都没有 creator 权限，允许添加
        when(meetingEnforcer.enforce("user1", "sig-ai", "creator")).thenReturn(false);
        when(meetingEnforcer.enforce("user2", "sig-compiler", "creator")).thenReturn(false);

        when(meetingEnforcer.addPolicy("user1", "sig-ai", "creator")).thenReturn(true);
        when(meetingEnforcer.addPolicy("user2", "sig-compiler", "creator")).thenReturn(true);

        // 执行
        service.start();

        // 验证
        verify(meetingEnforcer).addPolicy("user1", "sig-ai", "creator");
        verify(meetingEnforcer).addPolicy("user2", "sig-compiler", "creator");
    }

    @Test
    void testSyncMeetingAuth_EmptyPolicy_ReturnsEarly() {
        when(casbinServiceContext.getService("ascend_hwid_sig")).thenReturn(sigEnforcer);
        when(sigEnforcer.getPolicy()).thenReturn(Collections.emptyList());

        service.start();

        // 不应调用 meetingEnforcer
        verify(casbinServiceContext, never()).getService(eq("ascend_hwid_meeting"));
    }

    // 工具方法：反射设置私有字段
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}