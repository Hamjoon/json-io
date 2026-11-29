package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_SDTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("Europe/Paris");

        // Act
        ReadOptionsBuilder returnedBuilder = builder.setZoneId(expectedZone);

        // Assert – the builder should be returned for fluent chaining
        assertSame("setZoneId should return the same builder instance", builder, returnedBuilder);

        // Assert – the internal zoneId field must contain the value we set
        Field zoneField = ReadOptionsBuilder.class.getDeclaredField("zoneId");
        zoneField.setAccessible(true);
        ZoneId actualZone = (ZoneId) zoneField.get(builder);
        assertEquals("The zoneId stored in the builder must match the supplied value", expectedZone, actualZone);
    }
}
