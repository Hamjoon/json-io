package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_readObject_2_SBTest {

    @Test
    public void testReadObject() {
        // Simple JSON string value
        String json = "\"hello\"";

        // Create a JsonReader with default read options
        JsonReader reader = new JsonReader(new ReadOptions());

        // Read the JSON as a String using the overload that takes the JSON payload
        String result = reader.readObject(json, String.class);

        // Verify that the parsed value matches the expected string
        assertEquals("hello", result);
    }
}
