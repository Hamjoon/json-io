package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SDTest {

    @Test
    public void testFailOnUnknownType() {
        // When the flag is set to true the built options should reflect that
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();
        assertTrue("failOnUnknownType should be true when set to true", optsTrue.isFailOnUnknownType());

        // When the flag is set to false the built options should reflect that
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();
        assertFalse("failOnUnknownType should be false when set to false", optsFalse.isFailOnUnknownType());
    }
}
