package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SDUTest {

    @Test
    public void testPrettyPrint() {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint should be true when set to true", optionsTrue.isPrettyPrint());

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint should be false when set to false", optionsFalse.isPrettyPrint());

        // overriding previous value
        WriteOptions optionsOverride = new WriteOptionsBuilder()
                .prettyPrint(true)   // first set to true
                .prettyPrint(false)  // then override to false
                .build();
        assertFalse("prettyPrint should reflect the last call (false)", optionsOverride.isPrettyPrint());
    }
}
