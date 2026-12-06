package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_SBTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // Verify that setting the flag to true is reflected in the built WriteOptions
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.forceMapOutputAsTwoArrays(true).build();

        Field flagFieldTrue = optionsTrue.getClass().getDeclaredField("forceMapOutputAsTwoArrays");
        flagFieldTrue.setAccessible(true);
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true", flagFieldTrue.getBoolean(optionsTrue));

        // Verify that setting the flag to false (or leaving it default) results in false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.forceMapOutputAsTwoArrays(false).build();

        Field flagFieldFalse = optionsFalse.getClass().getDeclaredField("forceMapOutputAsTwoArrays");
        flagFieldFalse.setAccessible(true);
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false", flagFieldFalse.getBoolean(optionsFalse));
    }
}
