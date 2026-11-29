package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() {
        // Arrange: create a JsonWriter with a simple ByteArrayOutputStream backing store.
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // Act: retrieve the write‑options object twice.
        Object firstCall = writer.getWriteOptions();
        Object secondCall = writer.getWriteOptions();

        // Assert: the returned object is not null.
        assertNotNull("WriteOptions should never be null", firstCall);

        // Assert: both calls return the same instance (object identity).
        assertSame(
                "Subsequent calls to getWriteOptions() must return the same instance",
                firstCall,
                secondCall
        );
    }
}
