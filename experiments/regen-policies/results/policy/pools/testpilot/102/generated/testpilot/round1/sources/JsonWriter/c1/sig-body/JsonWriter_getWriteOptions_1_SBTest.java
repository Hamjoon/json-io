package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;

public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() {
        // Arrange: create a JsonWriter with a simple StringWriter backing store
        StringWriter backing = new StringWriter();
        JsonWriter writer = new JsonWriter(backing);

        // Act: retrieve the WriteOptions instance
        JsonWriter.WriteOptions first = writer.getWriteOptions();

        // Assert: the returned object is not null
        assertNotNull("JsonWriter#getWriteOptions() should never return null", first);

        // Assert: subsequent calls return the exact same instance (no new objects created)
        JsonWriter.WriteOptions second = writer.getWriteOptions();
        assertSame("JsonWriter#getWriteOptions() should return the same instance on repeated calls", first, second);
    }
}
