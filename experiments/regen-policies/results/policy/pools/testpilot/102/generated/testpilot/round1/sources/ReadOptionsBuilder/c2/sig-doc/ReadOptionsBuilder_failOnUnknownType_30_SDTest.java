package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SDTest {

    @Test
    public void testFailOnUnknownType() {
        // Verify that enabling the flag results in a ReadOptions instance that reports it as enabled
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.failOnUnknownType(true);
        ReadOptions optsTrue = builderTrue.build();
        assertTrue("failOnUnknownType should be true when set to true", optsTrue.isFailOnUnknownType());

        // Verify that disabling the flag results in a ReadOptions instance that reports it as disabled
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.failOnUnknownType(false);
        ReadOptions optsFalse = builderFalse.build();
        assertFalse("failOnUnknownType should be false when set to false", optsFalse.isFailOnUnknownType());
    }
}
