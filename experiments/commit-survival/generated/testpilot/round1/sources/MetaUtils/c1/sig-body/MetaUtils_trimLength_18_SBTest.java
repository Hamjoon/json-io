package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_trimLength_18_SBTest {

    @Test
    public void testTrimLength() {
        // Null input should return 0
        assertEquals(0, MetaUtils.trimLength(null));

        // Empty string should return 0
        assertEquals(0, MetaUtils.trimLength(""));

        // String containing only whitespace should be trimmed to length 0
        assertEquals(0, MetaUtils.trimLength("   "));
        assertEquals(0, MetaUtils.trimLength("\t\n\r"));

        // String with leading and trailing whitespace should have length of trimmed content
        assertEquals(5, MetaUtils.trimLength("  hello  "));
        assertEquals(3, MetaUtils.trimLength("\tabc\n"));

        // String without any surrounding whitespace should return its original length
        assertEquals(4, MetaUtils.trimLength("test"));
    }
}
