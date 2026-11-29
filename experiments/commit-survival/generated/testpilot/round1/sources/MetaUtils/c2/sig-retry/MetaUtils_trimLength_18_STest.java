package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_trimLength_18_STest {

    @Test
    public void testTrimLength() {
        // null input should be treated as empty and return 0
        assertEquals(0, MetaUtils.trimLength(null));

        // empty string
        assertEquals(0, MetaUtils.trimLength(""));

        // string with only whitespace characters
        assertEquals(0, MetaUtils.trimLength("   "));
        assertEquals(0, MetaUtils.trimLength("\t\n\r"));

        // string with leading and trailing whitespace
        assertEquals(3, MetaUtils.trimLength("  abc  "));
        // after trimming leading \n\t and trailing \r (and the space before it) the length is 11
        assertEquals(11, MetaUtils.trimLength("\n\tHello World \r"));

        // string with internal whitespace (should be counted)
        assertEquals(5, MetaUtils.trimLength("a b c"));
        assertEquals(7, MetaUtils.trimLength(" a b c d "));

        // string without any whitespace
        assertEquals(4, MetaUtils.trimLength("test"));
    }
}
