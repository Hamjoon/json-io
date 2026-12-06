package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.returnAsJsonObjects();

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("returnAsJsonObjects should return the same builder instance", builder, returned);

        // Assert 2: the internal options have the correct return type
        // The builder holds a private field named "options" of type ReadOptions.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", optionsObj);
        assertTrue("The internal options object should be of type ReadOptions", optionsObj instanceof ReadOptions);

        // The ReadOptions class has a field named "returnType" of enum type ReadOptions.ReturnType.
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(optionsObj);
        assertNotNull("The returnType field should not be null", returnTypeValue);
        assertEquals("returnAsJsonObjects should set returnType to JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS, returnTypeValue);
    }
}
