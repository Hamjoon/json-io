package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#returnAsJavaObjects()} correctly sets the
 * {@link ReadOptions.ReturnType} to {@code JAVA_OBJECTS}.
 */
public class ReadOptionsBuilder_returnAsJavaObjects_22_SBDTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – invoke the method under test and build the options object
        ReadOptions options = builder.returnAsJavaObjects().build();

        // Assert – the internal returnType field must be JAVA_OBJECTS
        // (ReadOptions does not expose a public getter, so we use reflection)
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object actual = returnTypeField.get(options);

        assertEquals("returnAsJavaObjects() should set ReturnType to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS, actual);
    }
}
