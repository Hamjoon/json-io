package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SDTest {

    @Test
    public void testReadValue() throws IOException {
        // Simple JSON numeric value
        String json = "123";

        // JsonParser can be constructed with a Reader (the simplest public constructor)
        JsonParser parser = new JsonParser(new StringReader(json));

        // Ask the parser to read the next value as an Integer
        Object result = parser.readValue(Integer.class);

        // Verify that the parsed value matches the expected Integer
        assertEquals(Integer.valueOf(123), result);
    }
}
