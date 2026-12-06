package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonObject_values_23_SBTest {

    @Test
    public void testValues() {
        // Create a JsonObject and populate it with several entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("one", 1);
        jsonObject.put("two", "second");
        jsonObject.put("three", true);

        // Retrieve the values collection
        Collection<Object> values = jsonObject.values();

        // Verify the collection size matches the number of entries added
        assertEquals(3, values.size());

        // Verify the collection contains exactly the inserted values in insertion order
        assertThat(values, Matchers.contains(1, "second", true));

        // Verify individual contains checks work as expected
        assertTrue(values.contains(1));
        assertTrue(values.contains("second"));
        assertTrue(values.contains(Boolean.TRUE));

        // Remove an entry from the JsonObject and ensure the values collection reflects the change
        jsonObject.remove("two");
        assertEquals(2, values.size());
        assertFalse(values.contains("second"));

        // Add a new entry and verify the values collection updates accordingly
        jsonObject.put("four", 4.5);
        assertEquals(3, values.size());
        assertTrue(values.contains(4.5));
    }
}
