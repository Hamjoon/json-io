package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBTest {

    @Test
    public void testReadValue() throws Exception {
        // ----- String -----
        JsonParser parser = new JsonParser(new StringReader("\"hello world\""));
        Object result = parser.readValue(String.class);
        assertEquals("hello world", result);

        // ----- Number (int) -----
        parser = new JsonParser(new StringReader("42"));
        result = parser.readValue(Integer.class);
        assertTrue(result instanceof Number);
        assertEquals(42L, ((Number) result).longValue());

        // ----- Boolean true -----
        parser = new JsonParser(new StringReader("true"));
        result = parser.readValue(Boolean.class);
        assertEquals(Boolean.TRUE, result);

        // ----- Boolean false -----
        parser = new JsonParser(new StringReader("false"));
        result = parser.readValue(Boolean.class);
        assertEquals(Boolean.FALSE, result);

        // ----- Null -----
        parser = new JsonParser(new StringReader("null"));
        result = parser.readValue(Object.class);
        assertNull(result);

        // ----- Empty array -----
        parser = new JsonParser(new StringReader("[]"));
        result = parser.readValue(Object[].class);
        assertTrue(result instanceof Object[]);
        assertEquals(0, ((Object[]) result).length);

        // ----- Simple object -----
        parser = new JsonParser(new StringReader("{\"x\":123,\"y\":\"z\"}"));
        result = parser.readValue(Object.class);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertEquals(123L, ((Number) jo.get("x")).longValue());
        assertEquals("z", jo.get("y"));
    }
}
