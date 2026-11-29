package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SBTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Access the private field "prettyPrint" in WriteOptions via reflection
        Field prettyPrintField = WriteOptions.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);

        // default (no call) – should be false
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions defaultOpts = builder.build();
        assertEquals(Boolean.FALSE, prettyPrintField.get(defaultOpts));

        // set to true and verify
        builder.prettyPrint(true);
        WriteOptions trueOpts = builder.build();
        assertEquals(Boolean.TRUE, prettyPrintField.get(trueOpts));

        // set back to false and verify again
        builder.prettyPrint(false);
        WriteOptions falseOpts = builder.build();
        assertEquals(Boolean.FALSE, prettyPrintField.get(falseOpts));
    }
}
