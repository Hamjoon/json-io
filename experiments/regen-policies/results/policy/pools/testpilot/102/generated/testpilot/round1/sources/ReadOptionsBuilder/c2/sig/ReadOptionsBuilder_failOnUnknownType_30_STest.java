package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_STest {

    @Test
    public void testFailOnUnknownType() {
        // Verify that enabling the flag results in a ReadOptions instance that reports true
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.failOnUnknownType(true);
        ReadOptions opts = builder.build();
        assertTrue("failOnUnknownType should be true when set to true", opts.isFailOnUnknownType());

        // Verify that disabling the flag results in a ReadOptions instance that reports false
        builder = new ReadOptionsBuilder();
        builder.failOnUnknownType(false);
        opts = builder.build();
        assertFalse("failOnUnknownType should be false when set to false", opts.isFailOnUnknownType());
    }
}
