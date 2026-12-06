package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code returnAsJsonObjects()} method of {@link ReadOptionsBuilder}.
 * The method should configure the builder so that the resulting {@link ReadOptions}
 * has its {@code returnType} set to {@link ReadOptions.ReturnType#JSON_OBJECTS}.
 */
public class ReadOptionsBuilder_returnAsJsonObjects_21_SBTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.returnAsJsonObjects();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the return type is JSON_OBJECTS
        // The ReadOptions class exposes the configured return type via the
        // {@code returnType()} accessor (not {@code getReturnType()}).
        assertEquals(ReadOptions.ReturnType.JSON_OBJECTS, options.returnType());
    }
}
