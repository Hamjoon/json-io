package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_STest {

    @Test
    public void testGetLogMessage() {
        // Normal case with several arguments, including a null
        String msg1 = MetaUtils.getLogMessage("myMethod", "foo", 42, null);
        assertEquals("myMethod(foo, 42, null)", msg1);

        // Empty argument list should produce just the method name with empty parentheses
        String msg2 = MetaUtils.getLogMessage("noArgs");
        assertEquals("noArgs()", msg2);

        // A null argument array should be treated the same as an empty array
        String msg3 = MetaUtils.getLogMessage("nullArgs", (Object[]) null);
        assertEquals("nullArgs()", msg3);
    }
}
