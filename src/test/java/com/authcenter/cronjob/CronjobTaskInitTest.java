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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class CronjobTaskInitTest {

    @Mock
    private CronjobServiceContext cronjobServiceContext;

    private String cronjobServices;

    @InjectMocks
    private CronjobTaskInit cronjobTaskInit;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // 边缘情况测试：cronjobServices为空字符串
    @Test
    public void testExecArgs_EmptyServices() {
        cronjobServices = "";

        cronjobTaskInit.execArgs();

        verify(cronjobServiceContext, never()).getUserCenterService(anyString());
    }

    // 边缘情况测试：cronjobServices只包含空白字符
    @Test
    public void testExecArgs_BlankServices() {
        cronjobServices = "   ";

        cronjobTaskInit.execArgs();

        verify(cronjobServiceContext, never()).getUserCenterService(anyString());
    }

    // getService方法的边缘情况测试：cronjobServices为空字符串
    @Test
    public void testGetService_EmptyString() {
        cronjobServices = "";

        List<String> services = cronjobTaskInit.getService();

        assertTrue(services.isEmpty());
    }

    // getService方法的边缘情况测试：cronjobServices只包含空白字符
    @Test
    public void testGetService_BlankString() {
        cronjobServices = "   ";

        List<String> services = cronjobTaskInit.getService();

        assertTrue(services.isEmpty());
    }

    // getService方法的边缘情况测试：cronjobServices为null
    @Test
    public void testGetService_Null() {
        cronjobServices = null;

        List<String> services = cronjobTaskInit.getService();

        assertTrue(services.isEmpty());
    }
}
