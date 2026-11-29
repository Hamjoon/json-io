package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // prettyPrint(true) should produce a WriteOptions with prettyPrint == true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                                        .prettyPrint(true)
                                        .build();
        assertTrue("prettyPrint should be true when set to true", optionsTrue.isPrettyPrint());

        // prettyPrint(false) should produce a WriteOptions with prettyPrint == false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                                         .prettyPrint(false)
                                         .build();
        assertFalse("prettyPrint should be false when set to false", optionsFalse.isPrettyPrint());
    }
}
