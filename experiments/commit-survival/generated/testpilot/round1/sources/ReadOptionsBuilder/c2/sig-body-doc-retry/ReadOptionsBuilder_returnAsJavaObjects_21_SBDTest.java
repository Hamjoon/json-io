package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptions.ReturnType;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_SBDTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options
        ReadOptions options = builder.returnAsJavaObjects().build();

        // Assert: the returned options must not be null
        assertNotNull("ReadOptions should not be null after building", options);

        // Since ReadOptions does not expose a public getter for the return type,
        // use reflection to verify that the return type was set correctly.
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object actual = returnTypeField.get(options);

        assertEquals("Return type should be set to JAVA_OBJECTS",
                ReturnType.JAVA_OBJECTS,
                actual);
    }
}
