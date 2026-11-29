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
        // ----- default construction (no explicit WriteOptions) -----
        ByteArrayOutputStream defaultOs = new ByteArrayOutputStream();
        JsonWriter defaultWriter = new JsonWriter(defaultOs);
        // The writer must always return a non‑null WriteOptions instance.
        assertNotNull("WriteOptions should never be null", defaultWriter.getWriteOptions());

        // ----- construction with a custom WriteOptions instance -----
        WriteOptions customOptions = new WriteOptions();
        ByteArrayOutputStream customOs = new ByteArrayOutputStream();
        JsonWriter customWriter = new JsonWriter(customOs, customOptions);

        // The writer must return the exact same instance that was supplied.
        assertSame("Writer should return the supplied WriteOptions instance",
                customOptions, customWriter.getWriteOptions());
    }
}
