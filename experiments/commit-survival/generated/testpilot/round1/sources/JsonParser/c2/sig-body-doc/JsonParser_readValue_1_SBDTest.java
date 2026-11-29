package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBDTest {

    @Test
    public void testReadValue() throws IOException {
        // ----- JSON Object -----
        String jsonObject = "{\"name\":\"John\",\"age\":30}";
        JsonParser parserObj = new JsonParser(new StringReader(jsonObject));
        Object resultObj = parserObj.readValue(Object.class);
        assertTrue("Result should be a JsonObject", resultObj instanceof JsonObject);
        JsonObject jo = (JsonObject) resultObj;
        assertEquals("John", jo.get("name"));
        // JsonObject stores numbers as Long by default
        assertEquals(30L, jo.get("age"));

        // ----- JSON Array -----
        String jsonArray = "[1,2,3]";
        JsonParser parserArr = new JsonParser(new StringReader(jsonArray));
        Object resultArr = parserArr.readValue(Object.class);
        assertTrue("Result should be an Object[]", resultArr instanceof Object[]);
        Object[] arr = (Object[]) resultArr;
        assertArrayEquals(new Object[]{1L, 2L, 3L}, arr);

        // ----- JSON String -----
        String jsonString = "\"hello\"";
        JsonParser parserStr = new JsonParser(new StringReader(jsonString));
        Object resultStr = parserStr.readValue(Object.class);
        assertEquals("hello", resultStr);

        // ----- JSON Number -----
        String jsonNumber = "12345";
        JsonParser parserNum = new JsonParser(new StringReader(jsonNumber));
        Object resultNum = parserNum.readValue(Object.class);
        assertTrue("Result should be a Number", resultNum instanceof Number);
        assertEquals(12345L, ((Number) resultNum).longValue());

        // ----- JSON Boolean (true) -----
        String jsonTrue = "true";
        JsonParser parserTrue = new JsonParser(new StringReader(jsonTrue));
        Object resultTrue = parserTrue.readValue(Object.class);
        assertEquals(Boolean.TRUE, resultTrue);

        // ----- JSON Null -----
        String jsonNull = "null";
        JsonParser parserNull = new JsonParser(new StringReader(jsonNull));
        Object resultNull = parserNull.readValue(Object.class);
        assertNull(resultNull);
    }
}
