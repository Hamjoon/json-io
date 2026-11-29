package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#allowNanAndInfinity(boolean)}.
 */
public class ReadOptionsBuilder_allowNanAndInfinity_34_SBTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // ----- true case ----------------------------------------------------
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.allowNanAndInfinity(true).build();

        // Use reflection to read the private field inside ReadOptions
        Field fTrue = optionsTrue.getClass().getDeclaredField("allowNanAndInfinity");
        fTrue.setAccessible(true);
        boolean valueTrue = (boolean) fTrue.get(optionsTrue);
        assertTrue("allowNanAndInfinity should be true when set to true", valueTrue);

        // ----- false case ---------------------------------------------------
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.allowNanAndInfinity(false).build();

        Field fFalse = optionsFalse.getClass().getDeclaredField("allowNanAndInfinity");
        fFalse.setAccessible(true);
        boolean valueFalse = (boolean) fFalse.get(optionsFalse);
        assertFalse("allowNanAndInfinity should be false when set to false", valueFalse);
    }
}
