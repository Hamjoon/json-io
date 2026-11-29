package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBDTest {

    @Test
    public void testReadValue() {
        // ----- JSON Object -----
        String jsonObject = "{\"name\":\"John\",\"age\":30}";
        Object resultObj = JsonParser.parse(jsonObject, Object.class);
        assertTrue("Result should be a JsonObject", resultObj instanceof JsonObject);
        JsonObject jo = (JsonObject) resultObj;
        assertEquals("John", jo.get("name"));
        // JsonObject stores numbers as Long by default
        assertEquals(30L, jo.get("age"));

        // ----- JSON Array -----
        String jsonArray = "[1,2,3]";
        Object resultArr = JsonParser.parse(jsonArray, Object.class);
        assertTrue("Result should be an Object[]", resultArr instanceof Object[]);
        Object[] arr = (Object[]) resultArr;
        assertArrayEquals(new Object[]{1L, 2L, 3L}, arr);

        // ----- JSON String -----
        String jsonString = "\"hello\"";
        Object resultStr = JsonParser.parse(jsonString, Object.class);
        assertEquals("hello", resultStr);

        // ----- JSON Number -----
        String jsonNumber = "12345";
        Object resultNum = JsonParser.parse(jsonNumber, Object.class);
        assertTrue("Result should be a Number", resultNum instanceof Number);
        assertEquals(12345L, ((Number) resultNum).longValue());

        // ----- JSON Boolean (true) -----
        String jsonTrue = "true";
        Object resultTrue = JsonParser.parse(jsonTrue, Object.class);
        assertEquals(Boolean.TRUE, resultTrue);

        // ----- JSON Null -----
        String jsonNull = "null";
        Object resultNull = JsonParser.parse(jsonNull, Object.class);
        assertNull(resultNull);
    }
}
