package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SBDTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a builder and configure it to return Java objects
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJavaObjects();

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal returnType field must be set to JAVA_OBJECTS
        // Use reflection because the field may be package‑private or have no public accessor.
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(options);

        // The enum constant we expect
        Object expected = ReadOptions.ReturnType.JAVA_OBJECTS;

        assertEquals("ReadOptions should be configured to return Java objects",
                expected, returnTypeValue);
    }
}
