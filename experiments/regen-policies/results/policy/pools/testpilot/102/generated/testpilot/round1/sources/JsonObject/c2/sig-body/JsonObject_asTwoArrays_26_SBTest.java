package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonObject_asTwoArrays_26_SBTest {

    @Test
    public void testAsTwoArrays() throws Exception {
        // -------------------------------------------------
        // 1️⃣  jsonStore → keys/items conversion
        // -------------------------------------------------
        JsonObject obj1 = new JsonObject();

        // Try to use a public put method; if it does not exist, fall back to reflection.
        try {
            obj1.getClass()
                .getMethod("put", String.class, Object.class)
                .invoke(obj1, "a", 1);
            obj1.getClass()
                .getMethod("put", String.class, Object.class)
                .invoke(obj1, "b", "two");
        } catch (NoSuchMethodException ignored) {
            Field storeField = JsonObject.class.getDeclaredField("jsonStore");
            storeField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> store = (java.util.Map<String, Object>) storeField.get(obj1);
            store.put("a", 1);
            store.put("b", "two");
        }

        Map.Entry<Object[], Object[]> entry1 = obj1.asTwoArrays();
        Object[] keys1 = entry1.getKey();
        Object[] values1 = entry1.getValue();

        assertArrayEquals(new Object[]{"a", "b"}, keys1);
        assertArrayEquals(new Object[]{1, "two"}, values1);

        // jsonStore must be cleared after conversion
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        java.util.Map<?, ?> afterStore = (java.util.Map<?, ?>) storeField.get(obj1);
        assertTrue(afterStore.isEmpty());

        // -------------------------------------------------
        // 2️⃣  keys/items already present (balanced)
        // -------------------------------------------------
        JsonObject obj2 = new JsonObject();
        Object[] k2 = new Object[]{"x", "y"};
        Object[] v2 = new Object[]{10, 20};
        setPrivateField(obj2, "keys", k2);
        setPrivateField(obj2, "items", v2);

        Map.Entry<Object[], Object[]> entry2 = obj2.asTwoArrays();
        assertSame(k2, entry2.getKey());
        assertSame(v2, entry2.getValue());

        // -------------------------------------------------
        // 3️⃣  Unbalanced keys/items → exception
        // -------------------------------------------------
        JsonObject obj3 = new JsonObject();
        setPrivateField(obj3, "keys", new Object[]{"onlyKey"});
        setPrivateField(obj3, "items", null);
        try {
            obj3.asTwoArrays();
            fail("Expected JsonIoException because @keys/@items are unbalanced");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("@keys or @items cannot be empty"));
        }

        // -------------------------------------------------
        // 4️⃣  Mismatched array lengths → exception
        // -------------------------------------------------
        JsonObject obj4 = new JsonObject();
        setPrivateField(obj4, "keys", new Object[]{"k1", "k2"});
        setPrivateField(obj4, "items", new Object[]{"v1"});
        try {
            obj4.asTwoArrays();
            fail("Expected JsonIoException because @keys and @items lengths differ");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("@keys and @items must be same length"));
        }
    }

    /** Helper to set private fields of JsonObject via reflection. */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = JsonObject.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
