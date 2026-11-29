package com.cedarsoftware.io;

import org.junit.Test;

import java.time.ZoneId;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_SDTest {

    @Test
    public void testSetZoneId() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("Europe/Paris");

        // Act
        ReadOptionsBuilder returnedBuilder = builder.setZoneId(expectedZone);

        // Assert – the builder should be returned for fluent chaining
        assertSame("setZoneId should return the same builder instance", builder, returnedBuilder);

        // Assert – the built ReadOptions must contain the zoneId we set
        ReadOptions options = builder.build();
        assertEquals("The zoneId stored in the built ReadOptions must match the supplied value",
                     expectedZone, options.getZoneId());
    }
}
