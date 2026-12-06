package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

public class JsonObject_asTwoArrays_26_SBTest {

    @Test
    public void testAsTwoArrays() throws Exception {
        // -------------------------------------------------
        // 1. Normal case – jsonStore is populated, keys/items are null
        // -------------------------------------------------
        JsonObject jo = new JsonObject();
        jo.put("x", "X");
        jo.put("y", "Y");

        Map.Entry<Object[], Object[]> entry = jo.asTwoArrays();

        // verify returned arrays contain the expected data
        assertArrayEquals(new Object[]{"x", "y"}, entry.getKey());
        assertArrayEquals(new Object[]{"X", "Y"}, entry.getValue());

        // jsonStore should now be cleared (keys/items moved)
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> store = (Map<?, ?>) storeField.get(jo);
        assertTrue("jsonStore must be empty after asTwoArrays()", store.isEmpty());

        // -------------------------------------------------
        // 2. Validation – keys null but items non‑null -> exception
        // -------------------------------------------------
        JsonObject joMissingKeys = new JsonObject();
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(joMissingKeys, new Object[]{"onlyValue"});

        try {
            joMissingKeys.asTwoArrays();
            fail("Expected JsonIoException because @keys is null while @items is not");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("@keys or @items cannot be empty"));
        }

        // -------------------------------------------------
        // 3. Validation – mismatched lengths of keys and items -> exception
        // -------------------------------------------------
        JsonObject joMismatched = new JsonObject();
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(joMismatched, new Object[]{"k1", "k2"});
        itemsField.set(joMismatched, new Object[]{"v1"}); // length 1 vs 2

        try {
            joMismatched.asTwoArrays();
            fail("Expected JsonIoException because @keys and @items lengths differ");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("@keys and @items must be same length"));
        }
    }
}
