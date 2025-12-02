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

public final class CommonConstant {
    private CommonConstant() {
        throw new AssertionError("Utility class. Not intended for instantiation.");
    }
    /**
     * 电话号码正则表达式，匹配以加号开头的数字.
     */
    public static final String PHONEREGEX = "^(?:\\+?86)?1[3-9]\\d{9}$";
    /**
     * 邮箱正则表达式，匹配常见邮箱格式.
     */
    public static final String EMAILREGEX = "^[A-Za-z0-9-._\\u4e00-\\u9fa5]{1,40}"
            + "@[a-zA-Z0-9_-]{1,20}(\\.[a-zA-Z0-9_-]{1,20}){1,10}$";

    /**
     * 角色+action的权限模型类型.
     */
    public static final String AUTH_MODEL_TYPE_ROLE_ACTION = "role_action";

    /**
     * 仅角色的权限模型类型.
     */
    public static final String AUTH_MODEL_TYPE_ROLE_ONLY = "role_only";

    /**
     * 域角色的权限模型类型.
     */
    public static final String AUTH_MODEL_TYPE_ROLE_ONLY_DOM = "role_only_dom";

    /**
     * sig权限表名.
     */
    public static final String AUTH_TABLE_SIG = "_sig";

    /**
     * sig_resource权限表名.
     */
    public static final String AUTH_TABLE_SIG_RESOURCE = "_sig_resource";

    /**
     * sig_resource repo类型.
     */
    public static final String SIG_RESOURCE_REPO = "repo";
}
