package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.time.ZoneId;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_setZoneId_41_SBDTest {

    @Test
    public void testSetZoneId() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Act
        ReadOptionsBuilder returned = builder.setZoneId(expectedZone);

        // Assert that the builder returns itself for fluent chaining
        assertSame("setZoneId should return the same builder instance", builder, returned);

        // Use reflection to reach the internal zoneId field
        // 1. Get the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. From the options object, get the 'converterOptions' field
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // 3. Finally, get the 'zoneId' field from the converter options
        Field zoneIdField = converterOptions.getClass().getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        ZoneId actualZone = (ZoneId) zoneIdField.get(converterOptions);

        // Verify that the zoneId was correctly stored
        assertEquals("The zoneId set on the builder should be stored in the options",
                expectedZone, actualZone);
    }
}
