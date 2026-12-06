package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeLongsAsStrings(boolean)}.
 */
public class WriteOptionsBuilder_writeLongsAsStrings_26_SBDUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // true case
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder().writeLongsAsStrings(true);
        Object optionsTrue = builderTrue.build(); // returns WriteOptions
        Field flagFieldTrue = optionsTrue.getClass().getDeclaredField("writeLongsAsStrings");
        flagFieldTrue.setAccessible(true);
        boolean flagTrue = (Boolean) flagFieldTrue.get(optionsTrue);
        assertTrue("writeLongsAsStrings should be true when set to true", flagTrue);

        // false case
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder().writeLongsAsStrings(false);
        Object optionsFalse = builderFalse.build();
        Field flagFieldFalse = optionsFalse.getClass().getDeclaredField("writeLongsAsStrings");
        flagFieldFalse.setAccessible(true);
        boolean flagFalse = (Boolean) flagFieldFalse.get(optionsFalse);
        assertFalse("writeLongsAsStrings should be false when set to false", flagFalse);
    }
}
