package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBTest {

    @Test
    public void testReturnAsNativeJsonObjects() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – invoke the method under test and build the options instance
        ReadOptions options = builder.returnAsNativeJsonObjects().build();

        // Assert – the internal returnType field must be set to JSON_OBJECTS
        assertNotNull("ReadOptions should not be null", options);

        // The field is package‑private in the library, so we reach it via reflection
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object actualReturnType = returnTypeField.get(options);

        // Verify the enum value matches the expected constant
        assertEquals("returnAsNativeJsonObjects() should set returnType to JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS, actualReturnType);
    }
}
