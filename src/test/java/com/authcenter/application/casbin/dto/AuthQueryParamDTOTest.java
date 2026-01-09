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

package com.authcenter.application.casbin.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;

public class AuthQueryParamDTOTest {

    @Test
    // 测试正常情况下的构建和获取
    public void testNormalCase() {
        AuthQueryParamDTO dto = new AuthQueryParamDTO(
                "testCommunity",
                true,
                Arrays.asList("sig1", "sig2"),
                Arrays.asList("role1", "role2"),
                Arrays.asList("repo1", "repo2"),
                "testSubType",
                "testSub",
                1,
                10
        );

        assertEquals("testCommunity", dto.getCommunity());
        assertEquals(Arrays.asList("sig1", "sig2"), dto.getSigs());
        assertEquals(Arrays.asList("role1", "role2"), dto.getRoles());
        assertEquals(Arrays.asList("repo1", "repo2"), dto.getRepos());
        assertEquals("testSubType", dto.getSubType());
        assertEquals("testSub", dto.getSub());

    }

    @Test
    // 测试空字符串的情况
    public void testEmptyStrings() {
        AuthQueryParamDTO dto = new AuthQueryParamDTO(
                "",
                true,
                Arrays.asList("sig1", "sig2"),
                Arrays.asList("role1", "role2"),
                Arrays.asList("repo1", "repo2"),
                "",
                "",
                1,
                10
        );

        assertEquals("", dto.getCommunity());
        assertEquals(Arrays.asList("sig1", "sig2"), dto.getSigs());
        assertEquals(Arrays.asList("role1", "role2"), dto.getRoles());
        assertEquals(Arrays.asList("repo1", "repo2"), dto.getRepos());
        assertEquals("", dto.getSubType());
        assertEquals("", dto.getSub());
    }

    @Test
    // 测试null值的情况
    public void testNullValues() {
        AuthQueryParamDTO dto = new AuthQueryParamDTO(
                null,
                true,
                Arrays.asList("sig1", "sig2"),
                Arrays.asList("role1", "role2"),
                Arrays.asList("repo1", "repo2"),
                null,
                null,
                1,
                10
        );

        assertNull(dto.getCommunity());
        assertEquals(Arrays.asList("sig1", "sig2"), dto.getSigs());
        assertEquals(Arrays.asList("role1", "role2"), dto.getRoles());
        assertEquals(Arrays.asList("repo1", "repo2"), dto.getRepos());
        assertNull(dto.getSubType());
        assertNull(dto.getSub());
    }

    @Test
    // 测试空列表的情况
    public void testEmptyLists() {
        AuthQueryParamDTO dto = new AuthQueryParamDTO(
                "testCommunity",
                true,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                "testSubType",
                "testSub",
                1,
                10
        );

        assertEquals("testCommunity", dto.getCommunity());
        assertTrue(dto.getSigs().isEmpty());
        assertTrue(dto.getRoles().isEmpty());
        assertTrue(dto.getRepos().isEmpty());
        assertEquals("testSubType", dto.getSubType());
        assertEquals("testSub", dto.getSub());
    }

    @Test
    // 测试单个元素的列表
    public void testSingleElementLists() {
        AuthQueryParamDTO dto = new AuthQueryParamDTO(
                "testCommunity",
                true,
                Collections.singletonList("sig1"),
                Collections.singletonList("role1"),
                Collections.singletonList("repo1"),
                "testSubType",
                "testSub",
                1,
                10
        );

        assertEquals("testCommunity", dto.getCommunity());
        assertEquals(Collections.singletonList("sig1"), dto.getSigs());
        assertEquals(Collections.singletonList("role1"), dto.getRoles());
        assertEquals(Collections.singletonList("repo1"), dto.getRepos());
        assertEquals("testSubType", dto.getSubType());
        assertEquals("testSub", dto.getSub());
    }

    @Test
    // 测试页码和页大小为null的情况
    public void testPageNumPageSizeNull() {
        AuthQueryParamDTO dto = new AuthQueryParamDTO(
                "testCommunity",
                true,
                Arrays.asList("sig1", "sig2"),
                Arrays.asList("role1", "role2"),
                Arrays.asList("repo1", "repo2"),
                "testSubType",
                "testSub",
                1,
                10
        );

        assertEquals("testCommunity", dto.getCommunity());
        assertEquals(Arrays.asList("sig1", "sig2"), dto.getSigs());
        assertEquals(Arrays.asList("role1", "role2"), dto.getRoles());
        assertEquals(Arrays.asList("repo1", "repo2"), dto.getRepos());
        assertEquals("testSubType", dto.getSubType());
        assertEquals("testSub", dto.getSub());
    }

    @Test
    // 测试页码和页大小为空字符串的情况
    public void testPageNumPageSizeEmpty() {
        AuthQueryParamDTO dto = new AuthQueryParamDTO(
                "testCommunity",
                true,
                Arrays.asList("sig1", "sig2"),
                Arrays.asList("role1", "role2"),
                Arrays.asList("repo1", "repo2"),
                "testSubType",
                "testSub",
                1,
                10
        );

        assertEquals("testCommunity", dto.getCommunity());
        assertEquals(Arrays.asList("sig1", "sig2"), dto.getSigs());
        assertEquals(Arrays.asList("role1", "role2"), dto.getRoles());
        assertEquals(Arrays.asList("repo1", "repo2"), dto.getRepos());
        assertEquals("testSubType", dto.getSubType());
        assertEquals("testSub", dto.getSub());
    }

    @Test
    // 测试所有值为null的情况
    public void testAllNull() {
        AuthQueryParamDTO dto = new AuthQueryParamDTO();

        assertNull(dto.getCommunity());
        assertNull(dto.getSigs());
        assertNull(dto.getRoles());
        assertNull(dto.getRepos());
        assertNull(dto.getSubType());
        assertNull(dto.getSub());
    }
}
