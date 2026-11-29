package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptions.ReturnType;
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
        // Use reflection only to obtain the private 'options' field; the actual value is read via the public getter.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("Internal options object should not be null", optionsObj);
        assertTrue("Internal options should be of type ReadOptions", optionsObj instanceof ReadOptions);

        ReadOptions options = (ReadOptions) optionsObj;
        ReturnType actualReturnType = options.getReturnType();
        assertNotNull("returnType should be set", actualReturnType);
        assertEquals("returnAsJavaObjects must set returnType to JAVA_OBJECTS",
                ReturnType.JAVA_OBJECTS, actualReturnType);
    }
}
