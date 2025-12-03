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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
public class CronjobServiceContextTest {

    @Autowired
    private CronjobServiceContext cronjobServiceContext;

    @MockBean
    private Map<String, CronjobServiceInter> cronjobServiceInterMap;

    @BeforeEach
    public void setUp() {
        // 初始化一个模拟的Map
        Map<String, CronjobServiceInter> mockMap = new HashMap<>();

        // 设置cronjobServiceInterMap的内容
        when(cronjobServiceInterMap.get("type1")).thenReturn(mockMap.get("type1"));
        when(cronjobServiceInterMap.get("type2")).thenReturn(mockMap.get("type2"));
        when(cronjobServiceInterMap.get("type3")).thenReturn(null);
    }

    @Test
    public void testGetUserCenterService_emptytype() {
        // 测试传入空类型
        CronjobServiceInter service = cronjobServiceContext.getUserCenterService("");
        assertNull(service, "空类型应该返回null");
    }

    @Test
    public void testGetUserCenterService_nulltype() {
        // 测试传入null类型
        CronjobServiceInter service = cronjobServiceContext.getUserCenterService(null);
        assertNull(service, "null类型应该返回null");
    }

    @Test
    public void testGetUserCenterService_invalidtype() {
        // 测试传入不存在的类型
        CronjobServiceInter service = cronjobServiceContext.getUserCenterService("type3");
        assertNull(service, "不存在的类型type3应该返回null");
    }
}
