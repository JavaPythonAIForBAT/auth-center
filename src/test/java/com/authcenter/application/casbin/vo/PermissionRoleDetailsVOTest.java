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

package com.authcenter.application.casbin.vo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PermissionRoleDetailsVOTest {

    // 测试正常情况下的角色、服务和操作
    @Test
    public void testHappyPath() {
        PermissionRoleDetailsVO vo = new PermissionRoleDetailsVO();
        vo.setRole("admin");
        vo.setService("user-management");
        PermissionActionVO actions = new PermissionActionVO();
        vo.setActions(actions);

        assertEquals("admin", vo.getRole());
        assertEquals("user-management", vo.getService());
        assertNotNull(vo.getActions());
    }

    // 测试角色为空字符串的情况
    @Test
    public void testRoleEmptyString() {
        PermissionRoleDetailsVO vo = new PermissionRoleDetailsVO();
        vo.setRole("");

        assertEquals("", vo.getRole());
    }

    // 测试角色为null的情况
    @Test
    public void testRoleNull() {
        PermissionRoleDetailsVO vo = new PermissionRoleDetailsVO();
        vo.setRole(null);

        assertNull(vo.getRole());
    }

    // 测试服务为空字符串的情况
    @Test
    public void testServiceEmptyString() {
        PermissionRoleDetailsVO vo = new PermissionRoleDetailsVO();
        vo.setService("");

        assertEquals("", vo.getService());
    }

    // 测试服务为null的情况
    @Test
    public void testServiceNull() {
        PermissionRoleDetailsVO vo = new PermissionRoleDetailsVO();
        vo.setService(null);

        assertNull(vo.getService());
    }

    // 测试操作为null的情况
    @Test
    public void testActionsNull() {
        PermissionRoleDetailsVO vo = new PermissionRoleDetailsVO();
        vo.setActions(null);

        assertNull(vo.getActions());
    }
}
