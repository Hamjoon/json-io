package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that the {@code shortMetaKeys} flag on {@link WriteOptions} is correctly set via
 * {@link WriteOptionsBuilder}. The original test used a non‑existent static {@code builder()}
 * method; this version creates a builder instance directly, which matches the current API.
 */
public class WriteOptionsBuilder_shortMetaKeys_14_SDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // shortMetaKeys set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.shortMetaKeys(true);
        WriteOptions optsTrue = builderTrue.build();
        assertTrue("shortMetaKeys should be true when set to true",
                (Boolean) getField(optsTrue, "shortMetaKeys"));

        // shortMetaKeys set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.shortMetaKeys(false);
        WriteOptions optsFalse = builderFalse.build();
        assertFalse("shortMetaKeys should be false when set to false",
                (Boolean) getField(optsFalse, "shortMetaKeys"));
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
