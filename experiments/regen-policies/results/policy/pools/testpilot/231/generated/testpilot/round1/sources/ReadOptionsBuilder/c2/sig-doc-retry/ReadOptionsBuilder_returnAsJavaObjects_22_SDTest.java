package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Create a fresh builder – by default the flag should be false
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("By default returnAsJavaObjects should be false",
                defaultOptions.returnAsJavaObjects());

        // Enable the flag via the builder method
        ReadOptions javaObjectOptions = builder.returnAsJavaObjects().build();

        // Verify that the flag is now true
        assertTrue("After calling returnAsJavaObjects the flag must be true",
                javaObjectOptions.returnAsJavaObjects());

        // Ensure other related flags remain at their defaults (no side‑effects)
        assertFalse("returnAsJsonObjects should remain false",
                javaObjectOptions.returnAsJsonObjects());
        assertFalse("useMaps should remain false",
                javaObjectOptions.useMaps());
    }
}
