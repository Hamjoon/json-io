package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_trimLength_18_SDTest {

    @Test
    public void testTrimLength() {
        // null input should return 0
        assertEquals(0, MetaUtils.trimLength(null));

        // empty string and whitespace‑only strings should return 0
        assertEquals(0, MetaUtils.trimLength(""));
        assertEquals(0, MetaUtils.trimLength("   "));
        assertEquals(0, MetaUtils.trimLength("\t\n\r"));

        // normal strings with leading/trailing whitespace
        assertEquals(5, MetaUtils.trimLength("  hello  "));
        assertEquals(11, MetaUtils.trimLength("\tHello World\n"));

        // internal whitespace must be counted
        assertEquals(3, MetaUtils.trimLength(" a b "));
        assertEquals(5, MetaUtils.trimLength("  a b c  "));
    }
}
