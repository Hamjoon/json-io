package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneId;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class ReadOptionsBuilder_setZoneId_Test {

    private ReadOptionsBuilder builder;

    /**
     * Helper holder describing a single test scenario for the “additional” group.
     */
    private static final class Scenario {

        /**
         * Ordered list of ZoneId values to apply via successive setZoneId calls.
         */
        final List<ZoneId> zoneIds;

        /**
         * Optional locale to set after the zoneId calls (null = no locale call).
         */
        final Locale locale;

        /**
         * Human readable description used in the test name.
         */
        final String description;

        Scenario(List<ZoneId> zoneIds, Locale locale, String description) {
            this.zoneIds = Objects.requireNonNull(zoneIds);
            this.locale = locale;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid state leakage
        builder = new ReadOptionsBuilder();
    }

    /**
     * Parameter source for the basic {@code setZoneId} scenarios.
     *
     * @return a stream of arguments: the {@link ZoneId} to set and a textual description.
     */
    static Stream<Arguments> basicZoneIdProvider() {
        return Stream.of(Arguments.of(ZoneId.of("America/New_York"), "region based ZoneId"), Arguments.of(null, "null ZoneId"), Arguments.of(ZoneId.systemDefault(), "system default ZoneId"));
    }

    /**
     * Parameter source for the additional {@code setZoneId} scenarios.
     *
     * @return a stream of {@link Scenario} objects.
     */
    static Stream<Arguments> additionalZoneIdProvider() {
        return Stream.of(// 1. UTC zone
        Arguments.of(new Scenario(Collections.singletonList(ZoneId.of("UTC")), null, "UTC ZoneId")), // 2. Fixed‑offset ZoneId (GMT+03:00)
        Arguments.of(new Scenario(Collections.singletonList(ZoneOffset.ofHours(3)), null, "fixed‑offset ZoneId (GMT+03)")), // 3. Two successive calls – last one wins
        Arguments.of(new Scenario(Arrays.asList(ZoneId.of("America/Los_Angeles"), ZoneId.of("Europe/Paris")), null, "two successive setZoneId calls, last overwrites first")), // 4. setZoneId followed by setLocale (fluent chaining)
        Arguments.of(new Scenario(Collections.singletonList(ZoneId.of("Asia/Tokyo")), Locale.JAPAN, "setZoneId then setLocale (fluent chaining)")));
    }

    @Test
    void setZoneId_assignsZoneIdAndReturnsBuilder() {
        // GIVEN
        ZoneId expectedZone = ZoneId.of("America/New_York");
        // WHEN
        ReadOptionsBuilder returned = builder.setZoneId(expectedZone);
        ReadOptions readOptions = builder.build();
        // THEN
        assertSame(builder, returned, "setZoneId should return the same builder instance for chaining");
        assertNotNull(readOptions, "build() should return a non‑null ReadOptions instance");
        assertEquals(expectedZone, readOptions.getConverterOptions().getZoneId(), "The zoneId set via the builder must be reflected in the built ReadOptions");
    }

    @Test
    void setZoneId_allowsNullValue() {
        // GIVEN
        ZoneId nullZone = null;
        // WHEN
        builder.setZoneId(nullZone);
        ReadOptions readOptions = builder.build();
        // THEN
        assertNull(readOptions.getConverterOptions().getZoneId(), "Setting a null ZoneId should result in a null zoneId in the built options");
    }

    @ParameterizedTest(name = "[{index}] {0.description}")
    @MethodSource("additionalZoneIdProvider")
    void setZoneId_additionalScenarios(Scenario scenario) {
        // GIVEN – a fresh builder (provided by @BeforeEach)
        // WHEN – apply each zoneId in order, asserting the fluent return each time
        for (ZoneId z : scenario.zoneIds) {
            ReadOptionsBuilder returned = builder.setZoneId(z);
            assertSame(builder, returned, "Each setZoneId call must return the same builder instance for chaining");
        }
        // OPTIONAL – apply locale if the scenario specifies it
        if (scenario.locale != null) {
            ReadOptionsBuilder returned = builder.setLocale(scenario.locale);
            assertSame(builder, returned, "setLocale must also return the same builder instance for chaining");
        }
        // Build the final ReadOptions
        ReadOptions readOptions = builder.build();
        // THEN – verify the final state reflects the *last* zoneId supplied
        ZoneId expectedZone = scenario.zoneIds.get(scenario.zoneIds.size() - 1);
        assertEquals(expectedZone, readOptions.getConverterOptions().getZoneId(), "The final zoneId should be the last one supplied in the scenario");
        // Verify locale if it was set
        if (scenario.locale != null) {
            assertEquals(scenario.locale, readOptions.getConverterOptions().getLocale(), "Locale should be set correctly when setLocale is chained");
        }
    }
}