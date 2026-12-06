package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_length_17_SDTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals("Length of null should be 0", 0, MetaUtils.length(null));

        // Empty string should return 0
        assertEquals("Length of empty string should be 0", 0, MetaUtils.length(""));

        // Regular non‑empty string
        String regular = "Hello, world!";
        assertEquals("Length should match String.length()", regular.length(), MetaUtils.length(regular));

        // String containing Unicode surrogate pairs
        String unicode = "😀👍"; // two emoji, each represented by a surrogate pair (length 4)
        assertEquals("Unicode string length should equal Java's length()", unicode.length(), MetaUtils.length(unicode));
    }
}
