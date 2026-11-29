package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SBTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Test with true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeLongsAsStrings(true);
        WriteOptions optionsTrue = builderTrue.build();

        Field field = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
        field.setAccessible(true);
        boolean valueTrue = (Boolean) field.get(optionsTrue);
        assertTrue("writeLongsAsStrings should be true when set to true", valueTrue);

        // Test with false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeLongsAsStrings(false);
        WriteOptions optionsFalse = builderFalse.build();

        boolean valueFalse = (Boolean) field.get(optionsFalse);
        assertFalse("writeLongsAsStrings should be false when set to false", valueFalse);
    }
}
