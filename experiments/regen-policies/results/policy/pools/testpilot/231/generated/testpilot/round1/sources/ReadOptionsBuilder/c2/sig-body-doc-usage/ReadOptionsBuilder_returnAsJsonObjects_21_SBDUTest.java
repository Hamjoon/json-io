package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link ReadOptionsBuilder#returnAsJsonObjects()} correctly configures the
 * {@link ReadOptions} instance to use {@link ReadOptions.ReturnType#JSON_OBJECTS}.
 */
public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Build a ReadOptions instance with the JSON_OBJECTS return type enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the return type is set to JSON_OBJECTS
        assertEquals("Return type should be JSON_OBJECTS after calling returnAsJsonObjects()",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType());
    }
}
