package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_STest {

    @Test
    public void testPrettyPrint() {
        // Verify the default (no explicit call) is false
        WriteOptions defaultOptions = WriteOptionsBuilder.builder().build();
        assertFalse("Default prettyPrint should be false", defaultOptions.isPrettyPrint());

        // Explicitly enable pretty printing
        WriteOptions prettyTrue = WriteOptionsBuilder.builder()
                                                    .prettyPrint(true)
                                                    .build();
        assertTrue("prettyPrint(true) should enable pretty printing", prettyTrue.isPrettyPrint());

        // Explicitly disable pretty printing
        WriteOptions prettyFalse = WriteOptionsBuilder.builder()
                                                     .prettyPrint(false)
                                                     .build();
        assertFalse("prettyPrint(false) should disable pretty printing", prettyFalse.isPrettyPrint());
    }
}
