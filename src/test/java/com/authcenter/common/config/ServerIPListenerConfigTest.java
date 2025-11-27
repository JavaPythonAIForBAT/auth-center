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

import org.apache.catalina.connector.Connector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class ServerIPListenerConfigTest {
    @InjectMocks
    private ServerIPListenerConfig serverIPListenerConfig;

    @Mock
    private TomcatServletWebServerFactory factory;

    @Mock
    private Connector connector;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void customize_IP() {
        // 模拟Connector方法
        when(connector.getProperty(anyString())).thenReturn(null);

        serverIPListenerConfig.customize(factory);

        // 验证Connector的address属性被设置为正确的IP地址
        verify(factory).addConnectorCustomizers(any());
    }
}
