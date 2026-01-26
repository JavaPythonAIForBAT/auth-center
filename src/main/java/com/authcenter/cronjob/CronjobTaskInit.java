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

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Component
public class CronjobTaskInit {
    /**
     * LOGGER.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(CronjobTaskInit.class);

    /**
     * cronjob services.
     */
    @Value("${cronjob.services:}")
    private String cronjobServices;

    /**
     * cronjob service context.
     */
    @Autowired
    private CronjobServiceContext cronjobServiceContext;

    /**
     * exec args.
     */
    public void execArgs() {
        List<String> services = getService();
        if (services == null || services.isEmpty()) {
            return;
        }

        for (String service : services) {
            execService(service);
        }
        System.exit(0);
    }

    /**
     * get service.
     *
     * @return list of services.
     */
    public List<String> getService() {
        if (StringUtils.isBlank(cronjobServices)) {
            return new ArrayList<>();
        }
        Set<String> allServices = cronjobServiceContext.getAllServices();

        List<String> splits = Arrays.stream(cronjobServices.split(",")).toList();
        List<String> serviceList = new ArrayList<>();
        for (String split : splits) {
            for (String service : allServices) {
                if (service.contains(split)) {
                    serviceList.add(service);
                }
            }
        }
        return serviceList;
    }

    /**
     * exec service.
     *
     * @param service service.
     */
    public void execService(String service) {
        CronjobServiceInter userCenterService = cronjobServiceContext.getUserCenterService(service);
        if (userCenterService == null) {
            LOGGER.warn("task-{} is not exist", service);
            return;
        }
        userCenterService.start();
    }
}
