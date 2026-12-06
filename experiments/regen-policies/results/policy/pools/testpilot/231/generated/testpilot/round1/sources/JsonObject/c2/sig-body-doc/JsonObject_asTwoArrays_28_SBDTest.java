package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#asTwoArrays()}.
 */
public class JsonObject_asTwoArrays_28_SBDTest {

    @Test
    public void testAsTwoArrays() throws Exception {
        // -------------------------------------------------
        // 1) Normal conversion: jsonStore populated, keys/items null
        // -------------------------------------------------
        JsonObject jo = new JsonObject();

        // Populate the private jsonStore field via reflection
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        jsonStoreField.set(jo, map);

        // Ensure keys and items are null
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jo, null);
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jo, null);

        // Invoke the method under test
        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        // Verify that the returned arrays contain the expected data
        assertArrayEquals(new Object[]{"a", "b"}, entry.getKey());
        assertArrayEquals(new Object[]{1, 2}, entry.getValue());

        // Verify that jsonStore has been cleared as a side‑effect
        @SuppressWarnings("unchecked")
        Map<?, ?> afterStore = (Map<?, ?>) jsonStoreField.get(jo);
        assertTrue("jsonStore should be empty after conversion", afterStore.isEmpty());

        // -------------------------------------------------
        // 2) Validation: mismatched keys/items should throw JsonIoException
        // -------------------------------------------------
        // Set only keys (items stays null) to trigger the validation path
        keysField.set(jo, new Object[]{"x"});
        itemsField.set(jo, null);

        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException due to unbalanced keys/items");
        } catch (JsonIoException e) {
            // The exception message should contain the expected hint
            assertThat(e.getMessage(), Matchers.containsString("@keys or @items cannot be empty"));
        }

        // -------------------------------------------------
        // 3) Validation: different array lengths should also throw
        // -------------------------------------------------
        // Prepare balanced but different‑length arrays
        keysField.set(jo, new Object[]{"k1", "k2"});
        itemsField.set(jo, new Object[]{"v1"}); // shorter

        try {
            jo.asTwoArrays();
            fail("Expected JsonIoException due to mismatched array lengths");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("@keys and @items must be same length"));
        }
    }
}
