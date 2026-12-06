package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // Verify fluent return value
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(true);
        assertSame("allowNanAndInfinity should return the same builder instance for chaining", builder, returned);

        // Verify that the flag is correctly set when true
        ReadOptions optsTrue = builder.build();
        assertTrue("ReadOptions should have allowNanAndInfinity == true after setting true",
                optsTrue.isAllowNanAndInfinity());

        // Verify that the flag is correctly set when false
        ReadOptionsBuilder builder2 = new ReadOptionsBuilder();
        builder2.allowNanAndInfinity(false);
        ReadOptions optsFalse = builder2.build();
        assertFalse("ReadOptions should have allowNanAndInfinity == false after setting false",
                optsFalse.isAllowNanAndInfinity());
    }
}
