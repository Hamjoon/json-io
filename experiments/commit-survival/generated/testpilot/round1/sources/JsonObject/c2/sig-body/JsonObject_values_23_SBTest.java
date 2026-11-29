package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;

public class JsonObject_values_23_SBTest {

    @Test
    public void testValues() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject json = new JsonObject();
        json.put("key1", 10);
        json.put("key2", "value");
        json.put("key3", null);

        // Act: retrieve the values collection
        Collection<Object> values = json.values();

        // Assert: the collection contains exactly the values we put in
        assertEquals("Expected three values in the collection", 3, values.size());
        assertTrue("Collection should contain the integer 10", values.contains(10));
        assertTrue("Collection should contain the string \"value\"", values.contains("value"));
        assertTrue("Collection should contain a null value", values.contains(null));

        // Modify the JsonObject after obtaining the collection and verify the view updates
        json.put("key4", true);
        assertEquals("After adding another entry, collection size should be four", 4, values.size());
        assertTrue("Collection should now contain the Boolean true", values.contains(true));
    }
}
