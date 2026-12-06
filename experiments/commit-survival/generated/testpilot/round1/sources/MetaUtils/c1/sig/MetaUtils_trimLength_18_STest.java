package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_trimLength_18_STest {

    @Test
    public void testTrimLength() {
        // No surrounding whitespace – length unchanged
        assertEquals(5, MetaUtils.trimLength("Hello"));

        // Leading and trailing whitespace should be ignored
        assertEquals(5, MetaUtils.trimLength("  Hello  "));

        // String consisting only of whitespace – trimmed length is zero
        assertEquals(0, MetaUtils.trimLength("   "));

        // Empty string – trimmed length is zero
        assertEquals(0, MetaUtils.trimLength(""));

        // Null input – method should safely return zero (no NPE)
        assertEquals(0, MetaUtils.trimLength(null));

        // Mixed whitespace characters (tab, newline) around content
        assertEquals(3, MetaUtils.trimLength("\tabc\n"));
    }
}
