package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;
import java.io.IOException;

/**
 * Tests for {@link JsonParser#readValue(Class)}.
 */
public class JsonParser_readValue_1_SDTest {

    @Test
    public void testReadValue() throws IOException {
        // Simple JSON numeric value
        String json = "123";

        // JsonParser reads from a Reader; use a StringReader for the test JSON.
        JsonParser parser = new JsonParser(new StringReader(json));

        // Ask the parser to read the value as an Integer.
        Object result = parser.readValue(Integer.class);

        // Verify the result is an Integer with the expected value.
        assertTrue("Result should be an Integer", result instanceof Integer);
        assertEquals("Parsed integer value is incorrect", 123, ((Integer) result).intValue());
    }
}
