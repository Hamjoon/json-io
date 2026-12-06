package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_STest {

    @Test
    public void testReturnAsJavaObjects() {
        // Create a fresh builder – by default the flag should be false
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("By default returnAsJavaObjects should be false",
                defaultOptions.returnAsJavaObjects());

        // Enable the flag via the builder method and build the options
        ReadOptions javaObjectOptions = builder.returnAsJavaObjects().build();

        // Verify that the flag is now true
        assertTrue("returnAsJavaObjects should be true after invoking the method",
                javaObjectOptions.returnAsJavaObjects());

        // The complementary flag (return as JSON nodes) should remain false
        assertFalse("returnAsJsonNodes should remain false when returnAsJavaObjects is true",
                javaObjectOptions.returnAsJsonNodes());
    }
}
