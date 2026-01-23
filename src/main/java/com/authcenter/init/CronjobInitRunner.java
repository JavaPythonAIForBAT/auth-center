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

package com.authcenter.init;

import com.authcenter.cronjob.CronjobTaskInit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时初始化定时任务的 Runner
 */
@Component
public class CronjobInitRunner implements ApplicationRunner {

    @Autowired
    private CronjobTaskInit cronjobTaskInit;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 应用启动后，执行定时任务的初始化逻辑
        cronjobTaskInit.execArgs();
    }
}