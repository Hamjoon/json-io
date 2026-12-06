package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SUTest {

    @Test
    public void testPrettyPrint() {
        // When prettyPrint is set to true the built WriteOptions must reflect that.
        WriteOptions optsTrue = new WriteOptionsBuilder()
                                    .prettyPrint(true)
                                    .build();
        assertTrue("prettyPrint(true) should enable pretty printing", optsTrue.isPrettyPrint());

        // When prettyPrint is not set (or set to false) the default must be false.
        WriteOptions optsDefault = new WriteOptionsBuilder()
                                      .build();
        assertFalse("Default prettyPrint should be false", optsDefault.isPrettyPrint());

        WriteOptions optsFalse = new WriteOptionsBuilder()
                                    .prettyPrint(false)
                                    .build();
        assertFalse("prettyPrint(false) should disable pretty printing", optsFalse.isPrettyPrint());
    }
}
