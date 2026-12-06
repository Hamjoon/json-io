package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SBUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        Field field = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
        field.setAccessible(true);
        boolean valueTrue = (boolean) field.get(optionsTrue);
        assertTrue("writeLongsAsStrings should be true when set to true", valueTrue);

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        boolean valueFalse = (boolean) field.get(optionsFalse);
        assertFalse("writeLongsAsStrings should be false when set to false", valueFalse);
    }
}
