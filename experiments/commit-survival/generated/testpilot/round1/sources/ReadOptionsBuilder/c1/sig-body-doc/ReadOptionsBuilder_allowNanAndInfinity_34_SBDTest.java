package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_34_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Test that enabling the flag results in a true value in the built options
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        Object optionsTrue = builderTrue.allowNanAndInfinity(true).build();

        java.lang.reflect.Field fieldTrue = optionsTrue.getClass()
                .getDeclaredField("allowNanAndInfinity");
        fieldTrue.setAccessible(true);
        assertTrue("allowNanAndInfinity should be true when set to true",
                (Boolean) fieldTrue.get(optionsTrue));

        // Test that disabling the flag results in a false value in the built options
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        Object optionsFalse = builderFalse.allowNanAndInfinity(false).build();

        java.lang.reflect.Field fieldFalse = optionsFalse.getClass()
                .getDeclaredField("allowNanAndInfinity");
        fieldFalse.setAccessible(true);
        assertFalse("allowNanAndInfinity should be false when set to false",
                (Boolean) fieldFalse.get(optionsFalse));
    }
}
