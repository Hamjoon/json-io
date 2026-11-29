package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_STest {

    @Test
    public void testPrettyPrint() {
        // When prettyPrint is set to true the built WriteOptions must reflect that
        WriteOptions optsTrue = new WriteOptionsBuilder()
                                    .prettyPrint(true)
                                    .build();
        assertTrue("prettyPrint(true) should enable pretty printing", optsTrue.isPrettyPrint());

        // When prettyPrint is set to false the built WriteOptions must reflect that
        WriteOptions optsFalse = new WriteOptionsBuilder()
                                    .prettyPrint(false)
                                    .build();
        assertFalse("prettyPrint(false) should disable pretty printing", optsFalse.isPrettyPrint());
    }
}
