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

package com.authcenter.application.casbin;

import com.authcenter.application.casbin.dto.AuthQueryParamDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

public interface ManagerAuthService {
    /**
     * query auth.
     * @param servletRequest servletRequest
     * @param authQueryParamDTO authQueryParamDTO
     * @return ResponseEntity
     */
    ResponseEntity queryAuth(HttpServletRequest servletRequest, AuthQueryParamDTO authQueryParamDTO);

    /**
     * get user auth.
     * @param servletRequest
     * @return ResponseEntity
     */
    ResponseEntity getUserPermissions(HttpServletRequest servletRequest);

    ResponseEntity getSigs(String community);

    ResponseEntity getRepos(String community);
}
