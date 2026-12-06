package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_SBTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // Verify that the default value is false
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        Field field = WriteOptions.class.getDeclaredField("forceMapOutputAsTwoArrays");
        field.setAccessible(true);
        assertFalse("Default should be false", (Boolean) field.get(defaultOptions));

        // Set the flag to true and verify
        WriteOptions trueOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true)
                .build();
        assertTrue("Flag should be true after setting true",
                (Boolean) field.get(trueOptions));

        // Set the flag back to false and verify
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(false)
                .build();
        assertFalse("Flag should be false after setting false",
                (Boolean) field.get(falseOptions));
    }
}
