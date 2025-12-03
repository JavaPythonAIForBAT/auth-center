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

package com.authcenter;

import com.authcenter.cronjob.CronjobTaskInit;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.mockito.Mockito.*;

class AuthCenterApplicationUnitTest {

    @Test
    void main_ShouldRunSpringAppAndCallExecArgs() {
        String[] args = {"--test"};

        // Mock SpringApplication.run 返回的上下文
        ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);
        CronjobTaskInit mockTask = mock(CronjobTaskInit.class);

        try (MockedStatic<SpringApplication> mockedSpringApp = mockStatic(SpringApplication.class)) {
            // 模拟 SpringApplication.run 返回 mockContext
            mockedSpringApp.when(() -> SpringApplication.run(AuthCenterApplication.class, args))
                    .thenReturn(mockContext);

            // 模拟 getBean 返回 mockTask
            when(mockContext.getBean(CronjobTaskInit.class)).thenReturn(mockTask);

            // 调用 main
            AuthCenterApplication.main(args);

            // 验证 execArgs 被调用
            verify(mockTask).execArgs();
        }
    }
}