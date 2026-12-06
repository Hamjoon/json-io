package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_trimLength_18_SDTest {

    @Test
    public void testTrimLength() {
        // null input should return 0
        assertEquals("null should yield 0", 0, MetaUtils.trimLength(null));

        // empty string should return 0
        assertEquals("empty string should yield 0", 0, MetaUtils.trimLength(""));

        // string containing only whitespace should return 0 after trim
        assertEquals("whitespace only should yield 0", 0, MetaUtils.trimLength("   \t\n  "));

        // leading and trailing whitespace should be ignored
        assertEquals("leading/trailing whitespace should be ignored", 5, MetaUtils.trimLength("  hello  "));

        // internal whitespace is preserved
        assertEquals("internal whitespace is preserved", 3, MetaUtils.trimLength("a b"));

        // mixed whitespace characters
        assertEquals("mixed whitespace characters", 4, MetaUtils.trimLength("\n\t test \r"));
    }
}
