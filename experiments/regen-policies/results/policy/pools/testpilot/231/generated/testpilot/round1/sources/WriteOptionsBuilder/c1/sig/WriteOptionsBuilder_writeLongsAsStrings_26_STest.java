package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_STest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // 1. Verify the default value (should be false)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        boolean defaultValue = (boolean) getPrivateField(defaultOptions, "writeLongsAsStrings");
        assertFalse("Default writeLongsAsStrings should be false", defaultValue);

        // 2. Set the flag to true and verify
        WriteOptions trueOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        boolean trueValue = (boolean) getPrivateField(trueOptions, "writeLongsAsStrings");
        assertTrue("writeLongsAsStrings should be true after setting true", trueValue);

        // 3. Explicitly set the flag to false and verify
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        boolean falseValue = (boolean) getPrivateField(falseOptions, "writeLongsAsStrings");
        assertFalse("writeLongsAsStrings should be false after setting false", falseValue);
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
