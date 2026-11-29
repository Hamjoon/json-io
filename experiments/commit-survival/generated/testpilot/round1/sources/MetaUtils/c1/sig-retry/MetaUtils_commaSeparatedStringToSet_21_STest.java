package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link MetaUtils#commaSeparatedStringToSet(String)}.
 */
public class MetaUtils_commaSeparatedStringToSet_21_STest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Normal comma‑separated string with whitespace and empty tokens
        Set<String> result1 = MetaUtils.commaSeparatedStringToSet("a,b, c ,d,, ");
        // The implementation treats an empty token as a distinct element,
        // therefore we expect 5 elements (a, b, c, d, and the empty string).
        assertEquals("Expected 5 distinct elements (including empty string)", 5, result1.size());
        assertTrue("Missing element 'a'", result1.contains("a"));
        assertTrue("Missing element 'b'", result1.contains("b"));
        assertTrue("Missing element 'c'", result1.contains("c"));
        assertTrue("Missing element 'd'", result1.contains("d"));
        assertTrue("Missing empty string element", result1.contains(""));

        // String containing duplicates – duplicates must be eliminated
        Set<String> result2 = MetaUtils.commaSeparatedStringToSet("x,x, y ,x");
        assertEquals("Duplicates should be removed, leaving 2 elements", 2, result2.size());
        assertTrue(result2.contains("x"));
        assertTrue(result2.contains("y"));

        // Empty string – should yield an empty set, not null
        Set<String> result3 = MetaUtils.commaSeparatedStringToSet("");
        assertNotNull("Result should never be null", result3);
        assertTrue("Empty input should produce an empty set", result3.isEmpty());

        // Null input – should also produce an empty set
        Set<String> result4 = MetaUtils.commaSeparatedStringToSet(null);
        assertNotNull("Result should never be null for null input", result4);
        assertTrue("Null input should produce an empty set", result4.isEmpty());
    }
}
