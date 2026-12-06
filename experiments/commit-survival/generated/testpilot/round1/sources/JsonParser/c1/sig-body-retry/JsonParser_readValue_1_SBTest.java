package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Array;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBTest {

    private JsonParser parserFor(String json) {
        // JsonParser now requires a FastReader and a Resolver.
        FastReader fastReader = new FastReader(new StringReader(json));
        Resolver resolver = new Resolver();          // default resolver
        return new JsonParser(fastReader, resolver);
    }

    @Test
    public void testReadValue() throws Exception {
        // ----- String -----
        JsonParser parser = parserFor("\"hello world\"");
        Object result = parser.readValue(String.class);
        assertEquals("hello world", result);

        // ----- Number (integer) -----
        parser = parserFor("12345");
        result = parser.readValue(Integer.class);
        assertTrue(result instanceof Number);
        assertEquals(12345L, ((Number) result).longValue());

        // ----- Boolean true -----
        parser = parserFor("true");
        result = parser.readValue(Boolean.class);
        assertEquals(Boolean.TRUE, result);

        // ----- Boolean false -----
        parser = parserFor("false");
        result = parser.readValue(Boolean.class);
        assertEquals(Boolean.FALSE, result);

        // ----- Null -----
        parser = parserFor("null");
        result = parser.readValue(Object.class);
        assertNull(result);

        // ----- Empty array -----
        parser = parserFor("[]");
        result = parser.readValue(Object[].class);
        assertNotNull(result);
        assertEquals(0, Array.getLength(result));

        // ----- JSON object -----
        parser = parserFor("{\"name\":\"Alice\",\"age\":30}");
        result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertEquals("Alice", jo.get("name"));
        // Numbers inside a JsonObject are parsed as Number; we compare the long value.
        assertEquals(30L, ((Number) jo.get("age")).longValue());
    }
}
