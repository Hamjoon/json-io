package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() {
        // Arrange: create a stream and a custom WriteOptions instance
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions customOptions = new WriteOptions();
        // (optional) tweak an option to be sure we are not dealing with a default instance
        customOptions.setWriteRootClassName(true);

        // Act: construct the JsonWriter with the custom options
        JsonWriter writer = new JsonWriter(baos, customOptions);

        // Assert: getWriteOptions should return the exact same instance that was supplied
        assertSame("JsonWriter should return the same WriteOptions instance that was passed to its constructor",
                customOptions, writer.getWriteOptions());
    }
}
