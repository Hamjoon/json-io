package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#getWriteOptions()}.
 */
public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() {
        // Arrange – create a writer with a custom WriteOptions instance
        StringWriter sw = new StringWriter();
        JsonWriter.WriteOptions customOptions = new JsonWriter.WriteOptions();

        // Act – construct the JsonWriter with the custom options
        JsonWriter writerWithCustom = new JsonWriter(sw, customOptions);

        // Assert – the same instance should be returned
        assertSame("getWriteOptions should return the exact instance supplied to the constructor",
                customOptions, writerWithCustom.getWriteOptions());

        // Additional sanity check – default constructor yields a non‑null options object
        JsonWriter writerDefault = new JsonWriter(sw);
        assertNotNull("Default JsonWriter must provide a non‑null WriteOptions instance",
                writerDefault.getWriteOptions());
    }
}
