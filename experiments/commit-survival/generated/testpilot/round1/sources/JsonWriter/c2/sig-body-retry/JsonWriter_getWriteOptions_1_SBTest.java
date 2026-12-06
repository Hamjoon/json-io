package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link JsonWriter#getWriteOptions()}.
 */
public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() {
        // Arrange – create a writer with a custom WriteOptions instance
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions customOptions = new WriteOptions();

        // Act – construct the JsonWriter with the custom options
        JsonWriter writerWithCustom = new JsonWriter(baos, customOptions);

        // Assert – the same instance should be returned
        assertSame(
                "getWriteOptions should return the exact instance supplied to the constructor",
                customOptions,
                writerWithCustom.getWriteOptions()
        );

        // Additional sanity check – default constructor yields a non‑null options object
        ByteArrayOutputStream baosDefault = new ByteArrayOutputStream();
        JsonWriter writerDefault = new JsonWriter(baosDefault);
        assertNotNull(
                "Default JsonWriter must provide a non‑null WriteOptions instance",
                writerDefault.getWriteOptions()
        );
    }
}
