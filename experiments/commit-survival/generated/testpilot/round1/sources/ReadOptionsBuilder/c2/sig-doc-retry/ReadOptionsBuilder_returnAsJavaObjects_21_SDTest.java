package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_SDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act & Assert: by default the flag should be false
        ReadOptions defaultOptions = builder.build();
        // The ReadOptions class exposes the flag via the method
        // isReturnAsJavaObjectsEnabled() (the actual getter name in the library).
        assertFalse("Default should not return as Java objects",
                defaultOptions.isReturnAsJavaObjectsEnabled());

        // Act: enable the returnAsJavaObjects mode
        ReadOptions javaObjectOptions = builder.returnAsJavaObjects().build();

        // Assert: the flag is now true
        assertTrue("returnAsJavaObjects() should set the flag to true",
                javaObjectOptions.isReturnAsJavaObjectsEnabled());
    }
}
