package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_isCollection_3_STest {

    /**
     * Helper that creates a {@link JsonObject} and assigns the supplied value.
     *
     * @param value the value to be wrapped
     * @return a JsonObject whose internal value is {@code value}
     */
    private static JsonObject wrap(Object value) {
        JsonObject jo = new JsonObject();   // JsonObject only has a no‑arg constructor
        jo.setValue(value);                 // set the underlying value explicitly
        return jo;
    }

    @Test
    public void testIsCollection() {
        // A List should be recognised as a collection
        List<Integer> list = Arrays.asList(1, 2, 3);
        JsonObject listObj = wrap(list);
        assertTrue("JsonObject wrapping a List must report isCollection() == true",
                listObj.isCollection());

        // A Set should also be recognised as a collection
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        JsonObject setObj = wrap(set);
        assertTrue("JsonObject wrapping a Set must report isCollection() == true",
                setObj.isCollection());

        // An array should be recognised as a collection as well
        int[] array = new int[] { 4, 5, 6 };
        JsonObject arrayObj = wrap(array);
        assertTrue("JsonObject wrapping an array must report isCollection() == true",
                arrayObj.isCollection());

        // A Map is NOT a collection
        Map<String, String> map = Collections.singletonMap("key", "value");
        JsonObject mapObj = wrap(map);
        assertFalse("JsonObject wrapping a Map must report isCollection() == false",
                mapObj.isCollection());

        // A plain scalar (String) is NOT a collection
        JsonObject stringObj = wrap("just a string");
        assertFalse("JsonObject wrapping a scalar must report isCollection() == false",
                stringObj.isCollection());
    }
}
