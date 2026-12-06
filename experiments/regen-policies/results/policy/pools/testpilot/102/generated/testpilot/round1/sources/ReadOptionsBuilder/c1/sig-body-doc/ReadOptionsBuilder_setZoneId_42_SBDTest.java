package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_42_SBDTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange – pick a known ZoneId
        ZoneId expectedZone = ZoneId.of("America/Los_Angeles");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – set the zone id via the builder
        builder.setZoneId(expectedZone);

        // Assert – use reflection to verify the internal state of the builder
        // 1. Get the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. From the options object, get the private 'converterOptions' field
        Field converterField = options.getClass().getDeclaredField("converterOptions");
        converterField.setAccessible(true);
        Object converterOptions = converterField.get(options);

        // 3. From the converterOptions object, get the private 'zoneId' field
        Field zoneIdField = converterOptions.getClass().getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        Object actualZone = zoneIdField.get(converterOptions);

        // Verify that the zone id stored inside the builder matches the one we set
        assertSame("The zoneId stored in the builder should be the one that was set", expectedZone, actualZone);
    }
}
