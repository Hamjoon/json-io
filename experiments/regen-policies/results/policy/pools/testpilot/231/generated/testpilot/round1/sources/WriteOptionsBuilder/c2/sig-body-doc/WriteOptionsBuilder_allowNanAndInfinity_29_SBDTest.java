package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_29_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // ----- case 1: enable NAN/Infinity handling -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        Object optionsTrue = builderTrue.build();               // returns WriteOptions
        Field flagFieldTrue = optionsTrue.getClass()
                                         .getDeclaredField("allowNanAndInfinity");
        flagFieldTrue.setAccessible(true);
        boolean flagValueTrue = (Boolean) flagFieldTrue.get(optionsTrue);
        assertTrue("allowNanAndInfinity should be true when set to true", flagValueTrue);

        // ----- case 2: disable NAN/Infinity handling -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        Object optionsFalse = builderFalse.build();             // returns WriteOptions
        Field flagFieldFalse = optionsFalse.getClass()
                                           .getDeclaredField("allowNanAndInfinity");
        flagFieldFalse.setAccessible(true);
        boolean flagValueFalse = (Boolean) flagFieldFalse.get(optionsFalse);
        assertFalse("allowNanAndInfinity should be false when set to false", flagValueFalse);
    }
}
