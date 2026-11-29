package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.AbstractMap;

import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_28_SBDTest {

    @Test
    public void testAsTwoArrays() throws Exception {
        // Arrange – create a JsonObject and populate it with a couple of entries.
        JsonObject jsonObject = new JsonObject();
        // JsonObject implements Map, so we can use put directly.
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);

        // Act – invoke asTwoArrays()
        Map.Entry<Object[], Object[]> entry = jsonObject.asTwoArrays();

        // Assert – the returned entry contains the expected keys and values.
        Object[] keys = entry.getKey();
        Object[] values = entry.getValue();

        assertNotNull("Keys array should not be null", keys);
        assertNotNull("Values array should not be null", values);
        assertEquals("There should be exactly two keys", 2, keys.length);
        assertEquals("There should be exactly two values", 2, values.length);

        // The order must match insertion order (LinkedHashMap semantics).
        assertArrayEquals("Keys should match the inserted order",
                new Object[]{"first", "second"}, keys);
        assertArrayEquals("Values should match the inserted order",
                new Object[]{1, 2}, values);

        // The internal jsonStore map must have been cleared after conversion.
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonStore = (Map<String, Object>) jsonStoreField.get(jsonObject);
        assertTrue("jsonStore should be empty after asTwoArrays()", jsonStore.isEmpty());

        // Subsequent calls should return the same arrays (no re‑creation).
        Map.Entry<Object[], Object[]> secondCall = jsonObject.asTwoArrays();
        assertSame("Subsequent call should return the same keys array instance",
                keys, secondCall.getKey());
        assertSame("Subsequent call should return the same values array instance",
                values, secondCall.getValue());
    }
}
