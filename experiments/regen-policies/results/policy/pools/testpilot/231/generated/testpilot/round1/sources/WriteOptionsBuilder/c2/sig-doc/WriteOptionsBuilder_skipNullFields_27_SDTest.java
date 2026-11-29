package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_27_SDTest {

    @Test
    public void testSkipNullFields() throws Exception {
        // true -> null fields should be skipped
        WriteOptions optionsSkip = WriteOptionsBuilder.builder()
                .skipNullFields(true)
                .build();
        assertTrue("skipNullFields(true) should result in true in WriteOptions",
                (Boolean) getPrivateField(optionsSkip, "skipNullFields"));

        // false -> null fields should be written
        WriteOptions optionsWrite = WriteOptionsBuilder.builder()
                .skipNullFields(false)
                .build();
        assertFalse("skipNullFields(false) should result in false in WriteOptions",
                (Boolean) getPrivateField(optionsWrite, "skipNullFields"));
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
