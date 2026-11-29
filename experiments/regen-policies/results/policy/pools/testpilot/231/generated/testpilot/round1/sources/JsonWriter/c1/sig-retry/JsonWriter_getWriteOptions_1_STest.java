package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonWriter#getWriteOptions()}.
 */
public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() {
        // Arrange: create a JsonWriter with a simple ByteArrayOutputStream backing store.
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // Act: retrieve the WriteOptions twice.
        JsonWriter.Options firstCall = writer.getWriteOptions();
        JsonWriter.Options secondCall = writer.getWriteOptions();

        // Assert: the returned object is not null and the same instance is returned on subsequent calls.
        assertNotNull("WriteOptions should not be null", firstCall);
        assertSame("Subsequent calls to getWriteOptions() should return the same instance",
                firstCall, secondCall);
    }
}
