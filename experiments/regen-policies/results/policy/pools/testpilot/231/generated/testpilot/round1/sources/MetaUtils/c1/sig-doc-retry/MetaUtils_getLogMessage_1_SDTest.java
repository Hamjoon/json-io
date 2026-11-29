package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SDTest {

    @Test
    public void testGetLogMessage() {
        // No arguments (null array) – treat as empty to avoid NPE
        assertEquals("myMethod()", MetaUtils.getLogMessage("myMethod", new Object[0]));

        // No arguments (empty array)
        assertEquals("myMethod()", MetaUtils.getLogMessage("myMethod", new Object[]{}));

        // Simple arguments: String and Integer
        assertEquals("myMethod(a, 2)", MetaUtils.getLogMessage("myMethod", new Object[]{"a", 2}));

        // Arguments containing null and a primitive int array
        // Expected format for primitive array is the standard Java array representation, e.g. [1, 2]
        assertEquals("myMethod(null, [1, 2])",
                MetaUtils.getLogMessage("myMethod", new Object[]{null, new int[]{1, 2}}));

        // Arguments containing an Object array (nested array)
        assertEquals("myMethod([x, y], z)",
                MetaUtils.getLogMessage("myMethod", new Object[]{new String[]{"x", "y"}, "z"}));
    }
}
