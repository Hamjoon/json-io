package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SBDTest {

    @Test
    public void testReadValue() throws Exception {
        // ----- String -----
        JsonParser pString = new JsonParser(new FastReader(new StringReader("\"hello world\"")), null);
        Object rString = pString.readValue(Object.class);
        assertTrue(rString instanceof String);
        assertEquals("hello world", rString);

        // ----- Number (integer) -----
        JsonParser pNumber = new JsonParser(new FastReader(new StringReader("123")), null);
        Object rNumber = pNumber.readValue(Object.class);
        assertTrue(rNumber instanceof Number);
        assertEquals(123L, ((Number) rNumber).longValue());

        // ----- Boolean (true) -----
        JsonParser pTrue = new JsonParser(new FastReader(new StringReader("true")), null);
        Object rTrue = pTrue.readValue(Object.class);
        assertTrue(rTrue instanceof Boolean);
        assertEquals(Boolean.TRUE, rTrue);

        // ----- Boolean (false) -----
        JsonParser pFalse = new JsonParser(new FastReader(new StringReader("false")), null);
        Object rFalse = pFalse.readValue(Object.class);
        assertTrue(rFalse instanceof Boolean);
        assertEquals(Boolean.FALSE, rFalse);

        // ----- Null -----
        JsonParser pNull = new JsonParser(new FastReader(new StringReader("null")), null);
        Object rNull = pNull.readValue(Object.class);
        assertNull(rNull);

        // ----- JSON Object -----
        JsonParser pObject = new JsonParser(new FastReader(new StringReader("{\"x\":10,\"y\":\"test\"}")), null);
        Object rObject = pObject.readValue(Object.class);
        assertTrue(rObject instanceof JsonObject);
        JsonObject jo = (JsonObject) rObject;
        assertEquals(10L, ((Number) jo.get("x")).longValue());
        assertEquals("test", jo.get("y"));

        // ----- JSON Array -----
        JsonParser pArray = new JsonParser(new FastReader(new StringReader("[1,2,3]")), null);
        Object rArray = pArray.readValue(Object.class);
        assertTrue(rArray instanceof Object[]);
        Object[] arr = (Object[]) rArray;
        assertEquals(3, arr.length);
        assertEquals(1L, ((Number) arr[0]).longValue());
        assertEquals(2L, ((Number) arr[1]).longValue());
        assertEquals(3L, ((Number) arr[2]).longValue());
    }
}
