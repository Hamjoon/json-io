package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        // Verify the internal flag via reflection (the field name in WriteOptions is "writeLongsAsStrings")
        assertTrue("writeLongsAsStrings should be true when set to true",
                (Boolean) getField(optionsTrue, "writeLongsAsStrings"));
        assertFalse("writeLongsAsStrings should be false when set to false",
                (Boolean) getField(optionsFalse, "writeLongsAsStrings"));
    }

    // Helper to read private fields via reflection
    private static Object getField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
