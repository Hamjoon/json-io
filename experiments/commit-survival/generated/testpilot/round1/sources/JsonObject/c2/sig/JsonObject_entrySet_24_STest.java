package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;
import java.util.Iterator;

public class JsonObject_entrySet_24_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a JsonObject and populate it with known entries
        JsonObject json = new JsonObject();
        json.put("alpha", 10);
        json.put("beta", "twenty");
        json.put("gamma", true);

        // Act: obtain the entry set view
        Set<Map.Entry<Object, Object>> entrySet = json.entrySet();

        // Assert: the entry set reflects the correct size and contents
        assertEquals("Entry set size should match number of entries added", 3, entrySet.size());

        // Verify each expected key/value pair is present
        boolean foundAlpha = false, foundBeta = false, foundGamma = false;
        for (Map.Entry<Object, Object> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                foundAlpha = true;
                assertEquals("Value for key 'alpha' should be 10", 10, e.getValue());
            } else if ("beta".equals(e.getKey())) {
                foundBeta = true;
                assertEquals("Value for key 'beta' should be 'twenty'", "twenty", e.getValue());
            } else if ("gamma".equals(e.getKey())) {
                foundGamma = true;
                assertEquals("Value for key 'gamma' should be true", true, e.getValue());
            } else {
                fail("Unexpected key found in entry set: " + e.getKey());
            }
        }
        assertTrue("Entry set should contain key 'alpha'", foundAlpha);
        assertTrue("Entry set should contain key 'beta'", foundBeta);
        assertTrue("Entry set should contain key 'gamma'", foundGamma);

        // Modify a value via the entry and verify the underlying JsonObject reflects the change
        for (Map.Entry<Object, Object> e : entrySet) {
            if ("beta".equals(e.getKey())) {
                e.setValue("changed");
                break;
            }
        }
        assertEquals("Changed value should be reflected in the JsonObject", "changed", json.get("beta"));

        // Remove an entry via the iterator and verify it disappears from the JsonObject
        Iterator<Map.Entry<Object, Object>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Object, Object> e = it.next();
            if ("gamma".equals(e.getKey())) {
                it.remove(); // remove from the view
                break;
            }
        }
        assertNull("Removed key 'gamma' should no longer be present in JsonObject", json.get("gamma"));
        assertEquals("Entry set size should decrease after removal", 2, entrySet.size());
    }
}
