package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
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

    @Test
    public void testReadValue() throws Exception {
        // ----- STRING -----
        JsonParser stringParser = new JsonParser(new StringReader("\"hello\""));
        Object stringResult = stringParser.readValue(Object.class);
        assertEquals("hello", stringResult);

        // ----- NUMBER -----
        JsonParser numberParser = new JsonParser(new StringReader("123"));
        Object numberResult = numberParser.readValue(Object.class);
        assertTrue(numberResult instanceof Number);
        assertEquals(123L, ((Number) numberResult).longValue());

        // ----- BOOLEAN -----
        JsonParser trueParser = new JsonParser(new StringReader("true"));
        Object trueResult = trueParser.readValue(Object.class);
        assertEquals(Boolean.TRUE, trueResult);

        // ----- NULL -----
        JsonParser nullParser = new JsonParser(new StringReader("null"));
        Object nullResult = nullParser.readValue(Object.class);
        assertNull(nullResult);

        // ----- OBJECT -----
        JsonParser objectParser = new JsonParser(new StringReader("{\"a\":1}"));
        Object objectResult = objectParser.readValue(Object.class);
        assertTrue(objectResult instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) objectResult;
        assertTrue(jsonObj.containsKey("a"));
        assertEquals(1L, ((Number) jsonObj.get("a")).longValue());

        // ----- ARRAY -----
        JsonParser arrayParser = new JsonParser(new StringReader("[1,2]"));
        Object arrayResult = arrayParser.readValue(Object.class);
        assertTrue(arrayResult instanceof List);
        List<?> list = (List<?>) arrayResult;
        assertThat(list, Matchers.contains(1L, 2L));
    }
}
