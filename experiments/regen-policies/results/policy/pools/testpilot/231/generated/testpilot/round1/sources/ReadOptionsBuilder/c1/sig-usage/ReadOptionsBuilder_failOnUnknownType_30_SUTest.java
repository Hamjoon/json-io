package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SUTest {

    @Test
    public void testFailOnUnknownType() {
        // When failOnUnknownType is set to true, the built ReadOptions should reflect that.
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();
        assertTrue("ReadOptions should have failOnUnknownType == true", optsTrue.isFailOnUnknownType());

        // When failOnUnknownType is set to false, the built ReadOptions should reflect that.
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();
        assertFalse("ReadOptions should have failOnUnknownType == false", optsFalse.isFailOnUnknownType());
    }
}
