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
package org.onosproject.net;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.apache.commons.configuration.HierarchicalConfiguration;
import org.slf4j.Logger;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Random;

import static org.slf4j.LoggerFactory.getLogger;

/**
 * Implementation of Operational Mode descritpion following OpenConfig standard.
 *
 * <p>
 * See openconfig-terminal-device-properties:
 * --- openconfig-version: 0.2.0
 * --- https://openconfig.net/projects/models/schemadocs/yangdoc/openconfig-terminal-device-properties.html
 *
 * Imports:
 * --- openconfig-extensions
 * --- openconfig-transport-types
 * --- openconfig-terminal-device-property-types
 * </p>
 */

public class OcOperationalMode {
    public int modeId;
    public String modeType;
    public Set<DeviceId> supportingDevices = new HashSet<>();
    public ObjectNode opModeCaps = new ObjectMapper().createObjectNode();
    public ObjectNode opModeCapsFec = new ObjectMapper().createObjectNode();
    public ArrayNode opModeCapsPenalties = new ObjectMapper().createArrayNode();
    public ObjectNode opModeCapsFilter = new ObjectMapper().createObjectNode();
    public ObjectNode opModeCapsConstraints = new ObjectMapper().createObjectNode();

    private static final Logger log = getLogger(OcOperationalMode.class);

    private static final Set<String> KEYS_OP_MODE_CAPS = new HashSet<>(Arrays.asList(
            //operational-mode-capabilities.state
            "modulation-format", "bit-rate", "baud-rate", "optical-channel-spectrum-width",
            "min-tx-osnr", "min-rx-osnr", "min-input-power", "max-input-power", "max-chromatic-dispersion",
            "max-differential-group-delay", "max-polarization-dependent-loss"));

    private static final Set<String> KEYS_OP_MODE_CAPS_FEC = new HashSet<>(Arrays.asList(
            //operational-mode-capabilities.fec.state
            "fec-coding", "coding-overhead", "coding-gain", "pre-fec-ber-threshold"));

    private static final Set<String> KEYS_OP_MODE_CAPS_PENALTY = new HashSet<>(Arrays.asList(
            //operational-mode-capabilities.penalties.penalty.state
            "parameter-and-unit", "up-to-boundary", "penalty-value"));

    private static final Set<String> KEYS_OP_MODE_CAPS_FILTER = new HashSet<>(Arrays.asList(
            //operational-mode-capabilities.filter.state
            "pulse-shaping-type"));

    private static final Set<String> KEYS_OP_MODE_CAPS_CONSTRAINTS = new HashSet<>(Arrays.asList(
            //optical-channel-config-value-constraints.state
            "min-central-frequency", "max-central-frequency", "grid-type", "adjustment-granularity",
            "min-channel-spacing", "min-output-power", "max-output-power"));

    public OcOperationalMode(int id, String type) {
        modeId = id;
        modeType = type;

        log.info("New OperationalMode created with id {} - no description", modeId);
    }

    /**
     * Create an empty OpMode to be filled from xml or json.
     */
    public OcOperationalMode() {
        Random random = new Random();

        modeId = random.nextInt(9999);
        modeType = "TRANSCEIVER_MODE_TYPE_EXPLICIT";

        for (String s : KEYS_OP_MODE_CAPS) {
            addOpModeCaps(s, String.valueOf(random.nextInt(100)));
        }

        for (String s : KEYS_OP_MODE_CAPS_FEC) {
            addOpModeCaps(s, String.valueOf(random.nextInt(100)));
        }

        for (String s : KEYS_OP_MODE_CAPS_FILTER) {
            addOpModeCaps(s, String.valueOf(random.nextInt(100)));
        }

        for (String s : KEYS_OP_MODE_CAPS_CONSTRAINTS) {
            addOpModeCaps(s, String.valueOf(random.nextInt(100)));
        }

        addOpModeCapsPenalty("CD_PS_NM", "800.0", "10.0");
        addOpModeCapsPenalty("PMD_PS", "800.0", "10.0");
        addOpModeCapsPenalty("PDL_DB", "800.0", "10.0");

        log.info("New OperationalMode created with id {} - random description", modeId);
    }

    /**
     * Adds an operational mode capability leaf.
     *
     * @param key capability key
     * @param value capability value
     * @return true if the key is supported and added, false otherwise
     */
    public boolean addOpModeCaps(String key, String value) {

        log.info("OpMode {} adding leaf  {}-{}", modeId, key, value);

        if (KEYS_OP_MODE_CAPS.contains(key)) {
            opModeCaps.put(key, value);
            return true;
        }
        if (KEYS_OP_MODE_CAPS_FEC.contains(key)) {
            opModeCapsFec.put(key, value);
            return true;
        }
        if (KEYS_OP_MODE_CAPS_FILTER.contains(key)) {
            opModeCapsFilter.put(key, value);
            return true;
        }
        if (KEYS_OP_MODE_CAPS_CONSTRAINTS.contains(key)) {
            opModeCapsConstraints.put(key, value);
            return true;
        }

        log.error("OperationalMode {} added key is not supported {}", modeId, key);
        return false;
    }

