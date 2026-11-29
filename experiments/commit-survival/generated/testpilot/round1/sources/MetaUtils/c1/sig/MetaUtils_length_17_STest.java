package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_length_17_STest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals("Null string should have length 0", 0, MetaUtils.length(null));

        // Empty string
        assertEquals("Empty string should have length 0", 0, MetaUtils.length(""));

        // Regular ASCII string
        assertEquals("String \"abc\" should have length 3", 3, MetaUtils.length("abc"));

        // String with spaces and punctuation
        assertEquals("String \"Hello, World!\" should have length 13", 13, MetaUtils.length("Hello, World!"));

        // Unicode characters – emoji is represented by a surrogate pair, length should be 2
        assertEquals("Emoji \"😀\" should have length 2 (UTF‑16 code units)", 2, MetaUtils.length("😀"));

        // String containing a mix of BMP and supplementary characters
        String mixed = "A😀B"; // 'A' (1) + emoji (2) + 'B' (1) = 4 code units
        assertEquals("Mixed string \"A😀B\" should have length 4", 4, MetaUtils.length(mixed));
    }
}
