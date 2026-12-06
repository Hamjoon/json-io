package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class ObjectResolver_traverseArray_5_SBDTest {

    /**
     * Simple scenario: a String[] array with three elements.
     * <ul>
     *   <li>first element is a normal string – should be copied as‑is</li>
     *   <li>second element is an empty string – because the component type is {@code String},
     *       the special “empty‑string‑means‑null” rule does NOT apply, so the empty string
     *       must stay in the array</li>
     *   <li>third element is {@code null} – must stay {@code null}</li>
     * </ul>
     * After {@code traverseArray} the backing {@code JsonObject} must be cleared.
     */
    @Test
    public void testTraverseArray() {
        // --- arrange ---------------------------------------------------------
        // target array that will receive the values
        String[] target = new String[3];

        // JsonObject that mimics the internal representation used by ObjectResolver
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        jsonObj.setJsonArray(new Object[] { "hello", "", null }); // three items

        // a thin wrapper exposing the protected method
        TestResolver resolver = new TestResolver();

        // --- act -------------------------------------------------------------
        resolver.invokeTraverseArray(jsonObj);

        // --- assert ----------------------------------------------------------
        // 0 – normal string copied
        assertEquals("hello", target[0]);

        // 1 – empty string stays (component type is String, so rule does not apply)
        assertEquals("", target[1]);

        // 2 – null stays null
        assertNull(target[2]);

        // JsonObject must be cleared (its internal array reference removed)
        assertNull(jsonObj.getJsonArray(), "JsonObject should have cleared its json array after traversal");
    }

    /** Helper subclass that makes the protected {@code traverseArray} method public for testing. */
    private static class TestResolver extends ObjectResolver {
        public void invokeTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }
    }
}
