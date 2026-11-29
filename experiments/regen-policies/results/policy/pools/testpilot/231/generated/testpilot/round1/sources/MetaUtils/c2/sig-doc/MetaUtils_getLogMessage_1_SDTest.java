package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SDTest {

    @Test
    public void testGetLogMessage() {
        // 1. Null argument array should produce empty parentheses
        assertEquals("myMethod()", MetaUtils.getLogMessage("myMethod", null));

        // 2. Empty argument array should also produce empty parentheses
        assertEquals("myMethod()", MetaUtils.getLogMessage("myMethod", new Object[]{}));

        // 3. Mixed argument types (int, String, null) should be rendered correctly
        assertEquals("myMethod(42, hello, null)",
                MetaUtils.getLogMessage("myMethod", new Object[]{42, "hello", null}));

        // 4. An array argument should be rendered using its toString representation (e.g., [1, 2, 3])
        int[] intArray = new int[]{1, 2, 3};
        assertEquals("myMethod([1, 2, 3])",
                MetaUtils.getLogMessage("myMethod", new Object[]{intArray}));
    }
}
