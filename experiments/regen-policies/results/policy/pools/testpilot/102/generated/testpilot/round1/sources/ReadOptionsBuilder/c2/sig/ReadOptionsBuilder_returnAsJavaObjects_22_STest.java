package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_STest {

    @Test
    public void testReturnAsJavaObjects() {
        // Verify the default behaviour (should be false)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default, returnAsJavaObjects should be false", defaultOptions.isReturnAsJavaObjects());

        // Enable the flag via the builder
        ReadOptions javaObjectOptions = new ReadOptionsBuilder()
                                            .returnAsJavaObjects()
                                            .build();

        // Verify that the flag is now true
        assertTrue("After calling returnAsJavaObjects(), the flag should be true",
                   javaObjectOptions.isReturnAsJavaObjects());
    }
}
