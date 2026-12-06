package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringReader;
import java.util.List;

/**
 * Tests for {@link JsonParser#readValue(java.lang.reflect.Type)}.
 * The test covers the main JSON value types handled by the method:
 * string, number, boolean, null, object and array.
 */
public class JsonParser_readValue_1_SBTest {

    /** Simple resolver that never resolves a class name – sufficient for primitive/value parsing. */
    private static final Resolver DUMMY_RESOLVER = className -> null;

    /** Helper that builds a {@link JsonParser} for the supplied JSON text. */
    private static JsonParser parserFor(String json) {
        return new JsonParser(new FastReader(new StringReader(json)), DUMMY_RESOLVER);
    }

    @Test
    public void testReadValue() throws Exception {
        // ----- STRING -----
        JsonParser stringParser = parserFor("\"hello\"");
        Object stringResult = stringParser.readValue(Object.class);
        assertEquals("hello", stringResult);

        // ----- NUMBER -----
        JsonParser numberParser = parserFor("123");
        Object numberResult = numberParser.readValue(Object.class);
        assertTrue(numberResult instanceof Number);
        assertEquals(123L, ((Number) numberResult).longValue());

        // ----- BOOLEAN -----
        JsonParser trueParser = parserFor("true");
        Object trueResult = trueParser.readValue(Object.class);
        assertEquals(Boolean.TRUE, trueResult);

        // ----- NULL -----
        JsonParser nullParser = parserFor("null");
        Object nullResult = nullParser.readValue(Object.class);
        assertNull(nullResult);

        // ----- OBJECT -----
        JsonParser objectParser = parserFor("{\"a\":1}");
        Object objectResult = objectParser.readValue(Object.class);
        assertTrue(objectResult instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) objectResult;
        assertTrue(jsonObj.containsKey("a"));
        assertEquals(1L, ((Number) jsonObj.get("a")).longValue());

        // ----- ARRAY -----
        JsonParser arrayParser = parserFor("[1,2]");
        Object arrayResult = arrayParser.readValue(Object.class);
        assertTrue(arrayResult instanceof List);
        List<?> list = (List<?>) arrayResult;
        assertThat(list, Matchers.contains(1L, 2L));
    }
}
