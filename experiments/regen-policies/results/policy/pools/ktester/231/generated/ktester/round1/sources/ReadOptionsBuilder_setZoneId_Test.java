package com.cedarsoftware.io;

import java.time.ZoneId;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_setZoneId_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make intent explicit.
        builder = null;
    }

    /**
     * Parameter source for valid {@link ZoneId} values.
     */
    private static Stream<ZoneId> validZoneIds() {
        return Stream.of(ZoneId.of("America/New_York"), ZoneId.of("Europe/Paris"), ZoneId.of("UTC"));
    }

    @Test
    void setZoneId_shouldStoreProvidedZoneId() {
        // GIVEN a specific ZoneId to set
        ZoneId expected = ZoneId.of("America/New_York");
        // WHEN we set the zoneId and build the options
        ReadOptionsBuilder returnedBuilder = builder.setZoneId(expected);
        ReadOptions options = builder.build();
        // THEN the builder should return itself (fluent API)
        assertSame(builder, returnedBuilder, "setZoneId must return the same builder instance to allow method chaining");
        // AND the zoneId stored in the built options matches the supplied value
        ZoneId actual = options.getConverterOptions().getZoneId();
        assertEquals(expected, actual, "The zoneId set via the builder should be returned by the built options");
    }

    @Test
    void setZoneId_withNullShouldResultInNullZoneId() {
        // GIVEN a null ZoneId
        ZoneId nullZone = null;
        // WHEN we set the null zoneId and build the options
        ReadOptionsBuilder returnedBuilder = builder.setZoneId(nullZone);
        ReadOptions options = builder.build();
        // THEN the builder still returns itself
        assertSame(builder, returnedBuilder, "Even when null is supplied, setZoneId must return the same builder instance");
        // AND the stored zoneId is null
        ZoneId actual = options.getConverterOptions().getZoneId();
        assertNull(actual, "When a null ZoneId is supplied, the built options should contain a null ZoneId");
    }
}
