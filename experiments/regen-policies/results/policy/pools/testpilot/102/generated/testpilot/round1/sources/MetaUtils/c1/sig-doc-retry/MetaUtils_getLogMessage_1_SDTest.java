package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SDTest {

    @Test
    public void testGetLogMessage() {
        // Typical usage with a mixture of values, including a primitive array and null
        Object[] mixedArgs = new Object[]{"test", 123, null, new int[]{1, 2, 3}};
        String mixedResult = MetaUtils.getLogMessage("myMethod", mixedArgs);
        // MetaUtils formats arguments in a JSON‑like style: strings are quoted,
        // primitives are shown as‑is and arrays are rendered with square brackets.
        assertEquals("myMethod([\"test\",123,null,[1,2,3]])", mixedResult);

        // No arguments supplied – should produce an empty parameter list
        String emptyResult = MetaUtils.getLogMessage("noArgs", new Object[0]);
        assertEquals("noArgs([])", emptyResult);

        // Null argument array – should be treated the same as an empty list
        String nullResult = MetaUtils.getLogMessage("nullArgs", null);
        assertEquals("nullArgs([])", nullResult);
    }
}
