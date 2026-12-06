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
        assertFalse("Default should not return as Java objects", defaultOptions.isReturnAsJavaObjects());

        // Act: enable the returnAsJavaObjects mode
        ReadOptions javaObjectOptions = builder.returnAsJavaObjects().build();

        // Assert: the flag is now true
        assertTrue("returnAsJavaObjects() should set the flag to true", javaObjectOptions.isReturnAsJavaObjects());
    }
}
