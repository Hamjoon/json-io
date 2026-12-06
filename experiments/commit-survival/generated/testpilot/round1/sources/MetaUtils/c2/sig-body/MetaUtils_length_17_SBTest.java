package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_length_17_SBTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals("Length of null should be 0", 0, MetaUtils.length(null));

        // Empty string should return 0
        assertEquals("Length of empty string should be 0", 0, MetaUtils.length(""));

        // Regular ASCII string
        assertEquals("Length of \"abc\" should be 3", 3, MetaUtils.length("abc"));

        // String with whitespace
        assertEquals("Length of \" a b \" should be 5", 5, MetaUtils.length(" a b "));

        // Unicode character outside BMP (surrogate pair) counts as 2 code units
        String surrogate = "😀"; // U+1F600 GRINNING FACE
        assertEquals("Length of surrogate pair should be 2", 2, MetaUtils.length(surrogate));

        // Longer string
        String longStr = "The quick brown fox jumps over the lazy dog";
        assertEquals("Length of pangram should match String.length()", longStr.length(),
                MetaUtils.length(longStr));
    }
}
