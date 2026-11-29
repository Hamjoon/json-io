package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_SBDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options instance
        builder.returnAsJavaObjects();
        ReadOptions options = builder.build();

        // Assert: the built options should not be null
        assertNotNull("The built options should not be null", options);

        // Assert: the return type should be the enum constant JAVA_OBJECTS
        assertEquals("returnAsJavaObjects() should set returnType to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS,
                options.getReturnType());
    }
}
