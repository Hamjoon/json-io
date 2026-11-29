package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_STest {

    @Test
    public void testPrettyPrint() {
        // prettyPrint set to true
        WriteOptions optionsTrue = WriteOptionsBuilder.builder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint should be true when set to true", optionsTrue.isPrettyPrint());

        // prettyPrint set to false
        WriteOptions optionsFalse = WriteOptionsBuilder.builder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint should be false when set to false", optionsFalse.isPrettyPrint());
    }
}
