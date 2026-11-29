package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() {
        // Create a JsonValue and populate it with a child entry
        JsonValue parent = new JsonValue();
        JsonValue child = new JsonValue(42);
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
        JsonValue newChild = new JsonValue("reused");
        parent.put("newKey", newChild);
        assertFalse("Parent should not be empty after adding new entry", parent.isEmpty());
        assertEquals("New child value should be 'reused'", "reused", parent.get("newKey").getValue());
    }
}
