package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class JsonObject_getValue_11_STest {

    @Test
    public void testGetValue() {
        // ----- primitive value -----
        JsonObject primitiveObj = new JsonObject();
        primitiveObj.setValue("hello world");
        assertEquals("hello world", primitiveObj.getValue());

        // ----- map value -----
        Map<String, Object> map = new HashMap<>();
        map.put("int", 42);
        map.put("str", "value");
        JsonObject mapObj = new JsonObject();
        mapObj.setValue(map);
        // getValue should return the exact same map instance
        assertSame(map, mapObj.getValue());
        // and the contents must be unchanged
        assertEquals(42, ((Map<?, ?>) mapObj.getValue()).get("int"));
        assertEquals("value", ((Map<?, ?>) mapObj.getValue()).get("str"));

        // ----- list value -----
        List<Integer> list = Arrays.asList(1, 2, 3);
        JsonObject listObj = new JsonObject();
        listObj.setValue(list);
        // getValue should return the exact same list instance
        assertSame(list, listObj.getValue());
        // verify list contents
        assertEquals(Arrays.asList(1, 2, 3), listObj.getValue());
    }
}
