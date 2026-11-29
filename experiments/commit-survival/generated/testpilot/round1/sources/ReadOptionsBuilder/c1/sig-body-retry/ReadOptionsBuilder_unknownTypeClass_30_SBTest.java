package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_30_SBTest {

    @Test
    public void testUnknownTypeClass() {
        // a simple dummy class to use as the unknown type placeholder
        class Dummy {}

        // create a new builder and set the unknown type class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.unknownTypeClass(Dummy.class);

        // the method should be fluent – it must return the same builder instance
        assertSame("unknownTypeClass should return the same builder for chaining", builder, returned);

        // build the options and verify that the unknownTypeClass field was set correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        // use the public accessor provided by ReadOptions
        assertSame("unknownTypeClass should be set to Dummy.class", Dummy.class, options.getUnknownTypeClass());
    }
}
