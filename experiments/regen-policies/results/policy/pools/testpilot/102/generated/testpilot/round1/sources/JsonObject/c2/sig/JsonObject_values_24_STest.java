package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonObject#values()}.
 */
public class JsonObject_values_24_STest {

    @Test
    public void testValues() {
        // Arrange – create a JsonObject and populate it with several entries
        JsonObject json = new JsonObject();
        json.put("a", 1);
        json.put("b", "two");
        json.put("c", null);

        // Act – obtain the live view of the values collection
        Collection<Object> values = json.values();

        // Assert – the collection reflects the current map contents
        assertEquals("Initial size should be 3", 3, values.size());
        assertThat("Values should contain the three inserted objects (any order)",
                values, Matchers.containsInAnyOrder(1, "two", null));

        // Add a new entry and verify the live view updates automatically
        json.put("d", true);
        assertEquals("Size should increase after adding an entry", 4, values.size());
        assertTrue("Values collection should now contain the newly added element", values.contains(true));

        // Remove an entry from the map and verify the view shrinks accordingly
        json.remove("b");
        assertEquals("Size should decrease after removing an entry", 3, values.size());
        assertFalse("Removed value should no longer be present", values.contains("two"));

        // Mutate the values collection directly and ensure the underlying map reflects the change
        values.remove(1); // removes the entry with key "a"
        assertFalse("Underlying map should no longer contain key 'a' after removal via values view", json.containsKey("a"));
        assertEquals("Map size should reflect the removal performed through the values view", 2, json.size());
    }
}
