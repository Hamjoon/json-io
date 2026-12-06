package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.FastStringReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBDTest {

    /**
     * Helper that creates a {@link JsonParser} instance using the public constructor
     * that requires a {@link FastStringReader} and a {@link Resolver}.  The resolver
     * supplied here simply returns {@code null} for any class name – the tests in this
     * file never need class‑resolution, they only parse primitive JSON values.
     */
    private JsonParser parserFor(String json) {
        FastStringReader reader = new FastStringReader(json);
        Resolver resolver = className -> null;               // lambda implementation of Resolver
        return new JsonParser(reader, resolver);
    }

    @Test
    public void testReadValue() throws Exception {
        // 1. Number
        JsonParser numberParser = parserFor("123");
        Object numberResult = numberParser.readValue(Object.class);
        assertTrue("Number result should be a Number", numberResult instanceof Number);
        assertEquals(123L, ((Number) numberResult).longValue());

        // 2. String
        JsonParser stringParser = parserFor("\"hello world\"");
        Object stringResult = stringParser.readValue(Object.class);
        assertTrue("String result should be a String", stringResult instanceof String);
        assertEquals("hello world", stringResult);

        // 3. Boolean true
        JsonParser trueParser = parserFor("true");
        Object trueResult = trueParser.readValue(Object.class);
        assertTrue("Boolean result should be a Boolean", trueResult instanceof Boolean);
        assertEquals(Boolean.TRUE, trueResult);

        // 4. Null
        JsonParser nullParser = parserFor("null");
        Object nullResult = nullParser.readValue(Object.class);
        assertNull("Result should be null", nullResult);

        // 5. JSON Object
        JsonParser objectParser = parserFor("{\"a\":1,\"b\":\"text\"}");
        Object objectResult = objectParser.readValue(Object.class);
        assertTrue("Object result should be a JsonObject", objectResult instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) objectResult;
        assertEquals(1L, ((Number) jsonObj.get("a")).longValue());
        assertEquals("text", jsonObj.get("b"));

        // 6. JSON Array with suggested array type (int[])
        JsonParser arrayParser = parserFor("[10,20,30]");
        Type suggestedArrayType = int[].class; // hint for element type extraction
        Object arrayResult = arrayParser.readValue(suggestedArrayType);
        assertTrue("Array result should be an int[]", arrayResult instanceof int[]);
        int[] intArray = (int[]) arrayResult;
        assertEquals(3, intArray.length);
        assertEquals(10, intArray[0]);
        assertEquals(20, intArray[1]);
        assertEquals(30, intArray[2]);
    }
}
