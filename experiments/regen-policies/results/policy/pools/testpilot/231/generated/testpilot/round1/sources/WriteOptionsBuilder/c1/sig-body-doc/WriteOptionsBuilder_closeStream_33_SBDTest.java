package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_33_SBDTest {

    @Test
    public void testCloseStream() throws Exception {
        // 1. Verify the default value (should be true)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        Object defaultOptions = defaultBuilder.build();               // WriteOptions instance
        boolean defaultClose = (boolean) getPrivateField(defaultOptions, "closeStream");
        assertTrue("Default closeStream should be true", defaultClose);

        // 2. Verify that calling closeStream(false) changes the flag to false
        WriteOptionsBuilder customBuilder = new WriteOptionsBuilder();
        customBuilder.closeStream(false);
        Object customOptions = customBuilder.build();
        boolean customClose = (boolean) getPrivateField(customOptions, "closeStream");
        assertFalse("closeStream(false) should set the flag to false", customClose);
    }

    /**
     * Utility to read a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
