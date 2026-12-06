package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_isCollection_3_STest {

    @Test
    public void testIsCollection() {
        // A List should be recognised as a collection
        List<Integer> list = Arrays.asList(1, 2, 3);
        JsonObject listObj = new JsonObject();
        listObj.setValue(list);
        assertTrue("JsonObject wrapping a List must report isCollection() == true", listObj.isCollection());

        // A Set should also be recognised as a collection
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        JsonObject setObj = new JsonObject();
        setObj.setValue(set);
        assertTrue("JsonObject wrapping a Set must report isCollection() == true", setObj.isCollection());

        // A Map is NOT a collection
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        JsonObject mapObj = new JsonObject();
        mapObj.setValue(map);
        assertFalse("JsonObject wrapping a Map must report isCollection() == false", mapObj.isCollection());

        // A primitive (String) is also NOT a collection
        JsonObject stringObj = new JsonObject();
        stringObj.setValue("hello");
        assertFalse("JsonObject wrapping a String must report isCollection() == false", stringObj.isCollection());
    }
}
