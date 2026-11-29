package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SDUTest {

    @Test
    public void testFailOnUnknownType() {
        // Verify that enabling the flag results in a ReadOptions with the flag set to true
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();
        assertTrue("failOnUnknownType should be true when set to true", optsTrue.isFailOnUnknownType());

        // Verify that disabling the flag results in a ReadOptions with the flag set to false
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();
        assertFalse("failOnUnknownType should be false when set to false", optsFalse.isFailOnUnknownType());
    }
}
