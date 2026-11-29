package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SBDUTest {

    @Test
    public void testFailOnUnknownType() {
        // Test that enabling failOnUnknownType results in a ReadOptions with the flag set to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true);
        ReadOptions optsTrue = builderTrue.build();
        assertNotNull("ReadOptions should not be null", optsTrue);
        assertTrue("failOnUnknownType should be true when set to true", optsTrue.isFailOnUnknownType());

        // Test that disabling failOnUnknownType results in a ReadOptions with the flag set to false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false);
        ReadOptions optsFalse = builderFalse.build();
        assertNotNull("ReadOptions should not be null", optsFalse);
        assertFalse("failOnUnknownType should be false when set to false", optsFalse.isFailOnUnknownType());
    }
}
