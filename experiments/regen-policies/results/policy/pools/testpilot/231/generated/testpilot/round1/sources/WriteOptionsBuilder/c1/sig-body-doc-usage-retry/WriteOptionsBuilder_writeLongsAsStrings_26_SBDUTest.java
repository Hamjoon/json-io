package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SBDUTest {

    private static boolean getWriteLongsAsStrings(WriteOptions options) {
        try {
            Field field = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
            field.setAccessible(true);
            return (boolean) field.get(options);
        } catch (NoSuchFieldException e) {
            // If the field does not exist, try a conventional getter method
            try {
                return (boolean) WriteOptions.class
                        .getMethod("isWriteLongsAsStrings")
                        .invoke(options);
            } catch (Exception ex) {
                fail("Unable to access writeLongsAsStrings via field or getter: " + ex);
                return false; // unreachable
            }
        } catch (Exception e) {
            fail("Unable to access writeLongsAsStrings field: " + e);
            return false; // unreachable
        }
    }

    @Test
    public void testWriteLongsAsStrings() {
        // Test that enabling the option results in a WriteOptions with writeLongsAsStrings == true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertNotNull("WriteOptions should not be null", optionsTrue);
        assertTrue("writeLongsAsStrings should be true when set to true",
                getWriteLongsAsStrings(optionsTrue));

        // Test that disabling the option results in a WriteOptions with writeLongsAsStrings == false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertNotNull("WriteOptions should not be null", optionsFalse);
        assertFalse("writeLongsAsStrings should be false when set to false",
                getWriteLongsAsStrings(optionsFalse));
    }
}
