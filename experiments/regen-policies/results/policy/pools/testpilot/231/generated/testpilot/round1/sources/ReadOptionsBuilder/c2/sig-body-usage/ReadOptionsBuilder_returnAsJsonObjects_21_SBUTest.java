package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // The ReadOptions class does not expose the return type via a public getter,
        // so we use reflection to verify the internal state.
        java.lang.reflect.Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(options);

        // The expected enum constant is ReadOptions.ReturnType.JSON_OBJECTS
        java.lang.reflect.Field jsonObjectsField = ReadOptions.ReturnType.class.getDeclaredField("JSON_OBJECTS");
        jsonObjectsField.setAccessible(true);
        Object expected = jsonObjectsField.get(null);

        assertEquals("ReadOptions should be configured to return JSON objects",
                expected, returnTypeValue);
    }
}
