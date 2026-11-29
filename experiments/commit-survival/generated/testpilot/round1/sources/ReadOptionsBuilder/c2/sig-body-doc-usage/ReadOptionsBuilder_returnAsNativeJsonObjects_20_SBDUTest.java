package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBDUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Build a ReadOptions instance with the native‑JSON‑objects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects()
                .build();

        // The returned object must not be null
        assertNotNull("ReadOptions should not be null", options);

        // Verify that the internal returnType field is set to JSON_OBJECTS.
        // The field is package‑private in the library, so we use reflection to read it.
        try {
            java.lang.reflect.Field returnTypeField = options.getClass().getDeclaredField("returnType");
            returnTypeField.setAccessible(true);
            Object actual = returnTypeField.get(options);
            assertEquals("Return type should be JSON_OBJECTS",
                    ReadOptions.ReturnType.JSON_OBJECTS, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access returnType field: " + e);
        }
    }
}
