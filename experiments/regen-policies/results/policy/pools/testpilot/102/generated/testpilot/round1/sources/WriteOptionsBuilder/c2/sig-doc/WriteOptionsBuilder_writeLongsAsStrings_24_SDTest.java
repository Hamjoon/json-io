package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // ----- true case ----------------------------------------------------
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeLongsAsStrings(true);
        WriteOptions optionsTrue = builderTrue.build();

        // Try to read the flag via a public accessor if it exists
        Boolean flagTrue = null;
        try {
            // Most recent versions expose a getter
            flagTrue = (Boolean) optionsTrue.getClass()
                    .getMethod("isWriteLongsAsStrings")
                    .invoke(optionsTrue);
        } catch (NoSuchMethodException ignored) {
            // Fall back to direct field access
            Field f = optionsTrue.getClass().getDeclaredField("writeLongsAsStrings");
            f.setAccessible(true);
            flagTrue = (Boolean) f.get(optionsTrue);
        }
        assertTrue("writeLongsAsStrings should be true when set to true", flagTrue);

        // ----- false case ---------------------------------------------------
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeLongsAsStrings(false);
        WriteOptions optionsFalse = builderFalse.build();

        Boolean flagFalse = null;
        try {
            flagFalse = (Boolean) optionsFalse.getClass()
                    .getMethod("isWriteLongsAsStrings")
                    .invoke(optionsFalse);
        } catch (NoSuchMethodException ignored) {
            Field f = optionsFalse.getClass().getDeclaredField("writeLongsAsStrings");
            f.setAccessible(true);
            flagFalse = (Boolean) f.get(optionsFalse);
        }
        assertFalse("writeLongsAsStrings should be false when set to false", flagFalse);
    }
}
