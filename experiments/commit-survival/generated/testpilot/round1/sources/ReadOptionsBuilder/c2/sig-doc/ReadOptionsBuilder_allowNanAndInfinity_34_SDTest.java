package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_34_SDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // When the flag is set to true the built ReadOptions must report true
        ReadOptions optionsTrue = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue("allowNanAndInfinity(true) should result in true in ReadOptions",
                optionsTrue.isAllowNanAndInfinity());

        // When the flag is set to false the built ReadOptions must report false
        ReadOptions optionsFalse = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse("allowNanAndInfinity(false) should result in false in ReadOptions",
                optionsFalse.isAllowNanAndInfinity());
    }
}
