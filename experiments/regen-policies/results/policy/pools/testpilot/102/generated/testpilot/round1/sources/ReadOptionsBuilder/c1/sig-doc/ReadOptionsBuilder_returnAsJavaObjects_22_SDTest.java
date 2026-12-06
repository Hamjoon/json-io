package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the fluent API returns the same builder instance
        ReadOptionsBuilder returnedBuilder = builder.returnAsJavaObjects();
        assertSame("returnAsJavaObjects should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Build the ReadOptions and verify that the return mode is set to JAVA_OBJECTS
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after building", options);
        assertEquals("Return mode must be JAVA_OBJECTS after calling returnAsJavaObjects()",
                ReadOptions.ReturnMode.JAVA_OBJECTS, options.getReturnMode());
    }
}
