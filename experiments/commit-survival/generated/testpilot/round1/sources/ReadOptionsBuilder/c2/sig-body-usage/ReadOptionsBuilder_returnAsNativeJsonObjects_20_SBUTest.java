package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Build a ReadOptions instance with the native‑JSON‑objects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                                    .returnAsNativeJsonObjects()
                                    .build();

        // Use reflection to read the (package‑private) returnType field
        Object returnType;
        try {
            Field field = options.getClass().getDeclaredField("returnType");
            field.setAccessible(true);
            returnType = field.get(options);
        } catch (Exception e) {
            fail("Failed to access returnType field via reflection: " + e);
            return; // unreachable, but required for compilation
        }

        // Verify that the return type is the expected enum constant
        assertEquals("ReadOptions should be configured to return native JSON objects",
                     ReadOptions.ReturnType.JSON_OBJECTS,
                     returnType);
    }
}
