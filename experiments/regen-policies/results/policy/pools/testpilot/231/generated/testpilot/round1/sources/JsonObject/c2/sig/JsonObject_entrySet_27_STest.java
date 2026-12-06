package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;

/**
 * Tests for {@link JsonObject#entrySet()}.
 */
public class JsonObject_entrySet_27_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a JsonObject and populate it with known key/value pairs
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("intKey", 123);
        jsonObject.put("stringKey", "abc");
        jsonObject.put("nullKey", null);

        // Act: obtain the entry set
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();

        // Assert: the entry set is not null and contains exactly three entries
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet should contain three entries", 3, entrySet.size());

        // Verify that each expected key is present with the correct value
        boolean intFound = false;
        boolean stringFound = false;
        boolean nullFound = false;

        for (Map.Entry<Object, Object> entry : entrySet) {
            Object key = entry.getKey();
            Object value = entry.getValue();

            if ("intKey".equals(key)) {
                intFound = true;
                assertEquals("Value for intKey should be 123", 123, value);
                // Mutate the entry and verify the underlying JsonObject reflects the change
                entry.setValue(999);
                assertEquals("JsonObject should reflect mutated value for intKey", 999, jsonObject.get("intKey"));
            } else if ("stringKey".equals(key)) {
                stringFound = true;
                assertEquals("Value for stringKey should be \"abc\"", "abc", value);
            } else if ("nullKey".equals(key)) {
                nullFound = true;
                assertNull("Value for nullKey should be null", value);
            } else {
                fail("Unexpected key found in entrySet: " + key);
            }
        }

        assertTrue("intKey entry should be present", intFound);
        assertTrue("stringKey entry should be present", stringFound);
        assertTrue("nullKey entry should be present", nullFound);
    }
}
