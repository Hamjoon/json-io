package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

public class MetaUtils_commaSeparatedStringToSet_21_SBTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Basic comma‑separated values with surrounding whitespace
        Set<String> basic = MetaUtils.commaSeparatedStringToSet(" a, b ,c ");
        assertEquals("Expected three distinct trimmed elements", 3, basic.size());
        assertTrue("Missing element 'a'", basic.contains("a"));
        assertTrue("Missing element 'b'", basic.contains("b"));
        assertTrue("Missing element 'c'", basic.contains("c"));

        // Duplicate entries should be collapsed into a single set element
        Set<String> duplicates = MetaUtils.commaSeparatedStringToSet("x, x, y");
        assertEquals("Duplicates should be removed", 2, duplicates.size());
        assertTrue("Missing element 'x'", duplicates.contains("x"));
        assertTrue("Missing element 'y'", duplicates.contains("y"));

        // Empty tokens (after trimming) become empty strings in the set
        Set<String> empties = MetaUtils.commaSeparatedStringToSet(" , , ");
        assertEquals("Only one empty string should be present", 1, empties.size());
        assertTrue("Empty string token missing", empties.contains(""));
    }
}
