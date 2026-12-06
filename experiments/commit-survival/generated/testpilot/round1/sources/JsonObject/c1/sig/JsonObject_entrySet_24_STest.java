package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;
import java.util.Iterator;

/**
 * Tests for {@link JsonObject#entrySet()}.
 */
public class JsonObject_entrySet_24_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a JsonObject and populate it with known entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("alpha", 42);
        jsonObject.put("beta", "gamma");

        // Act: obtain the entry set
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();

        // Assert: the set reflects the contents of the JsonObject
        assertEquals("Entry set size should match number of entries added", 2, entrySet.size());

        boolean foundAlpha = false;
        boolean foundBeta = false;
        for (Map.Entry<Object, Object> entry : entrySet) {
            if ("alpha".equals(entry.getKey())) {
                foundAlpha = true;
                assertEquals("Value for key 'alpha' should be 42", 42, entry.getValue());
            } else if ("beta".equals(entry.getKey())) {
                foundBeta = true;
                assertEquals("Value for key 'beta' should be 'gamma'", "gamma", entry.getValue());
            }
        }
        assertTrue("Entry set should contain key 'alpha'", foundAlpha);
        assertTrue("Entry set should contain key 'beta'", foundBeta);

        // Act & Assert: removing an entry via the iterator should remove it from the JsonObject as well
        Iterator<Map.Entry<Object, Object>> iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            Map.Entry<Object, Object> entry = iterator.next();
            if ("alpha".equals(entry.getKey())) {
                iterator.remove(); // remove the entry
            }
        }

        // After removal, JsonObject should no longer contain the removed key
        assertFalse("JsonObject should no longer contain key 'alpha' after removal via entrySet",
                jsonObject.containsKey("alpha"));
        // The remaining size should be 1 and contain only the 'beta' entry
        assertEquals("JsonObject size should be 1 after removal", 1, jsonObject.size());
        assertTrue("JsonObject should still contain key 'beta'", jsonObject.containsKey("beta"));
        assertEquals("Remaining value for 'beta' should be unchanged", "gamma", jsonObject.get("beta"));
    }
}
