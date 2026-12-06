package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_SBTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify the default return type is NOT JAVA_OBJECTS (sanity check)
        ReadOptions defaultOptions = builder.build();
        assertNotEquals(ReadOptions.ReturnType.JAVA_OBJECTS, defaultOptions.getReturnType());

        // Call the method under test and capture the returned builder (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.returnAsJavaObjects();

        // The method should return the same builder instance for chaining
        assertSame("returnAsJavaObjects should return the same builder instance", builder, returnedBuilder);

        // Build the options and verify the return type has been set correctly
        ReadOptions options = builder.build();
        assertEquals("Return type should be set to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS,
                options.getReturnType());
    }
}
