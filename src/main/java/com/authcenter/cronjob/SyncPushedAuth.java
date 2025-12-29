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

package com.authcenter.cronjob;

import com.authcenter.application.casbin.CasbinServiceContext;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.casbin.jcasbin.main.Enforcer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class SyncPushedAuth {
    /**
     * 日志.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(SyncPushedAuth.class);

    /**
     * 队列.
     */
    private final BlockingQueue<SyncAuthMessage> queue = new ArrayBlockingQueue<>(500);

    /**
     * 消费者线程池.
     */
    private final ExecutorService consumerExecutor = Executors.newSingleThreadExecutor();

    /**
     * cronjob service context.
     */
    @Autowired
    private CronjobServiceContext cronjobServiceContext;

    @Autowired
    private CasbinServiceContext casbinServiceContext;

    /**
     * 启动消费者线程
     */
    @PostConstruct
    public void startConsumer() {
        consumerExecutor.submit(this::consumeMessages);
    }

    // 停止时优雅关闭
    @PreDestroy
    public void shutdown() {
        consumerExecutor.shutdown();
    }

    /**
     * 放入消息队列.
     * @param message
     * @return 放入结果.
     */
    public boolean offer(SyncAuthMessage message) {
        return queue.offer(message);
    }

    // 消费者逻辑
    private void consumeMessages() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                SyncAuthMessage message = queue.take(); // 阻塞直到有消息
                Enforcer service = casbinServiceContext.getService(message.getCommunity());
                if (service == null) {
                    continue;
                }
                service.loadPolicy();
                List<CronjobServiceInter> userCenterServices = cronjobServiceContext
                        .getServiceByCommunity(message.getCommunity());
                for (CronjobServiceInter userCenterService : userCenterServices) {
                    userCenterService.syncUserAuth(message);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                LOGGER.error("Error consuming message:{}", e.getMessage());
                return;
            } catch (Exception e) {
                LOGGER.error("Error consuming message:{}", e.getMessage());
            }
        }
    }
}
