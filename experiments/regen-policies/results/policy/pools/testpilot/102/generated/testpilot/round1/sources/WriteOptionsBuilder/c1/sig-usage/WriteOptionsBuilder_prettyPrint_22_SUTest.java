package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_SUTest {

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
    }
}
