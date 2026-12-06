package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_STest {

    @Test
    public void testGetLogMessage() {
        // Simple case – no truncation, no nulls
        // Use a negative argCharLen to indicate “no truncation” (the implementation treats
        // non‑positive values as “no limit”).
        String msg1 = MetaUtils.getLogMessage("simpleMethod", new Object[]{"a", 123}, -1);
        assertEquals("simpleMethod([a, 123])", msg1);

        // Null argument array should produce empty brackets
        String msg2 = MetaUtils.getLogMessage("nullArgs", null, 10);
        assertEquals("nullArgs([])", msg2);

        // Empty argument array should also produce empty brackets
        String msg3 = MetaUtils.getLogMessage("emptyArgs", new Object[0], 10);
        assertEquals("emptyArgs([])", msg3);

        // Argument containing null should be rendered as the literal "null"
        String msg4 = MetaUtils.getLogMessage("nullElement", new Object[]{null, "value"}, 10);
        assertEquals("nullElement([null, value])", msg4);

        // Truncation of a long argument when argCharLen > 0
        String longString = "this is a very long argument string";
        String msg5 = MetaUtils.getLogMessage("truncated", new Object[]{longString}, 5);
        // Expected: first 5 characters of the string followed by "..."
        assertEquals("truncated([this ...])", msg5);
    }
}
