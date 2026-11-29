package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonWriter_getWriteOptions_1_SBTest {

    @Test
    public void testGetWriteOptions() throws Exception {
        // Create a JsonWriter using the default constructor
        JsonWriter writer = new JsonWriter();

        // Use reflection to obtain the private 'writeOptions' field that backs the getter
        Field writeOptionsField = JsonWriter.class.getDeclaredField("writeOptions");
        writeOptionsField.setAccessible(true);
        Object internalWriteOptions = writeOptionsField.get(writer);

        // Verify that the internal field is not null
        assertNotNull("The internal writeOptions field should be instantiated", internalWriteOptions);

        // Verify that the getter returns the exact same instance
        assertSame(
                "JsonWriter#getWriteOptions() must return the same instance as the internal field",
                internalWriteOptions,
                writer.getWriteOptions()
        );
    }
}
