package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBDTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Arrange: create a builder and configure it to return native JSON objects
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.returnAsNativeJsonObjects().build();

        // Act & Assert: verify that the internal returnType is set to JSON_OBJECTS
        try {
            Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
            returnTypeField.setAccessible(true);
            Object actual = returnTypeField.get(options);
            assertEquals("Return type should be JSON_OBJECTS when returnAsNativeJsonObjects() is used",
                    ReadOptions.ReturnType.JSON_OBJECTS, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access returnType field via reflection: " + e);
        }
    }
}
