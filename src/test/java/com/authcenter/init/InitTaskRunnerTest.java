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

package com.authcenter.init;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.ApplicationArguments;
import org.springframework.mock.env.MockEnvironment;

import static org.mockito.Mockito.*;

public class InitTaskRunnerTest {

    @InjectMocks
    private InitTaskRunner initTaskRunner;

    @Mock
    private MockEnvironment mockEnvironment;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        System.clearProperty("APPLICATION_PATH");
    }

    // 测试删除应用程序配置成功的情况
    @Test
    public void testDeleteApplicationConfig_Success() throws Exception {
        String applicationPath = "/path/to/application.yaml";
        mockEnvironment.setProperty("APPLICATION_PATH", applicationPath);

        initTaskRunner.run(mock(ApplicationArguments.class));
    }
}
