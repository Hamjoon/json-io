package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_29_STest {

    @Test
    public void testFailOnUnknownType() {
        // When the flag is set to true the built ReadOptions must report true
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();
        assertTrue("failOnUnknownType(true) should result in true flag", optsTrue.isFailOnUnknownType());

        // When the flag is set to false the built ReadOptions must report false
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();
        assertFalse("failOnUnknownType(false) should result in false flag", optsFalse.isFailOnUnknownType());
    }
}
