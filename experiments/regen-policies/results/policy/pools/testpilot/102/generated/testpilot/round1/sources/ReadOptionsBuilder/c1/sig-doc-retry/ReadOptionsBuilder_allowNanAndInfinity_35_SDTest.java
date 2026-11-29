package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // ----- true case -------------------------------------------------------
        ReadOptions optionsTrue = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();

        // Use the public accessor instead of reflection
        assertTrue("allowNanAndInfinity should be true when set to true",
                optionsTrue.isAllowNanAndInfinity());

        // ----- false case ------------------------------------------------------
        ReadOptions optionsFalse = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();

        assertFalse("allowNanAndInfinity should be false when set to false",
                optionsFalse.isAllowNanAndInfinity());
    }
}
