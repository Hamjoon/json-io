package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SBTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.returnAsJavaObjects();

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("returnAsJavaObjects should return the same builder instance", builder, returned);

        // Assert 2: the internal options.returnType is set to JAVA_OBJECTS
        // Use reflection because the fields are package‑private / private.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("Internal options object should not be null", optionsObj);
        assertTrue("Internal options should be of type ReadOptions", optionsObj instanceof ReadOptions);

        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(optionsObj);
        assertNotNull("returnType should be set", returnTypeValue);
        assertEquals("returnAsJavaObjects must set returnType to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS, returnTypeValue);
    }
}
