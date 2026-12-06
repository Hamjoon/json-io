package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() {
        // Use a concrete JsonObject (a JsonValue that can hold key/value pairs)
        JsonObject parent = new JsonObject();

        // Create a child JsonValue using the factory method
        JsonValue child = JsonValue.of(42);
        parent.put("answer", child);

        // Verify that the parent is not empty before clearing
        assertFalse("Parent should not be empty before clear()", parent.isEmpty());
        assertNotNull("Child should be retrievable before clear()", parent.get("answer"));
        assertEquals("Stored child value should be 42", 42, parent.get("answer").getValue());

        // Perform the clear operation
        parent.clear();

        // After clear the JsonValue should be empty and its internal value should be null
        assertTrue("Parent should be empty after clear()", parent.isEmpty());
        assertNull("Internal value should be null after clear()", parent.getValue());

        // The previously stored child should no longer be accessible
        assertNull("Child should not be retrievable after clear()", parent.get("answer"));

        // Verify that the JsonValue can be reused after clear
        JsonValue newChild = JsonValue.of("reused");
        parent.put("newKey", newChild);
        assertFalse("Parent should not be empty after adding new entry", parent.isEmpty());
        assertEquals("New child value should be 'reused'", "reused", parent.get("newKey").getValue());
    }
}
