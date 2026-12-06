package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_27_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // ----- true case ----------------------------------------------------
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        builderTrue.allowNanAndInfinity(true);
        WriteOptions optionsTrue = builderTrue.build();

        // Use reflection to read the private flag (covers both public getter absence and encapsulation)
        Field flagFieldTrue = WriteOptions.class.getDeclaredField("allowNanAndInfinity");
        flagFieldTrue.setAccessible(true);
        boolean flagValueTrue = (Boolean) flagFieldTrue.get(optionsTrue);
        assertTrue("allowNanAndInfinity should be true when set to true", flagValueTrue);

        // ----- false case ---------------------------------------------------
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        builderFalse.allowNanAndInfinity(false);
        WriteOptions optionsFalse = builderFalse.build();

        Field flagFieldFalse = WriteOptions.class.getDeclaredField("allowNanAndInfinity");
        flagFieldFalse.setAccessible(true);
        boolean flagValueFalse = (Boolean) flagFieldFalse.get(optionsFalse);
        assertFalse("allowNanAndInfinity should be false when set to false", flagValueFalse);
    }
}
