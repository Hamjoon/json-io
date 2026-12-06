package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_isCollection_4_STest {

    @Test
    public void testIsCollection() {
        // A collection (ArrayList) should be reported as a collection
        List<String> list = new ArrayList<>(Arrays.asList("a", "b", "c"));
        JsonObject collectionWrapper = new JsonObject();
        collectionWrapper.setValue(list);
        assertTrue("JsonObject wrapping a List must report isCollection() == true",
                collectionWrapper.isCollection());

        // A map should NOT be reported as a collection
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        JsonObject mapWrapper = new JsonObject();
        mapWrapper.setValue(map);
        assertFalse("JsonObject wrapping a Map must report isCollection() == false",
                mapWrapper.isCollection());

        // A plain scalar (String) should also NOT be reported as a collection
        JsonObject scalarWrapper = new JsonObject();
        scalarWrapper.setValue("just a string");
        assertFalse("JsonObject wrapping a scalar must report isCollection() == false",
                scalarWrapper.isCollection());
    }
}
