package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SBTest {

    @Test
    public void testAllowNanAndInfinity() {
        // When the flag is set to true the built ReadOptions must report true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.allowNanAndInfinity(true).build();
        assertTrue("allowNanAndInfinity(true) should result in options.allowNanAndInfinity == true",
                optionsTrue.isAllowNanAndInfinity());

        // When the flag is set to false the built ReadOptions must report false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.allowNanAndInfinity(false).build();
        assertFalse("allowNanAndInfinity(false) should result in options.allowNanAndInfinity == false",
                optionsFalse.isAllowNanAndInfinity());
    }
}