    public boolean addOpModeCapsPenalty(String parameterAndUnit, String upToBoundary, String penaltyValue) {

        log.info("OpMode {} adding penalty sub-object {}-{}", modeId,
                "parameter-and-unit", parameterAndUnit,
                "up-to-boundary", upToBoundary,
                "penalty-value", penaltyValue);

        ObjectNode penalty = new ObjectMapper().createObjectNode();

        penalty.put("parameter-and-unit", parameterAndUnit);
        penalty.put("up-to-boundary", upToBoundary);
        penalty.put("penalty-value", penaltyValue);

        opModeCapsPenalties.add(penalty);

        return true;
    }

    public ObjectNode encode() {
        ObjectNode ocOperationalMode = new ObjectMapper().createObjectNode();

        ocOperationalMode.put("mode-id", modeId);
        ocOperationalMode.put("mode-type", modeType);

        ArrayNode devices = new ObjectMapper().createArrayNode();
        for (DeviceId deviceId :  supportingDevices) {
            ObjectNode deviceNode = new ObjectMapper().createObjectNode();
            deviceNode.put("id", deviceId.toString());
            devices.add(deviceNode);
        }
        ocOperationalMode.putPOJO("supporting-devices", devices);

        ocOperationalMode.put("operational-mode-capabilities", opModeCaps);
        ocOperationalMode.put("fec", opModeCapsFec);
        ocOperationalMode.put("filter", opModeCapsFilter);
        ocOperationalMode.put("optical-channel-config-value-constraints", opModeCapsConstraints);
        ocOperationalMode.put("penalties", opModeCapsPenalties);

        return ocOperationalMode;
    }

    /**
     * Decode a json description of an OpenConfig Operational Mode.
     *
     * @param node JSON object node
     * @return decoded operational mode
     */
    public static OcOperationalMode decodeFromJson(ObjectNode node) {

        OcOperationalMode opMode = new OcOperationalMode(node.get("mode-id").asInt(), node.get("mode-type").asText());

        JsonNode opModeCapsJson = node.get("operational-mode-capabilities");
        for (String key : KEYS_OP_MODE_CAPS) {
            opMode.addOpModeCaps(key, opModeCapsJson.get(key).asText());
        }

        JsonNode opModeCapsFecJson = node.get("fec");
        for (String key : KEYS_OP_MODE_CAPS_FEC) {
            opMode.addOpModeCaps(key, opModeCapsFecJson.get(key).asText());
        }

        JsonNode opModeCapsFilterJson = node.get("filter");
        for (String key : KEYS_OP_MODE_CAPS_FILTER) {
            opMode.addOpModeCaps(key, opModeCapsFilterJson.get(key).asText());
        }

        JsonNode opModeCapsConstraintsJson = node.get("optical-channel-config-value-constraints");
        for (String key : KEYS_OP_MODE_CAPS_CONSTRAINTS) {
            opMode.addOpModeCaps(key, opModeCapsConstraintsJson.get(key).asText());
        }

        JsonNode opModePenaltiesJson = node.get("penalties");
        for (JsonNode penalty : opModePenaltiesJson) {
            opMode.addOpModeCapsPenalty(
                    penalty.get("parameter-and-unit").asText(),
                    penalty.get("up-to-boundary").asText(),
                    penalty.get("penalty-value").asText());
        }

        log.info("OpMode {} correctly parsed from json", opMode.modeId);
        return opMode;
    }

    /**
     * Decode a xml description of an OpenConfig Operational Mode.
     *
     * @param mode XML hierarchical configuration
     * @return decoded operational mode
     */
    public static OcOperationalMode decodeFromXml(HierarchicalConfiguration mode) {
        int id = Integer.decode(mode.getString("state/mode-id"));
        String type = mode.getString("state/mode-type");

        OcOperationalMode opMode = new OcOperationalMode(id, type);

        log.debug("STEP 1 keysOpModeCaps");
        for (String key : KEYS_OP_MODE_CAPS) {
            opMode.addOpModeCaps(key, mode.getString(
                    "explicit-mode/operational-mode-capabilities/state/" + key));
        }

        log.debug("STEP 2 keysOpModeCapsFec");
        for (String key : KEYS_OP_MODE_CAPS_FEC) {
            opMode.addOpModeCaps(key, mode.getString(
                    "explicit-mode/operational-mode-capabilities/fec/state/" + key));
        }

        log.debug("STEP 3 keysOpModeCapsFilter");
        for (String key : KEYS_OP_MODE_CAPS_FILTER) {
            opMode.addOpModeCaps(key, mode.getString(
                    "explicit-mode/operational-mode-capabilities/filter/state/" + key));
        }

        log.debug("STEP 4 keysOpModeCapsConstraints");
        for (String key : KEYS_OP_MODE_CAPS_CONSTRAINTS) {
            opMode.addOpModeCaps(key, mode.getString(
                    "explicit-mode/optical-channel-config-value-constraints/state/" + key));
        }

        if (mode.containsKey("penalty")) {
            log.debug("STEP 5 penalties");
            HierarchicalConfiguration penalties = mode.configurationAt(
                    "explicit-mode/operational-mode-capabilities/penalties");
            List<HierarchicalConfiguration> listPenalties = penalties.configurationsAt("penalty");

            for (HierarchicalConfiguration penalty : listPenalties) {
                log.debug("--- added penalty subfield.");

                opMode.addOpModeCapsPenalty(
                        penalty.getString("state/parameter-and-unit"),
                        penalty.getString("state/up-to-boundary"),
                        penalty.getString("state/penalty-value"));
            }
        }

        log.info("OpMode {} correctly parsed from xml", opMode.modeId);
        return opMode;
    }
}
