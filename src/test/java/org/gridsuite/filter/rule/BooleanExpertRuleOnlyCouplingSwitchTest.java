/*
 * Copyright (c) 2026, RTE (http://www.rte-france.com)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 * SPDX-License-Identifier: MPL-2.0
 */

package org.gridsuite.filter.rule;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.powsybl.iidm.network.Identifiable;
import com.powsybl.iidm.network.IdentifiableType;
import com.powsybl.iidm.network.Switch;
import org.gridsuite.filter.utils.expertfilter.ExpertFilterUtils;
import org.gridsuite.filter.utils.expertfilter.FieldType;
import org.gridsuite.filter.utils.expertfilter.OperatorType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;

import java.util.HashMap;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.gridsuite.filter.utils.expertfilter.OperatorType.EQUALS;
import static org.gridsuite.filter.utils.expertfilter.OperatorType.NOT_EQUALS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class BooleanExpertRuleOnlyCouplingSwitchTest {

    @ParameterizedTest
    @MethodSource("provideCouplingSwitchEvaluationCases")
    void testEvaluateOnlyCouplingSwitch(OperatorType operator, Boolean value, Identifiable<?> equipment, boolean expected) {
        BooleanExpertRule rule = BooleanExpertRule.builder()
                .field(FieldType.ONLY_COUPLING_SWITCH)
                .operator(operator)
                .value(value)
                .build();

        try (MockedStatic<ExpertFilterUtils> utils = mockStatic(ExpertFilterUtils.class)) {
            utils.when(() -> ExpertFilterUtils.isCouplingSwitch((Switch) equipment, new HashMap<>()))
                    .thenReturn(value);

            assertEquals(expected, rule.evaluateRule(equipment));
        }
    }

    static Stream<Arguments> provideCouplingSwitchEvaluationCases() {
        Switch switchEquipment = mock(Switch.class);
        when(switchEquipment.getType()).thenReturn(IdentifiableType.SWITCH);

        return Stream.of(
                Arguments.of(EQUALS, true, switchEquipment, false),
                Arguments.of(EQUALS, false, switchEquipment, false),
                Arguments.of(NOT_EQUALS, false, switchEquipment, false),
                Arguments.of(NOT_EQUALS, true, switchEquipment, false)
        );
    }

    @Test
    void testOnlyCouplingSwitchRoundTripSerialization() throws JsonProcessingException {
        BooleanExpertRule rule = BooleanExpertRule.builder()
                .field(FieldType.ONLY_COUPLING_SWITCH)
                .operator(EQUALS)
                .value(true)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        String serializedRule = objectMapper.writeValueAsString(rule);

        assertThat(objectMapper.readValue(serializedRule, ExpertRule.class)).isEqualTo(rule);
    }
}
