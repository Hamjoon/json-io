package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#getValue()}.
 */
public class JsonObject_getValue_10_STest {

    @Test
    public void testGetValue() {
        // Test with a simple scalar value
        String expectedString = "hello world";
        JsonObject stringWrapper = new JsonObject(expectedString);
        assertEquals("The returned value should be the original string", expectedString, stringWrapper.getValue());

        // Test with a complex object (a map) to ensure the reference is preserved
        Map<String, Integer> expectedMap = new HashMap<>();
        expectedMap.put("one", 1);
        expectedMap.put("two", 2);
        JsonObject mapWrapper = new JsonObject(expectedMap);
        assertSame("The returned value should be the exact same map instance", expectedMap, mapWrapper.getValue());
    }
}
