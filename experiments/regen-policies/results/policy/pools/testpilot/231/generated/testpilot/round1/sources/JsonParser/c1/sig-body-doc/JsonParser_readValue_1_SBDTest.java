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
        // 1. Number
        JsonParser numberParser = new JsonParser(new StringReader("123"));
        Object numberResult = numberParser.readValue(Object.class);
        assertTrue("Number result should be a Number", numberResult instanceof Number);
        assertEquals(123L, ((Number) numberResult).longValue());

        // 2. String
        JsonParser stringParser = new JsonParser(new StringReader("\"hello world\""));
        Object stringResult = stringParser.readValue(Object.class);
        assertTrue("String result should be a String", stringResult instanceof String);
        assertEquals("hello world", stringResult);

        // 3. Boolean true
        JsonParser trueParser = new JsonParser(new StringReader("true"));
        Object trueResult = trueParser.readValue(Object.class);
        assertTrue("Boolean result should be a Boolean", trueResult instanceof Boolean);
        assertEquals(Boolean.TRUE, trueResult);

        // 4. Null
        JsonParser nullParser = new JsonParser(new StringReader("null"));
        Object nullResult = nullParser.readValue(Object.class);
        assertNull("Result should be null", nullResult);

        // 5. JSON Object
        JsonParser objectParser = new JsonParser(new StringReader("{\"a\":1,\"b\":\"text\"}"));
        Object objectResult = objectParser.readValue(Object.class);
        assertTrue("Object result should be a JsonObject", objectResult instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) objectResult;
        assertEquals(1L, ((Number) jsonObj.get("a")).longValue());
        assertEquals("text", jsonObj.get("b"));

        // 6. JSON Array with suggested array type (int[])
        JsonParser arrayParser = new JsonParser(new StringReader("[10,20,30]"));
        Type suggestedArrayType = int[].class; // hint for element type extraction
        Object arrayResult = arrayParser.readValue(suggestedArrayType);
        assertTrue("Array result should be an Object[]", arrayResult instanceof Object[]);
        Object[] arr = (Object[]) arrayResult;
        assertEquals(3, arr.length);
        assertEquals(10L, ((Number) arr[0]).longValue());
        assertEquals(20L, ((Number) arr[1]).longValue());
        assertEquals(30L, ((Number) arr[2]).longValue());
    }
}
