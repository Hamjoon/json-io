package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_26_SBDTest {

    @Test
    public void testAsTwoArrays() throws Exception {
        // ------------------------------------------------------------
        // 1) Normal path – jsonStore is converted to parallel arrays
        // ------------------------------------------------------------
        JsonObject obj = new JsonObject();
        obj.put("first", 10);
        obj.put("second", "value");

        Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();

        // Expected order is insertion order (LinkedHashMap semantics)
        Object[] expectedKeys = new Object[]{"first", "second"};
        Object[] expectedValues = new Object[]{10, "value"};

        assertArrayEquals("Keys array does not match expected order", expectedKeys, entry.getKey());
        assertArrayEquals("Values array does not match expected order", expectedValues, entry.getValue());

        // jsonStore must be cleared after the conversion
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> jsonStore = (Map<?, ?>) storeField.get(obj);
        assertTrue("jsonStore should be empty after asTwoArrays()", jsonStore.isEmpty());

        // Subsequent call should return the same array instances (no side‑effects)
        Map.Entry<Object[], Object[]> entry2 = obj.asTwoArrays();
        assertSame("Keys array instance should be reused", entry.getKey(), entry2.getKey());
        assertSame("Values array instance should be reused", entry.getValue(), entry2.getValue());

        // ------------------------------------------------------------
        // 2) Error path – keys present but items missing
        // ------------------------------------------------------------
        JsonObject broken = new JsonObject();
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        keysField.set(broken, new Object[]{"onlyKey"});
        itemsField.set(broken, null);

        try {
            broken.asTwoArrays();
            fail("Expected JsonIoException because @keys is set while @items is null");
        } catch (JsonIoException e) {
            assertEquals("@keys or @items cannot be empty if the other is not empty", e.getMessage());
        }

        // ------------------------------------------------------------
        // 3) Error path – keys and items arrays of different length
        // ------------------------------------------------------------
        JsonObject mismatched = new JsonObject();
        keysField.set(mismatched, new Object[]{"k1", "k2"});
        itemsField.set(mismatched, new Object[]{"v1"});
        try {
            mismatched.asTwoArrays();
            fail("Expected JsonIoException because @keys and @items lengths differ");
        } catch (JsonIoException e) {
            assertEquals("@keys and @items must be same length", e.getMessage());
        }
    }
}
