package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_26_SDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // When the flag is set to true, the built WriteOptions must contain true
        WriteOptions optionsTrue = WriteOptionsBuilder.builder()
                .forceMapOutputAsTwoArrays(true)
                .build();

        java.lang.reflect.Field fieldTrue = optionsTrue.getClass()
                .getDeclaredField("forceMapOutputAsTwoArrays");
        fieldTrue.setAccessible(true);
        assertTrue("forceMapOutputAsTwoArrays should be true", (Boolean) fieldTrue.get(optionsTrue));

        // When the flag is set to false, the built WriteOptions must contain false
        WriteOptions optionsFalse = WriteOptionsBuilder.builder()
                .forceMapOutputAsTwoArrays(false)
                .build();

        java.lang.reflect.Field fieldFalse = optionsFalse.getClass()
                .getDeclaredField("forceMapOutputAsTwoArrays");
        fieldFalse.setAccessible(true);
        assertFalse("forceMapOutputAsTwoArrays should be false", (Boolean) fieldFalse.get(optionsFalse));
    }
}
