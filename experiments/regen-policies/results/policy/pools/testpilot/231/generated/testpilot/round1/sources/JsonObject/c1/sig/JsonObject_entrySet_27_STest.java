package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map.Entry;
import java.util.Iterator;

public class JsonObject_entrySet_27_STest {

    @Test
    public void testEntrySet() {
        // Create a JsonObject and populate it with a few entries of different key/value types
        JsonObject json = new JsonObject();
        json.put("alpha", 1);
        json.put("beta", "two");
        json.put(3, Boolean.TRUE);

        // Obtain the entry set
        Set<Entry<Object, Object>> entrySet = json.entrySet();

        // Verify the size matches the number of inserted entries
        assertEquals("Entry set size should be 3", 3, entrySet.size());

        // Verify that each expected key/value pair is present in the entry set
        boolean foundAlpha = false, foundBeta = false, foundThree = false;
        for (Entry<Object, Object> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                foundAlpha = true;
                assertEquals("Value for key 'alpha' should be 1", 1, e.getValue());
            } else if ("beta".equals(e.getKey())) {
                foundBeta = true;
                assertEquals("Value for key 'beta' should be 'two'", "two", e.getValue());
            } else if (Integer.valueOf(3).equals(e.getKey())) {
                foundThree = true;
                assertEquals("Value for key 3 should be Boolean.TRUE", Boolean.TRUE, e.getValue());
            }
        }
        assertTrue("Entry set should contain key 'alpha'", foundAlpha);
        assertTrue("Entry set should contain key 'beta'", foundBeta);
        assertTrue("Entry set should contain key 3", foundThree);

        // Remove an entry via the iterator and verify the underlying JsonObject reflects the change
        Iterator<Entry<Object, Object>> it = entrySet.iterator();
        while (it.hasNext()) {
            Entry<Object, Object> e = it.next();
            if ("alpha".equals(e.getKey())) {
                it.remove(); // remove the entry for 'alpha'
                break;
            }
        }
        assertFalse("JsonObject should no longer contain key 'alpha' after removal via entrySet iterator", json.containsKey("alpha"));
        assertEquals("JsonObject size should be 2 after removal", 2, json.size());

        // Add a new entry to the JsonObject and verify the same entry set view reflects it
        json.put("gamma", 42);
        boolean foundGamma = false;
        for (Entry<Object, Object> e : entrySet) {
            if ("gamma".equals(e.getKey())) {
                foundGamma = true;
                assertEquals("Value for key 'gamma' should be 42", 42, e.getValue());
            }
        }
        assertTrue("Entry set should reflect newly added entry 'gamma'", foundGamma);
    }
}
