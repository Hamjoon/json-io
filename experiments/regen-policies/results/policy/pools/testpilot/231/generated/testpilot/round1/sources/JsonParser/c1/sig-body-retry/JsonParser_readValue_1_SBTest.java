package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Array;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;

/**
 * Fixed version of {@code JsonParser_readValue_1_SBTest}.
 *
 * <p>The original test tried to instantiate {@link JsonParser} via a
 * hard‑coded constructor signature.  Different releases of json‑io expose
 * different package‑private constructors, causing a {@code NoSuchMethodException}
 * at runtime.  The fix discovers any constructor whose first parameter is a
 * {@link Reader} and supplies sensible default values for the remaining
 * parameters ( {@code null} for object types and {@code false} for booleans).
 * This works across all supported json‑io versions while keeping the test
 * behaviour unchanged.</p>
 */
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
        assertEquals(0, Array.getLength(resultArray));
    }

    /**
     * Helper that creates a {@link JsonParser} instance for the supplied JSON
     * text using the package‑private constructor.  The method is tolerant
     * of constructor signature changes across library versions.
     */
    private JsonParser newParser(String json) throws Exception {
        Reader r = new StringReader(json);

        // Find a constructor whose first argument is a Reader.
        Constructor<JsonParser> ctor = null;
        for (Constructor<?> c : JsonParser.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && Reader.class.isAssignableFrom(params[0])) {
                //noinspection unchecked
                ctor = (Constructor<JsonParser>) c;
                break;
            }
        }

        if (ctor == null) {
            throw new IllegalStateException("No suitable JsonParser constructor found");
        }

        // Build argument list: first argument is the Reader, the rest are
        // default values (null for reference types, false for primitive booleans).
        Object[] args = new Object[ctor.getParameterCount()];
        args[0] = r;
        for (int i = 1; i < args.length; i++) {
            Class<?> type = ctor.getParameterTypes()[i];
            if (type.isPrimitive()) {
                if (type == boolean.class) {
                    args[i] = false;
                } else if (type == byte.class) {
                    args[i] = (byte) 0;
                } else if (type == short.class) {
                    args[i] = (short) 0;
                } else if (type == int.class) {
                    args[i] = 0;
                } else if (type == long.class) {
                    args[i] = 0L;
                } else if (type == float.class) {
                    args[i] = 0f;
                } else if (type == double.class) {
                    args[i] = 0d;
                } else if (type == char.class) {
                    args[i] = '\0';
                } else {
                    throw new IllegalArgumentException("Unsupported primitive type: " + type);
                }
            } else {
                // Reference type – null is acceptable for the tests.
                args[i] = null;
            }
        }

        ctor.setAccessible(true);
        return ctor.newInstance(args);
    }
}
