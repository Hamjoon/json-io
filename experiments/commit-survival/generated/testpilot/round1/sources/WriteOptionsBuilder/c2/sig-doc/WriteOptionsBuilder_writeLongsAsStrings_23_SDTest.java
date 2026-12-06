package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a fresh builder and enable the option
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedTrue = builderTrue.writeLongsAsStrings(true);

        // The method should return the same builder instance (fluent API)
        assertSame("writeLongsAsStrings should return the same builder instance", builderTrue, returnedTrue);

        // Verify the internal flag is set to true
        Field flagField = WriteOptionsBuilder.class.getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        Object flagValueTrue = flagField.get(builderTrue);
        assertTrue("writeLongsAsStrings flag should be true after enabling", (Boolean) flagValueTrue);

        // Now test the false case
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedFalse = builderFalse.writeLongsAsStrings(false);
        assertSame("writeLongsAsStrings should return the same builder instance", builderFalse, returnedFalse);

        Object flagValueFalse = flagField.get(builderFalse);
        assertFalse("writeLongsAsStrings flag should be false after disabling", (Boolean) flagValueFalse);
    }
}
