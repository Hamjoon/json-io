package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_34_SBDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Verify that enabling the flag results in a ReadOptions instance with the flag set to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.allowNanAndInfinity(true).build();
        assertTrue("allowNanAndInfinity should be true when set to true", optionsTrue.isAllowNanAndInfinity());

        // Verify that disabling the flag results in a ReadOptions instance with the flag set to false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.allowNanAndInfinity(false).build();
        assertFalse("allowNanAndInfinity should be false when set to false", optionsFalse.isAllowNanAndInfinity());

        // Verify that the builder returns itself for method‑chaining
        ReadOptionsBuilder sameBuilder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = sameBuilder.allowNanAndInfinity(true);
        assertSame("allowNanAndInfinity should return the same builder instance for chaining", sameBuilder, returned);
    }
}
