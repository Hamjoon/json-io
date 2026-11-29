package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#getItems()}.
 *
 * <p>
 * The {@code JsonObject#getItems()} method is used internally by the
 * {@code json-io} library during serialization.  Before an object is
 * serialized the internal {@code items} array is {@code null}.  The
 * serialization process populates this array with {@code Map.Entry}
 * objects representing the key/value pairs in the {@code JsonObject}.
 * </p>
 *
 * <p>
 * This test verifies both states:
 * <ul>
 *   <li>Before serialization the {@code items} array is {@code null}.</li>
 *   <li>After serialization the array is non‑null, has the correct length,
 *       and contains the expected {@code Map.Entry} objects in insertion order.</li>
 * </ul>
 * </p>
 */
public class JsonObject_getItems_5_STest {

    @Test
    public void testGetItemsBeforeAndAfterSerialization() {
        // ------------------------------------------------------------
        // Arrange: create a JsonObject and populate it with known entries.
        // ------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("alpha", 42);
        jsonObject.put("beta", "delta");

        // ------------------------------------------------------------
        // Act & Assert: before serialization the internal items array is null.
        // ------------------------------------------------------------
        Object[] itemsBefore = jsonObject.getItems();
        assertNull("items array should be null before serialization", itemsBefore);

        // ------------------------------------------------------------
        // Act: serialize the JsonObject – this forces json-io to populate
        // the internal items array.
        // ------------------------------------------------------------
        JsonWriter.objectToJson(jsonObject);   // result is not needed, we only care about side‑effects

        // ------------------------------------------------------------
        // Act: retrieve the items array after serialization.
        // ------------------------------------------------------------
        Object[] itemsAfter = jsonObject.getItems();

        // ------------------------------------------------------------
        // Assert: the array should now be non‑null and contain exactly two entries.
        // ------------------------------------------------------------
        assertNotNull("items array should be populated after serialization", itemsAfter);
        assertEquals("Unexpected number of items returned", 2, itemsAfter.length);

        // ------------------------------------------------------------
        // Build the expected entries (in insertion order).
        // ------------------------------------------------------------
        Map.Entry<String, Object> expectedFirst = new AbstractMap.SimpleEntry<>("alpha", 42);
        Map.Entry<String, Object> expectedSecond = new AbstractMap.SimpleEntry<>("beta", "delta");

        // ------------------------------------------------------------
        // Verify each element is a Map.Entry and matches the expected key/value.
        // ------------------------------------------------------------
        assertTrue("First element is not a Map.Entry", itemsAfter[0] instanceof Map.Entry);
        assertTrue("Second element is not a Map.Entry", itemsAfter[1] instanceof Map.Entry);

        @SuppressWarnings("unchecked")
        Map.Entry<String, Object> actualFirst = (Map.Entry<String, Object>) itemsAfter[0];
        @SuppressWarnings("unchecked")
        Map.Entry<String, Object> actualSecond = (Map.Entry<String, Object>) itemsAfter[1];

        assertEquals("First entry does not match expected", expectedFirst, actualFirst);
        assertEquals("Second entry does not match expected", expectedSecond, actualSecond);
    }
}
