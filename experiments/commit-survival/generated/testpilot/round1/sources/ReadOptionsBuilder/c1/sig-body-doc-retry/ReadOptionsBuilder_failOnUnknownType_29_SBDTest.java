package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_29_SBDTest {

    @Test
    public void testFailOnUnknownType() {
        // Create a builder and enable the fail‑on‑unknown‑type flag
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.failOnUnknownType(true);
        ReadOptions optsTrue = builder.build();

        // The flag should be true
        assertTrue("failOnUnknownType should be true after setting true", optsTrue.isFailOnUnknownType());

        // Disable the flag
        builder.failOnUnknownType(false);
        ReadOptions optsFalse = builder.build();

        // The flag should be false
        assertFalse("failOnUnknownType should be false after setting false", optsFalse.isFailOnUnknownType());
    }
}
