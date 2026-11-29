package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import org.junit.Test;

import java.io.PushbackReader;
import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBTest {

    @Test
    public void testReadValue() throws Exception {
        // ----- test reading a JSON string -----
        String jsonString = "\"hello world\"";
        JsonParser stringParser = new JsonParser(
                new PushbackReader(new StringReader(jsonString)),
                null,
                false);
        Object stringResult = stringParser.readValue(String.class);
        assertTrue("Result should be a String", stringResult instanceof String);
        assertEquals("hello world", stringResult);

        // ----- test reading a JSON number -----
        String jsonNumber = "42";
        JsonParser numberParser = new JsonParser(
                new PushbackReader(new StringReader(jsonNumber)),
                null,
                false);
        Object numberResult = numberParser.readValue(Integer.class);
        assertTrue("Result should be a Number", numberResult instanceof Number);
        assertEquals(42L, ((Number) numberResult).longValue());

        // ----- test reading a JSON boolean -----
        String jsonTrue = "true";
        JsonParser trueParser = new JsonParser(
                new PushbackReader(new StringReader(jsonTrue)),
                null,
                false);
        Object trueResult = trueParser.readValue(Boolean.class);
        assertTrue("Result should be a Boolean", trueResult instanceof Boolean);
        assertEquals(Boolean.TRUE, trueResult);

        // ----- test reading a JSON null -----
        String jsonNull = "null";
        JsonParser nullParser = new JsonParser(
                new PushbackReader(new StringReader(jsonNull)),
                null,
                false);
        Object nullResult = nullParser.readValue(Object.class);
        assertNull("Result should be null", nullResult);
    }
}
