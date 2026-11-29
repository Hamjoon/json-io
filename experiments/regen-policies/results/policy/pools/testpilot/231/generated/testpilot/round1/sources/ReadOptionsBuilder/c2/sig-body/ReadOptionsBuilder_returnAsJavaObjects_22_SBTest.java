package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SBTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returnedBuilder = builder.returnAsJavaObjects();

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("returnAsJavaObjects should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions and verify the return type is set correctly
        ReadOptions options = builder.build();
        assertEquals("Return type should be JAVA_OBJECTS after calling returnAsJavaObjects()",
                ReadOptions.ReturnType.JAVA_OBJECTS, options.getReturnType());
    }
}
