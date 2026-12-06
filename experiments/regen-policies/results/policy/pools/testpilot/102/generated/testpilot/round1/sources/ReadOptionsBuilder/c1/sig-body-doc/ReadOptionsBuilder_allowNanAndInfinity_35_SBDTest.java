package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Build options with allowNanAndInfinity set to true
        ReadOptions optionsTrue = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();

        // Build options with allowNanAndInfinity set to false
        ReadOptions optionsFalse = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();

        // Use reflection to read the private/protected field (if it is not public)
        Field nanInfField = ReadOptions.class.getDeclaredField("allowNanAndInfinity");
        nanInfField.setAccessible(true);

        // Verify the flag was correctly stored
        assertTrue("allowNanAndInfinity should be true when set to true", (Boolean) nanInfField.get(optionsTrue));
        assertFalse("allowNanAndInfinity should be false when set to false", (Boolean) nanInfField.get(optionsFalse));
    }
}
