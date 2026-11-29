package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;

public class JsonObject_entrySet_25_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a JsonObject and populate it with diverse key/value types
        JsonObject json = new JsonObject();
        json.put("alpha", 1);
        json.put("beta", "two");
        json.put(3, Boolean.TRUE);

        // Act: obtain the entry set
        Set<Map.Entry<Object, Object>> entrySet = json.entrySet();

        // Assert: the entry set reflects all entries
        assertEquals("Entry set size should match number of entries", 3, entrySet.size());

        // Verify each expected entry is present (order is not guaranteed)
        assertThat(entrySet, Matchers.containsInAnyOrder(
                Matchers.<Map.Entry<Object, Object>>hasProperty("key", Matchers.is((Object) "alpha")),
                Matchers.<Map.Entry<Object, Object>>hasProperty("key", Matchers.is((Object) "beta")),
                Matchers.<Map.Entry<Object, Object>>hasProperty("key", Matchers.is((Object) 3))
        ));

        // Verify values via the entries
        for (Map.Entry<Object, Object> entry : entrySet) {
            Object key = entry.getKey();
            if ("alpha".equals(key)) {
                assertEquals(1, entry.getValue());
            } else if ("beta".equals(key)) {
                assertEquals("two", entry.getValue());
            } else if (Integer.valueOf(3).equals(key)) {
                assertEquals(Boolean.TRUE, entry.getValue());
            } else {
                fail("Unexpected key in entry set: " + key);
            }
        }

        // Modify a value through the entry and ensure the JsonObject reflects the change
        for (Map.Entry<Object, Object> entry : entrySet) {
            if ("alpha".equals(entry.getKey())) {
                entry.setValue(42);
                break;
            }
        }
        assertEquals("Modified value should be reflected in the JsonObject", 42, json.get("alpha"));

        // Remove an entry via the entry set iterator and verify removal from JsonObject
        Iterator<Map.Entry<Object, Object>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Object, Object> e = it.next();
            if ("beta".equals(e.getKey())) {
                it.remove();
                break;
            }
        }
        assertFalse("Key 'beta' should no longer be present after removal", json.containsKey("beta"));
        assertEquals("Entry set size should decrease after removal", 2, json.entrySet().size());
    }
}
