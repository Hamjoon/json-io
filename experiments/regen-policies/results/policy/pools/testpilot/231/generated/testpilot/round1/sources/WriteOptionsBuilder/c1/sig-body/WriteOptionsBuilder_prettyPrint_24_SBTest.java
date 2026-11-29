package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SBTest {

    @Test
    public void testPrettyPrint() {
        // obtain an accessor for the private field "prettyPrint" in WriteOptions
        Accessor accessor = AccessorFactory.getInstance()
                                            .createAccessor(WriteOptions.class, "prettyPrint");

        // default (no call) – should be false
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions defaultOpts = builder.getOptions();
        assertEquals(Boolean.FALSE, accessor.get(defaultOpts));

        // set to true and verify
        builder.prettyPrint(true);
        WriteOptions trueOpts = builder.getOptions();
        assertEquals(Boolean.TRUE, accessor.get(trueOpts));

        // set back to false and verify again
        builder.prettyPrint(false);
        WriteOptions falseOpts = builder.getOptions();
        assertEquals(Boolean.FALSE, accessor.get(falseOpts));
    }
}
