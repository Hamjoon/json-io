package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBTest {

    /**
     * Exercise {@link JsonParser#readValue(Type)} for the various JSON literals
     * that the method distinguishes: booleans, null, numbers, strings,
     * objects and arrays.  The test creates a {@link JsonParser} instance via
     * reflection (the constructor is package‑private) and verifies that the
     * returned value matches the expected Java type/value.
     */
    @Test
    public void testReadValue() throws Exception {
        // ---------- true ----------
        JsonParser parserTrue = newParser("true");
        Object resultTrue = parserTrue.readValue(Object.class);
        assertEquals(Boolean.TRUE, resultTrue);

        // ---------- false ----------
        JsonParser parserFalse = newParser("false");
        Object resultFalse = parserFalse.readValue(Object.class);
        assertEquals(Boolean.FALSE, resultFalse);

        // ---------- null ----------
        JsonParser parserNull = newParser("null");
        Object resultNull = parserNull.readValue(Object.class);
        assertNull(resultNull);

        // ---------- number ----------
        JsonParser parserNumber = newParser("12345");
        Object resultNumber = parserNumber.readValue(Object.class);
        assertTrue("Result should be a Number", resultNumber instanceof Number);
        assertEquals(12345L, ((Number) resultNumber).longValue());

        // ---------- string ----------
        JsonParser parserString = newParser("\"hello world\"");
        Object resultString = parserString.readValue(Object.class);
        assertEquals("hello world", resultString);

        // ---------- empty object ----------
        JsonParser parserObject = newParser("{}");
        Object resultObject = parserObject.readValue(Object.class);
        assertTrue("Result should be a JsonObject", resultObject instanceof JsonObject);

        // ---------- empty array ----------
        JsonParser parserArray = newParser("[]");
        Object resultArray = parserArray.readValue(Object.class);
        // The parser returns a plain Java array for JSON arrays.
        assertTrue("Result should be an array", resultArray != null && resultArray.getClass().isArray());
        assertEquals(0, java.lang.reflect.Array.getLength(resultArray));
    }

    /**
     * Helper that creates a {@link JsonParser} instance for the supplied JSON
     * text using the package‑private constructor.
     */
    private JsonParser newParser(String json) throws Exception {
        Reader r = new StringReader(json);
        Constructor<JsonParser> ctor;
        try {
            // Most recent versions expose a single‑arg constructor.
            ctor = JsonParser.class.getDeclaredConstructor(Reader.class);
        } catch (NoSuchMethodException e) {
            // Fallback for older versions: (Reader, JsonReader, boolean)
            ctor = JsonParser.class.getDeclaredConstructor(Reader.class, JsonReader.class, boolean.class);
            // Provide a dummy JsonReader (null is acceptable for the tests) and strict = false.
            return ctor.newInstance(r, null, false);
        }
        ctor.setAccessible(true);
        return ctor.newInstance(r);
    }
}
