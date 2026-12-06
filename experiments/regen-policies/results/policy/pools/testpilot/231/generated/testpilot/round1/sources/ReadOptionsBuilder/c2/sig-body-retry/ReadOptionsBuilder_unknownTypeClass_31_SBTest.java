package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SBTest {

    @Test
    public void testUnknownTypeClass() {
        // a simple dummy class to use as the unknown type placeholder
        class Dummy {}

        // build the options with the unknown type class set to Dummy.class
        ReadOptions options = new ReadOptionsBuilder()
                .unknownTypeClass(Dummy.class)
                .build();

        // verify that the builder correctly stored the class
        assertEquals("The unknownTypeClass should be set to Dummy.class",
                Dummy.class, options.unknownTypeClass());
    }
}
