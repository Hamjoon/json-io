package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Tests for {@link JsonObject#isCollection()}.
 */
public class JsonObject_isCollection_4_SBTest {

    @Test
    public void testIsCollection() {
        // 1. target is a Collection -> should be true
        JsonObject jo1 = new JsonObject();
        jo1.target = new ArrayList<>();
        assertTrue("When target is a Collection, isCollection() must return true", jo1.isCollection());

        // 2. contains $items, does NOT contain $keys, javaType is a non‑array class -> should be true
        JsonObject jo2 = new JsonObject();
        jo2.put("$items", new ArrayList<>());          // $items must be a Collection, not an array
        jo2.javaType = java.util.List.class;           // non‑array type
        assertTrue("When $items is present without $keys and javaType is not an array, isCollection() must return true", jo2.isCollection());

        // 3. contains $items, does NOT contain $keys, but javaType is an array -> should be false
        JsonObject jo3 = new JsonObject();
        jo3.put("$items", new Object[0]);               // $items present (array)
        jo3.javaType = String[].class;                 // array type
        assertFalse("When $items is present but javaType is an array, isCollection() must return false", jo3.isCollection());

        // 4. No collection indicators at all -> should be false
        JsonObject jo4 = new JsonObject();
        assertFalse("When neither target nor $items are present, isCollection() must return false", jo4.isCollection());
    }
}
