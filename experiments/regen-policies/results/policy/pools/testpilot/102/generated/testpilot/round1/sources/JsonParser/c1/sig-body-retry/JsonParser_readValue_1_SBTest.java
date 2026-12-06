package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.FastStringReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBTest {

    @Test
    public void testReadValue() throws Exception {
        // ----- JSON Object -----
        JsonParser parserObj = new JsonParser(new FastStringReader("{\"a\":1,\"b\":\"two\"}"), new Resolver());
        Object resultObj = parserObj.readValue(Object.class);
        assertTrue("Result should be a JsonObject", resultObj instanceof JsonObject);
        JsonObject jo = (JsonObject) resultObj;
        assertEquals("Property a should be 1", 1L, jo.get("a"));
        assertEquals("Property b should be \"two\"", "two", jo.get("b"));

        // ----- Number -----
        JsonParser parserNum = new JsonParser(new FastStringReader("42"), new Resolver());
        Object resultNum = parserNum.readValue(Object.class);
        assertTrue("Result should be a Number", resultNum instanceof Number);
        assertEquals("Number value should be 42", 42L, ((Number) resultNum).longValue());

        // ----- String -----
        JsonParser parserStr = new JsonParser(new FastStringReader("\"hello\""), new Resolver());
        Object resultStr = parserStr.readValue(Object.class);
        assertEquals("String value should be \"hello\"", "hello", resultStr);

        // ----- Boolean true -----
        JsonParser parserTrue = new JsonParser(new FastStringReader("true"), new Resolver());
        Object resultTrue = parserTrue.readValue(Object.class);
        assertEquals("Boolean true should be true", Boolean.TRUE, resultTrue);

        // ----- Boolean false -----
        JsonParser parserFalse = new JsonParser(new FastStringReader("false"), new Resolver());
        Object resultFalse = parserFalse.readValue(Object.class);
        assertEquals("Boolean false should be false", Boolean.FALSE, resultFalse);

        // ----- Null -----
        JsonParser parserNull = new JsonParser(new FastStringReader("null"), new Resolver());
        Object resultNull = parserNull.readValue(Object.class);
        assertNull("Result should be null", resultNull);

        // ----- Array -----
        JsonParser parserArr = new JsonParser(new FastStringReader("[1,2,3]"), new Resolver());
        // suggest an array type so the parser knows the component type
        Type arrayType = Object[].class;
        Object resultArr = parserArr.readValue(arrayType);
        assertTrue("Result should be an array", resultArr instanceof Object[]);
        Object[] arr = (Object[]) resultArr;
        assertArrayEquals("Array contents should match", new Object[]{1L, 2L, 3L}, arr);
    }
}
