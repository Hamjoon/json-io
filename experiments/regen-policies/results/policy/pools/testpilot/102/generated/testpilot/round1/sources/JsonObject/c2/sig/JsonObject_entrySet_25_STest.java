package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;
import java.util.Iterator;

public class JsonObject_entrySet_25_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a JsonObject and populate it
        JsonObject json = new JsonObject();
        json.put("alpha", 10);
        json.put("beta", "twenty");
        json.put("gamma", true);

        // Act: obtain the entry set
        Set<Map.Entry<Object, Object>> entrySet = json.entrySet();

        // Assert: entry set reflects all entries
        assertEquals("Entry set size should match map size", 3, entrySet.size());

        // Verify each expected key/value pair is present
        boolean foundAlpha = false, foundBeta = false, foundGamma = false;
        for (Map.Entry<Object, Object> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                foundAlpha = true;
                assertEquals(10, e.getValue());
            } else if ("beta".equals(e.getKey())) {
                foundBeta = true;
                assertEquals("twenty", e.getValue());
            } else if ("gamma".equals(e.getKey())) {
                foundGamma = true;
                assertEquals(true, e.getValue());
            }
        }
        assertTrue("Entry set should contain key 'alpha'", foundAlpha);
        assertTrue("Entry set should contain key 'beta'", foundBeta);
        assertTrue("Entry set should contain key 'gamma'", foundGamma);

        // Modify a value via the entry and verify the underlying JsonObject changes
        for (Map.Entry<Object, Object> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                e.setValue(99);
                break;
            }
        }
        assertEquals("Modification via entrySet should reflect in JsonObject", 99, json.get("alpha"));

        // Remove an entry via the iterator and verify the map updates
        Iterator<Map.Entry<Object, Object>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Object, Object> e = it.next();
            if ("beta".equals(e.getKey())) {
                it.remove();
                break;
            }
        }
        assertNull("Removed key should no longer be present in JsonObject", json.get("beta"));
        assertEquals("Entry set size should decrease after removal", 2, entrySet.size());
    }
}
