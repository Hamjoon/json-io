package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_allowNanAndInfinity_27_SBTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Test that enabling the option really sets the internal flag to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        Object optionsTrue = builderTrue.build();

        Field flagFieldTrue = optionsTrue.getClass().getDeclaredField("allowNanAndInfinity");
        flagFieldTrue.setAccessible(true);
        assertTrue("allowNanAndInfinity should be true when set to true", (Boolean) flagFieldTrue.get(optionsTrue));

        // Test that disabling the option really sets the internal flag to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        Object optionsFalse = builderFalse.build();

        Field flagFieldFalse = optionsFalse.getClass().getDeclaredField("allowNanAndInfinity");
        flagFieldFalse.setAccessible(true);
        assertFalse("allowNanAndInfinity should be false when set to false", (Boolean) flagFieldFalse.get(optionsFalse));
    }
}
