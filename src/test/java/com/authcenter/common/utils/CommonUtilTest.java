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

package com.authcenter.common.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class CommonUtilTest {

    private static HttpServletRequest mockRequest;

    @BeforeAll
    public static void setUp() {
        mockRequest = Mockito.mock(HttpServletRequest.class);
    }

    @Test
    public void testDeleteFile_FileExists_ReturnsTrue() throws IOException {
        // 创建一个临时文件
        File tempFile = File.createTempFile("test", ".tmp");
        assertTrue(CommonUtil.deleteFile(tempFile.getAbsolutePath()));
    }

    @Test
    public void testDeleteFile_FileDoesNotExist_ReturnsTrue() {
        // 删除一个不存在的文件
        assertTrue(CommonUtil.deleteFile("nonexistentfile.tmp"));
    }

    @Test
    public void testGetSafeRequestUri_NormalPath_ReturnsCorrectUri() {
        Mockito.when(mockRequest.getServletPath()).thenReturn("/servlet");
        Mockito.when(mockRequest.getPathInfo()).thenReturn("/path");
        assertEquals("/servlet/path", CommonUtil.getSafeRequestUri(mockRequest));
    }

    @Test
    public void testGetSafeRequestUri_NoPathInfo_ReturnsOnlyServletPath() {
        Mockito.when(mockRequest.getServletPath()).thenReturn("/servlet");
        Mockito.when(mockRequest.getPathInfo()).thenReturn(null);
        assertEquals("/servlet", CommonUtil.getSafeRequestUri(mockRequest));
    }

    @Test
    public void testRandomStrBuilder_ZeroLength_ThrowsIllegalArgumentException() {
        // 测试零长度
        assertThrows(IllegalArgumentException.class, () -> CommonUtil.randomStrBuilder(0));
    }

    @Test
    public void testRandomStrBuilder_NegativeLength_ThrowsIllegalArgumentException() {
        // 测试负长度
        assertThrows(IllegalArgumentException.class, () -> CommonUtil.randomStrBuilder(-5));
    }
}
