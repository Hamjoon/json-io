package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SBDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // ----- test with flag set to true -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        Object optionsTrue = builderTrue.writeLongsAsStrings(true).build();

        Field flagFieldTrue = optionsTrue.getClass().getDeclaredField("writeLongsAsStrings");
        flagFieldTrue.setAccessible(true);
        assertTrue("writeLongsAsStrings should be true when set to true", (Boolean) flagFieldTrue.get(optionsTrue));

        // ----- test with flag set to false -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        Object optionsFalse = builderFalse.writeLongsAsStrings(false).build();

        Field flagFieldFalse = optionsFalse.getClass().getDeclaredField("writeLongsAsStrings");
        flagFieldFalse.setAccessible(true);
        assertFalse("writeLongsAsStrings should be false when set to false", (Boolean) flagFieldFalse.get(optionsFalse));
    }
}
