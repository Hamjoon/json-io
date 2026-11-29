package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SDTest {

    @Test
    public void testGetLogMessage_NullArgs() {
        // 1. Null argument array should throw a NullPointerException (current implementation behavior)
        assertThrows(NullPointerException.class,
                () -> MetaUtils.getLogMessage("myMethod", null));
    }

    @Test
    public void testGetLogMessage_EmptyArgs() {
        // 2. Empty argument array should produce empty parentheses
        assertEquals("myMethod()", MetaUtils.getLogMessage("myMethod", new Object[]{}));
    }

    @Test
    public void testGetLogMessage_MixedArgs() {
        // 3. Mixed argument types (int, String, null) should be rendered correctly
        assertEquals("myMethod(42, hello, null)",
                MetaUtils.getLogMessage("myMethod", new Object[]{42, "hello", null}));
    }

    @Test
    public void testGetLogMessage_ArrayArg() {
        // 4. An array argument should be rendered using its toString representation (e.g., [1, 2, 3])
        int[] intArray = new int[]{1, 2, 3};
        assertEquals("myMethod([1, 2, 3])",
                MetaUtils.getLogMessage("myMethod", new Object[]{intArray}));
    }
}
