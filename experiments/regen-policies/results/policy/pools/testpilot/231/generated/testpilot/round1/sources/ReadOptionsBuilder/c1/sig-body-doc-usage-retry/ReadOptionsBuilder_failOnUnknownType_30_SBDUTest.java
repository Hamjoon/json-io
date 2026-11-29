package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_SBDUTest {

    @Test
    public void testFailOnUnknownType() {
        // Verify that enabling the flag results in a ReadOptions with failOnUnknownType == true
        ReadOptions optsEnabled = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();
        assertTrue("failOnUnknownType should be true when set to true", optsEnabled.isFailOnUnknownType());

        // Verify that disabling the flag results in a ReadOptions with failOnUnknownType == false
        ReadOptions optsDisabled = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();
        assertFalse("failOnUnknownType should be false when set to false", optsDisabled.isFailOnUnknownType());
    }
}
