package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() {
        // Arrange: create a stream and obtain a concrete WriteOptions instance
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions customOptions = WriteOptions.defaultWriteOptions(); // concrete instance

        // (optional) tweak an option to be sure we are not dealing with a default instance
        // If the concrete implementation provides this setter, it will be applied;
        // otherwise the line can be omitted without affecting the test purpose.
        // customOptions.setWriteRootClassName(true);

        // Act: construct the JsonWriter with the custom options
        JsonWriter writer = new JsonWriter(baos, customOptions);

        // Assert: getWriteOptions should return the exact same instance that was supplied
        assertSame(
                "JsonWriter should return the same WriteOptions instance that was passed to its constructor",
                customOptions,
                writer.getWriteOptions()
        );
    }
}
