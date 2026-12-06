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
        // Arrange: create a JsonObject and populate it with a few entries.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("intKey", 42);
        jsonObject.put("stringKey", "hello");
        jsonObject.put("nullKey", null);

        // Act: retrieve the collection of values.
        Collection<Object> values = jsonObject.values();

        // Assert: the collection is not null and contains exactly the values we put in.
        assertNotNull("values() should not return null", values);
        assertEquals("values() should contain three elements", 3, values.size());

        // The order of values is not guaranteed, so we use a matcher that ignores order.
        assertThat("values() should contain the expected elements",
                values,
                Matchers.containsInAnyOrder(42, "hello", null));
    }
}
