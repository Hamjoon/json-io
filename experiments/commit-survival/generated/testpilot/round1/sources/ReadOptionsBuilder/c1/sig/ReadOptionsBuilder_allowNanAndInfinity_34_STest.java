package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_34_STest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // ----- true case ----------------------------------------------------
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.allowNanAndInfinity(true).build();

        // Verify the internal flag is set to true (use reflection to avoid
        // dependence on the exact accessor name)
        Field flagFieldTrue = optionsTrue.getClass().getDeclaredField("allowNanAndInfinity");
        flagFieldTrue.setAccessible(true);
        assertEquals("allowNanAndInfinity should be true when set to true",
                Boolean.TRUE, flagFieldTrue.get(optionsTrue));

        // ----- false case ---------------------------------------------------
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.allowNanAndInfinity(false).build();

        Field flagFieldFalse = optionsFalse.getClass().getDeclaredField("allowNanAndInfinity");
        flagFieldFalse.setAccessible(true);
        assertEquals("allowNanAndInfinity should be false when set to false",
                Boolean.FALSE, flagFieldFalse.get(optionsFalse));
    }
}
