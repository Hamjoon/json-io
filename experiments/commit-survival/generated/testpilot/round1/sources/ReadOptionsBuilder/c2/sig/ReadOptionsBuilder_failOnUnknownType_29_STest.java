package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_29_STest {

    @Test
    public void testFailOnUnknownType() {
        // Verify that enabling the flag results in a ReadOptions with the flag set to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.failOnUnknownType(true);
        ReadOptions optionsTrue = builderTrue.build();
        assertTrue("failOnUnknownType should be true when set to true", optionsTrue.isFailOnUnknownType());

        // Verify that disabling the flag results in a ReadOptions with the flag set to false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.failOnUnknownType(false);
        ReadOptions optionsFalse = builderFalse.build();
        assertFalse("failOnUnknownType should be false when set to false", optionsFalse.isFailOnUnknownType());
    }
}
