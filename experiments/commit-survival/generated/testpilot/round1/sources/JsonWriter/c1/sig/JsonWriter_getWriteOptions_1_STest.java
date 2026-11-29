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
        // ----- default construction (no explicit WriteOptions) -----
        StringWriter defaultSw = new StringWriter();
        JsonWriter defaultWriter = new JsonWriter(defaultSw);
        // The writer must always return a non‑null WriteOptions instance.
        assertNotNull("WriteOptions should never be null", defaultWriter.getWriteOptions());

        // ----- construction with a custom WriteOptions instance -----
        JsonWriter.WriteOptions customOptions = new JsonWriter.WriteOptions();
        StringWriter customSw = new StringWriter();
        JsonWriter customWriter = new JsonWriter(customSw, customOptions);

        // The writer must return the exact same instance that was supplied.
        assertSame("Writer should return the supplied WriteOptions instance",
                customOptions, customWriter.getWriteOptions());
    }
}
