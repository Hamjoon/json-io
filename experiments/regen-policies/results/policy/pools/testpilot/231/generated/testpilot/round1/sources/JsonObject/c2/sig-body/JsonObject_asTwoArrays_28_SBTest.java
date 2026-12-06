package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.AbstractMap;

/**
 * Tests for {@link JsonObject#asTwoArrays()}.
 */
public class JsonObject_asTwoArrays_28_SBTest {

    @Test
    public void testAsTwoArrays() throws Exception {
        // ------------------------------------------------------------
        // 1) Normal case: jsonStore populated, keys/items null, not a reference.
        // ------------------------------------------------------------
        JsonObject normal = new JsonObject();

        // Populate the internal jsonStore map via reflection.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        Map<Object, Object> store = new LinkedHashMap<>();
        store.put("first", 1);
        store.put("second", "two");
        store.put("third", true);
        storeField.set(normal, store);

        // Ensure keys/items are null (they are by default, but set explicitly).
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        keysField.set(normal, null);
        itemsField.set(normal, null);

        // Call asTwoArrays()
        Map.Entry<Object[], Object[]> result = normal.asTwoArrays();

        // Verify the returned arrays contain the same data in insertion order.
        Object[] expectedKeys = {"first", "second", "third"};
        Object[] expectedValues = {1, "two", true};

        assertArrayEquals("Keys array does not match", expectedKeys, result.getKey());
        assertArrayEquals("Values array does not match", expectedValues, result.getValue());

        // After conversion the internal jsonStore must be cleared.
        Map<?, ?> clearedStore = (Map<?, ?>) storeField.get(normal);
        assertTrue("jsonStore should be empty after asTwoArrays()", clearedStore.isEmpty());

        // The internal fields keys/items must now reference the newly created arrays.
        assertSame("Internal keys field should be the same array returned", result.getKey(),
                keysField.get(normal));
        assertSame("Internal items field should be the same array returned", result.getValue(),
                itemsField.get(normal));

        // ------------------------------------------------------------
        // 2) Validation: keys null, items non‑null -> JsonIoException
        // ------------------------------------------------------------
        JsonObject missingKeys = new JsonObject();
        keysField.set(missingKeys, null);
        itemsField.set(missingKeys, new Object[]{"value"});
        try {
            missingKeys.asTwoArrays();
            fail("Expected JsonIoException when keys are null but items are present");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("@keys or @items cannot be empty if the other is not empty"));
        }

        // ------------------------------------------------------------
        // 3) Validation: keys and items of different lengths -> JsonIoException
        // ------------------------------------------------------------
        JsonObject mismatched = new JsonObject();
        keysField.set(mismatched, new Object[]{"k1", "k2"});
        itemsField.set(mismatched, new Object[]{"v1"});
        try {
            mismatched.asTwoArrays();
            fail("Expected JsonIoException when keys and items lengths differ");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("@keys and @items must be same length"));
        }
    }
}
