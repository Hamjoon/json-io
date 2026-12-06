package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SDUTest {

    @Test
    public void testPrettyPrint() {
        // prettyPrint set to true
        WriteOptions optsTrue = new WriteOptionsBuilder()
                                    .prettyPrint(true)
                                    .build();
        assertTrue("prettyPrint should be true when set to true", optsTrue.isPrettyPrint());

        // prettyPrint set to false
        WriteOptions optsFalse = new WriteOptionsBuilder()
                                    .prettyPrint(false)
                                    .build();
        assertFalse("prettyPrint should be false when set to false", optsFalse.isPrettyPrint());

        // chaining: later call overrides earlier call
        WriteOptions optsChain = new WriteOptionsBuilder()
                                    .prettyPrint(true)
                                    .prettyPrint(false)
                                    .build();
        assertFalse("The last prettyPrint call should win (false)", optsChain.isPrettyPrint());
    }
}
