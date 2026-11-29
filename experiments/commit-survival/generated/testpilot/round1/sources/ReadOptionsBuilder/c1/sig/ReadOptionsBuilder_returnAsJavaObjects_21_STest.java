package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_STest {

    @Test
    public void testReturnAsJavaObjects() {
        // Create a fresh builder – by default the flag should be false
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("By default returnAsJavaObjects should be false", defaultOptions.isReturnAsJavaObjects());

        // Enable the flag via the builder method and build again
        ReadOptions javaObjectOptions = builder.returnAsJavaObjects().build();

        // Verify that the flag is now true
        assertTrue("returnAsJavaObjects() should set the flag to true", javaObjectOptions.isReturnAsJavaObjects());

        // Ensure that calling the method again does not toggle the flag back to false
        ReadOptions stillJavaObjectOptions = builder.returnAsJavaObjects().build();
        assertTrue("Subsequent calls to returnAsJavaObjects() must keep the flag true", stillJavaObjectOptions.isReturnAsJavaObjects());
    }
}
