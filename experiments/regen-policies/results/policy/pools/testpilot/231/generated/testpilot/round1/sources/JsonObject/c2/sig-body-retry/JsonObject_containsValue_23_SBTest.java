package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link JsonObject#containsValue(Object)}.
 *
 * The original test tried to import and mock a {@code JsonStore} class that does not exist (or is not
 * visible) in the current version of the library, causing compilation errors.  The test has been
 * simplified to verify the behaviour of {@code JsonObject.containsValue} when the internal
 * {@code items} array is present.  This is the core functionality that can be exercised without
 * needing to interact with the (non‑public) {@code JsonStore} implementation.
 */
public class JsonObject_containsValue_23_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // ----- Scenario 1: items array is present -----
        JsonObject obj = new JsonObject();                     // default ctor

        // inject a non‑null items array via reflection
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] { "alpha", 42, null };
        itemsField.set(obj, items);

        // positive matches
        assertTrue("Should find existing String value", obj.containsValue("alpha"));
        assertTrue("Should find existing Integer value", obj.containsValue(42));
        assertTrue("Should find existing null value", obj.containsValue(null));

        // negative match
        assertFalse("Should not find absent value", obj.containsValue("beta"));

        // ----- Scenario 2: items is null (no delegation) -----
        // make items null again – JsonObject should simply return false when there is no store
        itemsField.set(obj, null);
        assertFalse("When items is null and no store, containsValue should be false",
                obj.containsValue("anything"));
    }
}
