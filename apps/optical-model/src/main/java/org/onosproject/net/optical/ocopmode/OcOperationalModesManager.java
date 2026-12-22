/*
 * Copyright 2025-present Open Networking Foundation
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.onosproject.net.optical.ocopmode;

import org.onosproject.net.OcOperationalMode;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@Component(immediate = true, service = org.onosproject.net.optical.ocopmode.OcOperationalModesManager.class)
public class OcOperationalModesManager {
    private final Logger log = LoggerFactory.getLogger(getClass());

    private Map<Integer, OcOperationalMode> operationalModesDB = new HashMap<>();

    @Activate
    protected void activate() {
        log.info(" OperationalModesManager has been STARTED");
    }

    @Deactivate
    protected void deactivate() {
        log.info(" OperationalModesManager has been STOPPED");
    }

    public void addToDatabase(org.onosproject.net.OcOperationalMode opMode) {
        operationalModesDB.put(opMode.modeId, opMode);

        log.debug("OperationalMode {} added to database", opMode.modeId);
    }

    public void removeFromDatabase(int opModeId) {
        operationalModesDB.remove(opModeId);

        log.debug("OperationalMode {} removed to database", opModeId);
    }

    public OcOperationalMode getFromDatabase(int opModeId) {
        return operationalModesDB.get(opModeId);
    }

    public boolean isRegisteredMode(int opModeId) {
        return operationalModesDB.containsKey(opModeId);
    }

    public String getRegisteredModes() {
        return operationalModesDB.keySet().toString();
    }
}
