package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#getWriteOptions()}.
 */
public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() {
        // Arrange: create a JsonWriter with a simple StringWriter backing store.
        JsonWriter writer = new JsonWriter(new StringWriter());

        // Act: retrieve the WriteOptions twice.
        JsonWriter.WriteOptions firstCall = writer.getWriteOptions();
        JsonWriter.WriteOptions secondCall = writer.getWriteOptions();

        // Assert: the returned object is not null and the same instance is returned on subsequent calls.
        assertNotNull("WriteOptions should not be null", firstCall);
        assertSame("Subsequent calls to getWriteOptions() should return the same instance",
                firstCall, secondCall);
    }
}
