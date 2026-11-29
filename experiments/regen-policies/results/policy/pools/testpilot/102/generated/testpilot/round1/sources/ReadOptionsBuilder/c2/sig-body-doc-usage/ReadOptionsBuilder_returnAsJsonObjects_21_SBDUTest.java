package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build a ReadOptions instance with the JSON_OBJECTS return type enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the internal returnType field was set to JSON_OBJECTS
        try {
            Field returnTypeField = options.getClass().getDeclaredField("returnType");
            returnTypeField.setAccessible(true);
            Object actual = returnTypeField.get(options);
            assertEquals("Return type should be JSON_OBJECTS",
                    ReadOptions.ReturnType.JSON_OBJECTS, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access returnType field on ReadOptions: " + e);
        }
    }
}
