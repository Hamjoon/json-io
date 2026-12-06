package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_allowNanAndInfinity_29_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Test that setting the flag to true is reflected in the built WriteOptions
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        Object optionsTrue = builderTrue.build();   // returns a WriteOptions instance
        Field flagField = optionsTrue.getClass().getDeclaredField("allowNanAndInfinity");
        flagField.setAccessible(true);
        assertTrue("allowNanAndInfinity should be true when set to true", (Boolean) flagField.get(optionsTrue));

        // Test that setting the flag to false is reflected in the built WriteOptions
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        Object optionsFalse = builderFalse.build();
        Field flagField2 = optionsFalse.getClass().getDeclaredField("allowNanAndInfinity");
        flagField2.setAccessible(true);
        assertFalse("allowNanAndInfinity should be false when set to false", (Boolean) flagField2.get(optionsFalse));
    }
}
