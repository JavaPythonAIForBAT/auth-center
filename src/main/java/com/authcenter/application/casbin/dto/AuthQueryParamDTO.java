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

import com.authcenter.common.constant.ParamValidConstant;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthQueryParamDTO {
    /**
     * 社区.
     */
    @Pattern(regexp = ParamValidConstant.COMMUNITY_REG, message = ParamValidConstant.VALID_MESSAGE)
    @NotNull
    private String community;

    /**
     * 排序.
     */
    @NotNull
    private Boolean usernameSortAsc;

    /**
     * sig.
     */
    private List<String> sigs;

    /**
     * 角色.
     */
    private List<String> roles;

    /**
     * 仓库.
     */
    private List<String> repos;

    /**
     * 子类型.
     */
    @NotNull
    @Pattern(regexp = ParamValidConstant.SUBTYPE_REG, message = ParamValidConstant.VALID_MESSAGE)
    private String subType;

    /**
     * ID.
     */
    @Pattern(regexp = ParamValidConstant.SUB_REG, message = ParamValidConstant.VALID_MESSAGE)
    private String sub;

    /**
     * 页码.
     */
    @NotNull
    @Range(min = ParamValidConstant.PAGE_NUM_MIN, max = ParamValidConstant.PAGE_NUM_MAX,
            message = ParamValidConstant.VALID_MESSAGE)
    private Integer pageNum;

    /**
     * 页大小.
     */
    @NotNull
    @Range(min = ParamValidConstant.PAGE_SIZE_MIN, max = ParamValidConstant.PAGE_SIZE_MAX,
            message = ParamValidConstant.VALID_MESSAGE)
    private Integer pageSize;
}
