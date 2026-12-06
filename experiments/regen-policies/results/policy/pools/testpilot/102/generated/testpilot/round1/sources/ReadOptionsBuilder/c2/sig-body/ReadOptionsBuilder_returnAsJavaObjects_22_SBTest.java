package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SBTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: call the method under test
        ReadOptionsBuilder returned = builder.returnAsJavaObjects();

        // Assert: the builder should be returned for method‑chaining
        assertSame("returnAsJavaObjects should return the same builder instance", builder, returned);

        // Build the options object to inspect its internal state
        ReadOptions options = builder.build();
        assertNotNull("Built ReadOptions should not be null", options);

        // The return type field is package‑private; use reflection to verify its value
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object actualReturnType = returnTypeField.get(options);

        // Verify that the return type has been set to JAVA_OBJECTS
        assertEquals("Calling returnAsJavaObjects must set returnType to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS, actualReturnType);
    }
}
