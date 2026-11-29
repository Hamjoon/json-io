package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_unknownTypeClass_30_SBTest {

    @Test
    public void testUnknownTypeClass() throws Exception {
        // a simple dummy class to use as the unknown type placeholder
        class Dummy {}

        // create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // invoke the method under test and verify it returns the same builder (fluent API)
        ReadOptionsBuilder returned = builder.unknownTypeClass(Dummy.class);
        assertSame("unknownTypeClass should return the same builder instance", builder, returned);

        // build the ReadOptions instance
        ReadOptions options = builder.build();

        // verify that the unknownTypeClass field inside ReadOptions was set correctly
        Field unknownField = options.getClass().getDeclaredField("unknownTypeClass");
        unknownField.setAccessible(true);
        Object stored = unknownField.get(options);
        assertEquals("unknownTypeClass should be stored in the built ReadOptions", Dummy.class, stored);

        // also verify that passing null clears the value
        builder.unknownTypeClass(null);
        ReadOptions clearedOptions = builder.build();
        Field clearedField = clearedOptions.getClass().getDeclaredField("unknownTypeClass");
        clearedField.setAccessible(true);
        assertNull("unknownTypeClass should be null after setting null", clearedField.get(clearedOptions));
    }
}
