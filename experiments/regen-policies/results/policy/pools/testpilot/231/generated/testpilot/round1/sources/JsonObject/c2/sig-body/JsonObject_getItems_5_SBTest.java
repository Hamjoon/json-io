package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getItems_5_SBTest {

    @Test
    public void testGetItems() {
        // Arrange: create a JsonObject and set its internal items array
        JsonObject jsonObject = new JsonObject();
        Object[] expected = new Object[] {"alpha", 123, Boolean.TRUE, null};
        // The JsonObject class in json‑io exposes the 'items' field as package‑private,
        // so we can assign it directly in the same package.
        jsonObject.items = expected;

        // Act: retrieve the items via the public getter
        Object[] actual = jsonObject.getItems();

        // Assert: the returned array should be the same instance and contain the same elements
        assertSame("getItems should return the exact array instance stored in the object", expected, actual);
        assertArrayEquals("The contents of the returned array should match the expected values", expected, actual);
    }
}
