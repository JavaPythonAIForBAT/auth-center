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

package com.authcenter.common.constant;

import org.junit.jupiter.api.Test;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import static org.junit.jupiter.api.Assertions.*;

public class CommonConstantTest {

    // 测试电话号码正则表达式
    @Test
    public void testPhoneRegex() {
        String regex = CommonConstant.PHONEREGEX;
        Pattern pattern = Pattern.compile(regex);

        // 测试正常电话号码
        Matcher matcher = pattern.matcher("+8613800138000");
        assertTrue(matcher.matches(), "以加号开头并带有中国区号的电话号码应匹配");

        matcher = pattern.matcher("13800138000");
        assertTrue(matcher.matches(), "不带区号的电话号码应匹配");

        matcher = pattern.matcher("19900000000");
        assertTrue(matcher.matches(), "以199开头的电话号码应匹配");

        // 测试以123开头的电话号码（不应匹配）
        matcher = pattern.matcher("+8612300000000");
        assertFalse(matcher.matches(), "以123开头的电话号码不应匹配");

        matcher = pattern.matcher("12300000000");
        assertFalse(matcher.matches(), "不带区号但以123开头的电话号码不应匹配");

        // 测试少于11位的电话号码（不应匹配）
        matcher = pattern.matcher("+861380013800");
        assertFalse(matcher.matches(), "少于11位的电话号码不应匹配");

        matcher = pattern.matcher("1380013800");
        assertFalse(matcher.matches(), "不带区号但少于11位的电话号码不应匹配");

        // 测试多于11位的电话号码（不应匹配）
        matcher = pattern.matcher("+86138001380000");
        assertFalse(matcher.matches(), "多于11位的电话号码不应匹配");

        matcher = pattern.matcher("138001380000");
        assertFalse(matcher.matches(), "多于11位但不带区号的电话号码不应匹配");
    }

    // 测试邮箱正则表达式
    @Test
    public void testEmailRegex() {
        String regex = CommonConstant.EMAILREGEX;
        Pattern pattern = Pattern.compile(regex);

        // 测试正常邮箱
        Matcher matcher = pattern.matcher("example@example.com");
        assertTrue(matcher.matches(), "普通邮箱格式应匹配");

        matcher = pattern.matcher("example@sub.example.com");
        assertTrue(matcher.matches(), "包含子域名的邮箱格式应匹配");

        matcher = pattern.matcher("example123@sub.example.com.cn");
        assertTrue(matcher.matches(), "包含数字和多级子域名的邮箱格式应匹配");

        matcher = pattern.matcher("example-._汉字@sub.example.com");
        assertTrue(matcher.matches(), "包含特殊字符和汉字的邮箱格式应匹配");

        // 测试邮箱格式错误情况
        matcher = pattern.matcher("example@com");
        assertFalse(matcher.matches(), "缺少域名部分的邮箱格式不应匹配");

        matcher = pattern.matcher("example@.com");
        assertFalse(matcher.matches(), "域名部分为空的邮箱格式不应匹配");

        matcher = pattern.matcher("example@com.");
        assertFalse(matcher.matches(), "顶级域名为空的邮箱格式不应匹配");

        matcher = pattern.matcher("@example.com");
        assertFalse(matcher.matches(), "缺少本地部分的邮箱格式不应匹配");
    }
}
