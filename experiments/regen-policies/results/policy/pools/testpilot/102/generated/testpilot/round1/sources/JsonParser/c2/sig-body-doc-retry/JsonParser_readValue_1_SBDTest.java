package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBDTest {

    @Test
    public void testReadValue() throws Exception {
        // ----- number -----
        JsonParser numberParser = new JsonParser(
                new FastReader(new StringReader("12345")),
                new Resolver()
        );
        Object numberResult = numberParser.readValue(Object.class);
        assertTrue("Result should be a Number", numberResult instanceof Number);
        assertEquals(12345L, ((Number) numberResult).longValue());

        // ----- string -----
        JsonParser stringParser = new JsonParser(
                new FastReader(new StringReader("\"Hello, World!\"")),
                new Resolver()
        );
        Object stringResult = stringParser.readValue(Object.class);
        assertTrue("Result should be a String", stringResult instanceof String);
        assertEquals("Hello, World!", stringResult);

        // ----- boolean true -----
        JsonParser trueParser = new JsonParser(
                new FastReader(new StringReader("true")),
                new Resolver()
        );
        Object trueResult = trueParser.readValue(Object.class);
        assertTrue("Result should be Boolean.TRUE", Boolean.TRUE.equals(trueResult));

        // ----- boolean false -----
        JsonParser falseParser = new JsonParser(
                new FastReader(new StringReader("false")),
                new Resolver()
        );
        Object falseResult = falseParser.readValue(Object.class);
        assertTrue("Result should be Boolean.FALSE", Boolean.FALSE.equals(falseResult));

        // ----- null -----
        JsonParser nullParser = new JsonParser(
                new FastReader(new StringReader("null")),
                new Resolver()
        );
        Object nullResult = nullParser.readValue(Object.class);
        assertNull("Result should be null", nullResult);

        // ----- object -----
        JsonParser objectParser = new JsonParser(
                new FastReader(new StringReader("{\"age\":30,\"name\":\"Bob\"}")),
                new Resolver()
        );
        Object objectResult = objectParser.readValue(Object.class);
        assertTrue("Result should be a JsonObject", objectResult instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) objectResult;
        assertEquals(30L, ((Number) jsonObj.get("age")).longValue());
        assertEquals("Bob", jsonObj.get("name"));
    }
}
