/* Copyright (c) 2025 openEuler Community
 oneid-workbench is licensed under the Mulan PSL v2.
 You can use this software according to the terms and conditions of the Mulan PSL v2.
 You may obtain a copy of Mulan PSL v2 at:
     http://license.coscl.org.cn/MulanPSL2
 THIS SOFTWARE IS PROVIDED ON AN "AS IS" BASIS, WITHOUT WARRANTIES OF ANY KIND,
 EITHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO NON-INFRINGEMENT,
 MERCHANTABILITY OR FIT FOR A PARTICULAR PURPOSE.
 See the Mulan PSL v2 for more details.
*/

package com.authcenter.common.constant;

public final class ParamValidConstant {
    private ParamValidConstant() {
        throw new AssertionError("Utility class. Not intended for instantiation.");
    }
    /**
     * 参数错误.
     */
    public static final String VALID_MESSAGE = "param is invalid";

    /**
     * 社区名称正则.
     */
    public static final String COMMUNITY_REG = "^[0-9a-zA-Z]{1,32}$";

    /**
     * 用户类型正则.
     */
    public static final String SUBTYPE_REG = "^[0-9a-zA-Z]{1,32}$";

    /**
     * 用户名称正则.
     */
    public static final String SUB_REG = "^[0-9a-zA-Z_-]{1,100}$";

    /**
     * 分页最小值.
     */
    public static final Integer PAGE_NUM_MIN = 1;

    /**
     * 分页最大值.
     */
    public static final Integer PAGE_NUM_MAX = 10000;

    /**
     * 分页最小值.
     */
    public static final Integer PAGE_SIZE_MIN = 10;

    /**
     * 分页最大值.
     */
    public static final Integer PAGE_SIZE_MAX = 50;
}
