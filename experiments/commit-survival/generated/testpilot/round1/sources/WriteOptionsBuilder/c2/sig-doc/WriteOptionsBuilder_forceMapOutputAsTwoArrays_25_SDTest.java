package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_SDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // ----- test with true -------------------------------------------------
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder()
                                                             .forceMapOutputAsTwoArrays(true);
        // Build the options object (the concrete type is WriteOptions)
        Object optionsTrue = builderTrue.build();

        // Use reflection to read the private flag
        Field flagFieldTrue = optionsTrue.getClass().getDeclaredField("forceMapOutputAsTwoArrays");
        flagFieldTrue.setAccessible(true);
        boolean flagValueTrue = (boolean) flagFieldTrue.get(optionsTrue);

        assertTrue("forceMapOutputAsTwoArrays should be true when set to true", flagValueTrue);

        // ----- test with false ------------------------------------------------
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder()
                                                              .forceMapOutputAsTwoArrays(false);
        Object optionsFalse = builderFalse.build();

        Field flagFieldFalse = optionsFalse.getClass().getDeclaredField("forceMapOutputAsTwoArrays");
        flagFieldFalse.setAccessible(true);
        boolean flagValueFalse = (boolean) flagFieldFalse.get(optionsFalse);

        assertFalse("forceMapOutputAsTwoArrays should be false when set to false", flagValueFalse);
    }
}
