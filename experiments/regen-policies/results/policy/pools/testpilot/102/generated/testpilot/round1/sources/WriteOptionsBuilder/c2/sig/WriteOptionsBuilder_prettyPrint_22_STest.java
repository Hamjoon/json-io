package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_STest {

    @Test
    public void testPrettyPrint() {
        // true case
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder()
                                                             .prettyPrint(true);
        WriteOptions optsTrue = builderTrue.build();
        assertTrue("prettyPrint should be true when set to true", optsTrue.isPrettyPrint());

        // false case
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder()
                                                              .prettyPrint(false);
        WriteOptions optsFalse = builderFalse.build();
        assertFalse("prettyPrint should be false when set to false", optsFalse.isPrettyPrint());
    }
}
