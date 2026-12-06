package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBTest {

    private JsonParser parserFor(String json) {
        // JsonParser expects a FastReader and a Resolver.
        // FastReader wraps a java.io.Reader, and Resolver provides the default
        // resolution strategy used by the library.
        return new JsonParser(new FastReader(new StringReader(json)), new Resolver());
    }

    @Test
    public void testReadValue() throws Exception {
        // ----- String -----
        JsonParser parser = parserFor("\"hello world\"");
        Object result = parser.readValue(String.class);
        assertEquals("hello world", result);

        // ----- Number (int) -----
        parser = parserFor("42");
        result = parser.readValue(Integer.class);
        assertTrue(result instanceof Number);
        assertEquals(42L, ((Number) result).longValue());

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
        assertTrue(result instanceof Object[]);
        assertEquals(0, ((Object[]) result).length);

        // ----- Simple object -----
        parser = parserFor("{\"x\":123,\"y\":\"z\"}");
        result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertEquals(123L, ((Number) jo.get("x")).longValue());
        assertEquals("z", jo.get("y"));
    }
}
