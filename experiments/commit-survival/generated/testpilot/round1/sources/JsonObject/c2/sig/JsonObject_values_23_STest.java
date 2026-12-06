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
public class JsonObject_values_23_STest {

    @Test
    public void testValues() {
        // Arrange: create a JsonObject and populate it with several entries.
        JsonObject json = new JsonObject();
        json.put("first", 10);
        json.put("second", "hello");
        json.put("third", null);

        // Act: obtain the values collection.
        Collection<Object> values = json.values();

        // Assert: the collection reflects the inserted values in insertion order.
        assertEquals("Unexpected number of values", 3, values.size());
        assertThat("Values collection does not contain the expected elements in order",
                values, Matchers.contains(10, "hello", null));

        // Modify the underlying JsonObject and verify the view updates accordingly.
        json.remove("second");
        assertEquals("Values collection should shrink after removal", 2, values.size());
        assertThat("Values collection after removal does not match expected order",
                values, Matchers.contains(10, null));
    }
}
