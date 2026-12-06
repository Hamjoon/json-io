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
        // Arrange: create a JsonObject and populate it with a variety of values
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("intKey", 42);
        jsonObject.put("stringKey", "hello");
        jsonObject.put("nullKey", null);
        jsonObject.put("booleanKey", true);

        // Act: retrieve the collection of values
        Collection<Object> values = jsonObject.values();

        // Assert: the collection contains exactly the values we put in, regardless of order
        assertEquals("Expected four values in the collection", 4, values.size());
        assertThat(values, Matchers.containsInAnyOrder(42, "hello", null, true));

        // Additionally, ensure the collection is backed by the JsonObject (modifying it reflects in the map)
        values.remove("hello");
        assertFalse("The map should no longer contain the removed value", jsonObject.containsValue("hello"));
        assertEquals("Size should decrease after removal", 3, jsonObject.size());
    }
}
