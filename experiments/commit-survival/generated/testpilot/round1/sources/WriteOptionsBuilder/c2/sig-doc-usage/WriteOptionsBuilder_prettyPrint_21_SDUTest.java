package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SDUTest {

    @Test
    public void testPrettyPrint() {
        // true should be reflected in the built WriteOptions
        WriteOptions trueOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue("prettyPrint(true) should enable pretty printing", trueOptions.isPrettyPrint());

        // false should be reflected in the built WriteOptions
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse("prettyPrint(false) should disable pretty printing", falseOptions.isPrettyPrint());

        // chaining: the last call wins
        WriteOptions chainedOptions = new WriteOptionsBuilder()
                .prettyPrint(true)   // enable
                .prettyPrint(false)  // disable again
                .build();
        assertFalse("The last prettyPrint call should determine the final setting", chainedOptions.isPrettyPrint());
    }
}
