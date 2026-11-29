package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests for {@link JsonObject#values()}.
 */
public class JsonObject_values_26_STest {

    @Test
    public void testValues() {
        // Arrange: create a JsonObject with a known insertion order
        JsonObject json = new JsonObject();
        json.put("first", 42);
        json.put("second", "hello");
        json.put("third", null);

        // Act: obtain the values collection
        Collection<Object> values = json.values();

        // Assert: the collection contains exactly the inserted values in insertion order
        assertThat(values, Matchers.contains(42, "hello", null));

        // Also verify that the collection reports the correct size
        assertEquals(3, values.size());

        // Remove a value via the collection view and verify the underlying JsonObject is updated
        boolean removed = values.remove("hello");
        assertTrue("The value \"hello\" should be removable via the collection view", removed);
        assertFalse("JsonObject should no longer contain key \"second\" after removal", json.containsKey("second"));
        assertEquals(2, json.size());

        // Verify the remaining values reflect the removal
        assertThat(values, Matchers.contains(42, null));
    }
}
