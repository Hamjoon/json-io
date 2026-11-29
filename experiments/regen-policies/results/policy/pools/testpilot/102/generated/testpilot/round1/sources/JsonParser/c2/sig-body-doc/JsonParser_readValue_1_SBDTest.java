package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBDTest {

    @Test
    public void testReadValue() throws Exception {
        // ----- number -----
        JsonParser numberParser = new JsonParser(new StringReader("12345"));
        Object numberResult = numberParser.readValue(Object.class);
        assertTrue("Result should be a Number", numberResult instanceof Number);
        assertEquals(12345L, ((Number) numberResult).longValue());

        // ----- string -----
        JsonParser stringParser = new JsonParser(new StringReader("\"Hello, World!\""));
        Object stringResult = stringParser.readValue(Object.class);
        assertTrue("Result should be a String", stringResult instanceof String);
        assertEquals("Hello, World!", stringResult);

        // ----- boolean true -----
        JsonParser trueParser = new JsonParser(new StringReader("true"));
        Object trueResult = trueParser.readValue(Object.class);
        assertTrue("Result should be Boolean.TRUE", Boolean.TRUE.equals(trueResult));

        // ----- boolean false -----
        JsonParser falseParser = new JsonParser(new StringReader("false"));
        Object falseResult = falseParser.readValue(Object.class);
        assertTrue("Result should be Boolean.FALSE", Boolean.FALSE.equals(falseResult));

        // ----- null -----
        JsonParser nullParser = new JsonParser(new StringReader("null"));
        Object nullResult = nullParser.readValue(Object.class);
        assertNull("Result should be null", nullResult);

        // ----- object -----
        JsonParser objectParser = new JsonParser(new StringReader("{\"age\":30,\"name\":\"Bob\"}"));
        Object objectResult = objectParser.readValue(Object.class);
        assertTrue("Result should be a JsonObject", objectResult instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) objectResult;
        assertEquals(30L, ((Number) jsonObj.get("age")).longValue());
        assertEquals("Bob", jsonObj.get("name"));
    }
}
