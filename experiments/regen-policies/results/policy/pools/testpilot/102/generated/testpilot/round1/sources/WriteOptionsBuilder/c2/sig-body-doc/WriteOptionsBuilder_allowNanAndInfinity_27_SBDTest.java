package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_27_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // ----- true case ----------------------------------------------------
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        // Build the WriteOptions instance (the builder always returns the same
        // internal options object, but we use build() for clarity if it exists)
        WriteOptions optionsTrue = builderTrue.build();

        // Verify the internal flag is true via reflection (the field is package‑private)
        Field flagFieldTrue = optionsTrue.getClass().getDeclaredField("allowNanAndInfinity");
        flagFieldTrue.setAccessible(true);
        boolean flagValueTrue = (Boolean) flagFieldTrue.get(optionsTrue);
        assertTrue("allowNanAndInfinity should be true when set to true", flagValueTrue);

        // ----- false case ---------------------------------------------------
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        WriteOptions optionsFalse = builderFalse.build();

        Field flagFieldFalse = optionsFalse.getClass().getDeclaredField("allowNanAndInfinity");
        flagFieldFalse.setAccessible(true);
        boolean flagValueFalse = (Boolean) flagFieldFalse.get(optionsFalse);
        assertFalse("allowNanAndInfinity should be false when set to false", flagValueFalse);
    }
}
