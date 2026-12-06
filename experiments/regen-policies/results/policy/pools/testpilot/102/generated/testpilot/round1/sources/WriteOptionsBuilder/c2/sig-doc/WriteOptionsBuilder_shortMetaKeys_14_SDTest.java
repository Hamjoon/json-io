package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_shortMetaKeys_14_SDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // shortMetaKeys set to true
        WriteOptions optsTrue = WriteOptionsBuilder.builder()
                                                   .shortMetaKeys(true)
                                                   .build();
        assertTrue("shortMetaKeys should be true when set to true", (Boolean) getField(optsTrue, "shortMetaKeys"));

        // shortMetaKeys set to false
        WriteOptions optsFalse = WriteOptionsBuilder.builder()
                                                    .shortMetaKeys(false)
                                                    .build();
        assertFalse("shortMetaKeys should be false when set to false", (Boolean) getField(optsFalse, "shortMetaKeys"));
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
