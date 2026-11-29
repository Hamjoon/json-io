package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_readObject_2_SBTest {

    @Test
    public void testReadObject() {
        // Simple JSON string value
        String json = "\"hello\"";

        // Create a JsonReader for the JSON payload
        JsonReader reader = new JsonReader(json);

        // Read the JSON as a String using the readObject(Type) method
        String result = reader.readObject(String.class);

        // Verify that the parsed value matches the expected string
        assertEquals("hello", result);
    }
}
