package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_length_17_SBDTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals("Length of null should be 0", 0, MetaUtils.length(null));

        // Empty string should also return 0
        assertEquals("Length of empty string should be 0", 0, MetaUtils.length(""));

        // Regular non‑empty string
        String sample = "OpenAI";
        assertEquals("Length of \"" + sample + "\" should be 6", 6, MetaUtils.length(sample));

        // Unicode characters (each surrogate pair counts as two char units in Java)
        String unicode = "😀👍";
        // In Java, each emoji is represented by a surrogate pair, so the length is 4.
        assertEquals("Length of Unicode string should be 4", 4, MetaUtils.length(unicode));
    }
}
