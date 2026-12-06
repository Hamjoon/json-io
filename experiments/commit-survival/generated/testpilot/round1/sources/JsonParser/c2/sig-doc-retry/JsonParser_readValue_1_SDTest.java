package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SDTest {

    @Test
    public void testReadValue() throws IOException {
        // Simple JSON numeric value
        String json = "123";

        // JsonParser requires a FastReader and a Resolver.
        FastReader fastReader = new FastReader(new StringReader(json));
        Resolver resolver = new Resolver();

        // Construct the parser with the required arguments.
        JsonParser parser = new JsonParser(fastReader, resolver);

        // Ask the parser to read the next value as an Integer.
        Object result = parser.readValue(Integer.class);

        // Verify that the parsed value matches the expected Integer.
        assertEquals(Integer.valueOf(123), result);
    }
}
