package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SBDTest {

    @Test
    public void testGetLogMessage() {
        // 1. Normal method name with short arguments
        String msg1 = MetaUtils.getLogMessage("simpleMethod", new Object[]{"arg1", 123});
        assertEquals("simpleMethod(arg1, 123)", msg1);

        // 2. Null method name should be rendered as \"null\"
        String msg2 = MetaUtils.getLogMessage(null, new Object[]{"x"});
        assertEquals("null(x)", msg2);

        // 3. Null args array should produce empty parentheses
        String msg3 = MetaUtils.getLogMessage("noArgs", null);
        assertEquals("noArgs()", msg3);

        // 4. Empty args array should also produce empty parentheses
        String msg4 = MetaUtils.getLogMessage("emptyArgs", new Object[]{});
        assertEquals("emptyArgs()", msg4);

        // 5. Argument that is null should be rendered as the literal \"null\"
        String msg5 = MetaUtils.getLogMessage("nullArg", new Object[]{null});
        assertEquals("nullArg(null)", msg5);

        // 6. Long argument should be truncated to 64 characters plus an ellipsis
        String longString = "a very long string that exceeds the maximum length of sixty-four characters which should be truncated";
        // The first 64 characters of the above string are:
        // "a very long string that exceeds the maximum length of sixty-four"
        String expectedTruncated = "a very long string that exceeds the maximum length of sixty-four...";
        String msg6 = MetaUtils.getLogMessage("truncMethod", new Object[]{longString});
        assertEquals("truncMethod(" + expectedTruncated + ")", msg6);
    }
}
