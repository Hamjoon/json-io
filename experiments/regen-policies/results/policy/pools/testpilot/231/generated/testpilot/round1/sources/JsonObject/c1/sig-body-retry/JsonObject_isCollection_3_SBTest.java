package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#isCollection()}.
 */
public class JsonObject_isCollection_3_SBTest {

    @Test
    public void testIsCollection() throws Exception {
        // 1. target is a Collection → true
        JsonObject coll = new JsonObject();
        setPrivateField(coll, "target", new ArrayList<>());
        assertTrue("A JsonObject wrapping a Collection should be reported as a collection",
                coll.isCollection());

        // 2. target is a Map → false
        JsonObject map = new JsonObject();
        setPrivateField(map, "target", Collections.singletonMap("k", "v"));
        assertFalse("A JsonObject wrapping a Map should not be reported as a collection",
                map.isCollection());

        // 3. items != null, keys == null, raw type is a non‑array class → true
        JsonObject objWithItems = new JsonObject();
        setPrivateField(objWithItems, "target", new Object()); // target not used for this case
        List<Object> dummyItems = new ArrayList<>();
        dummyItems.add("dummy");
        setPrivateField(objWithItems, "items", dummyItems);   // items != null
        // keys stays null (default)
        JsonObject spyNonArray = Mockito.spy(objWithItems);
        Mockito.doReturn(String.class).when(spyNonArray).getRawType(); // non‑array type
        assertTrue("When items are present and raw type is not an array, isCollection() should return true",
                spyNonArray.isCollection());

        // 4. same as above but raw type is an array → false
        JsonObject spyArray = Mockito.spy(objWithItems);
        Mockito.doReturn(String[].class).when(spyArray).getRawType(); // array type
        assertFalse("When items are present but raw type is an array, isCollection() should return false",
                spyArray.isCollection());

        // 5. none of the conditions met → false
        JsonObject plain = new JsonObject();
        setPrivateField(plain, "target", new Object());
        // items and keys remain null, raw type defaults to null (or Object)
        assertFalse("A plain JsonObject with no collection‑like characteristics should return false",
                plain.isCollection());
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
