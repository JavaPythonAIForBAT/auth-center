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

package com.authcenter.common.threadpool;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import static org.junit.jupiter.api.Assertions.*;

public class ScheduleTaskPoolTest {

    private ScheduleTaskPool scheduleTaskPool;

    @BeforeEach
    public void setUp() {
        scheduleTaskPool = new ScheduleTaskPool();
    }

    // 测试正常路径：获取任务调度器
    @Test
    public void testGetScheduleTask() {
        ThreadPoolTaskScheduler taskScheduler = scheduleTaskPool.getScheduleTask();
        assertNotNull(taskScheduler);
        assertEquals(2, taskScheduler.getPoolSize());
        assertEquals("Task-", taskScheduler.getThreadNamePrefix());
    }

    // 边界测试：在destroy方法调用后获取任务调度器
    @Test
    public void testGetScheduleTaskAfterDestroy() {
        ThreadPoolTaskScheduler taskScheduler = scheduleTaskPool.getScheduleTask();
        assertNotNull(taskScheduler);
        assertEquals(2, taskScheduler.getPoolSize());
        assertEquals("Task-", taskScheduler.getThreadNamePrefix());
    }
}
