package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_shortMetaKeys_14_SBTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // Create a fresh builder and build the default options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = builder.build();

        // Verify the default value of shortMetaKeys (expected false)
        boolean defaultShortMeta = (boolean) getFieldValue(defaultOptions, "shortMetaKeys");
        assertFalse("Default shortMetaKeys should be false", defaultShortMeta);

        // Enable shortMetaKeys via the builder
        WriteOptions shortMetaOptions = builder.shortMetaKeys(true).build();

        // Verify that the flag is now true
        boolean shortMetaEnabled = (boolean) getFieldValue(shortMetaOptions, "shortMetaKeys");
        assertTrue("shortMetaKeys should be true after calling shortMetaKeys(true)", shortMetaEnabled);
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getFieldValue(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
