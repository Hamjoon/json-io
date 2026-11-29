package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.*;
import java.util.*;

/**
 * Test for {@link MapResolver#traverseCollection(JsonObject)}.
 *
 * The original test failed to compile because the {@code MapResolver} class
 * now requires constructor arguments and its abstract methods have different
 * signatures/visibility.  This version supplies minimal stub implementations
 * for the required constructor parameters using dynamic proxies, and provides
 * a concrete subclass that implements the still‑abstract methods.
 */
public class MapResolver_traverseCollection_4_SBTest {

    /* --------------------------------------------------------------------- *
     *  Minimal concrete MapResolver used only for exercising traverseCollection
     * --------------------------------------------------------------------- */
    private static class TestMapResolver extends MapResolver {
        public TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // Not used in this test because we always provide a target collection.
            return null;
        }

        @Override
        public void push(JsonObject jsonObj) {
            // No stack handling needed for the test.
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
            // No special type handling needed for the test.
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to create a dummy implementation of any interface using a proxy.
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> iface) {
        return (T) Proxy.newProxyInstance(
                iface.getClassLoader(),
                new Class<?>[]{iface},
                (proxy, method, args) -> {
                    Class<?> ret = method.getReturnType();
                    if (ret.isPrimitive()) {
                        if (ret == boolean.class) return false;
                        if (ret == byte.class)    return (byte) 0;
                        if (ret == short.class)   return (short) 0;
                        if (ret == int.class)     return 0;
                        if (ret == long.class)    return 0L;
                        if (ret == float.class)   return 0f;
                        if (ret == double.class)  return 0d;
                        if (ret == char.class)    return '\0';
                    }
                    return null;
                });
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // --------------------------------------------------------------------
        // 1. Normal processing – items contain primitives, null and a nested array.
        // --------------------------------------------------------------------
        TestMapResolver resolver = new TestMapResolver(
                proxy(ReadOptions.class),
                proxy(ReferenceTracker.class),
                proxy(Converter.class));

        // Build a JsonObject that mimics the internal state expected by traverseCollection.
        JsonObject json = new JsonObject();

        // Items: String, Boolean, Double, Long, null, and an int[] array.
        Object[] items = new Object[] {
                "hello",
                Boolean.TRUE,
                Double.valueOf(3.14),
                Long.valueOf(42L),
                null,
                new int[] {1, 2, 3}
        };
        // Use reflection to set the private fields of JsonObject (items, target, isFinished).
        setField(json, "items", items);
        List<Object> targetList = new ArrayList<>();
        setField(json, "target", targetList);
        // Ensure the object is not marked finished.
        setField(json, "isFinished", false);

        // Invoke the protected method via reflection.
        Method traverse = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // Verify that the collection now contains the primitive values and null.
        List<Object> expected = Arrays.asList(
                "hello",
                Boolean.TRUE,
                Double.valueOf(3.14),
                Long.valueOf(42L),
                null,
                new int[] {1, 2, 3}
        );
        assertEquals("Collection size after traversal", expected.size(), targetList.size());
        for (int i = 0; i < expected.size(); i++) {
            Object expectedItem = expected.get(i);
            Object actualItem = targetList.get(i);
            if (expectedItem != null && expectedItem.getClass().isArray()) {
                // Compare array contents.
                assertTrue("Item at index " + i + " should be an int[]",
                        actualItem != null && actualItem.getClass().isArray());
                assertArrayEquals((int[]) expectedItem, (int[]) actualItem);
            } else {
                assertEquals("Item at index " + i, expectedItem, actualItem);
            }
        }

        // Verify that the JsonObject is now marked as finished.
        assertTrue("JsonObject should be marked finished after traversal",
                (boolean) getField(json, "isFinished"));

        // --------------------------------------------------------------------
        // 2. Early‑return case – jsonObj.isFinished is true before the call.
        // --------------------------------------------------------------------
        JsonObject finishedJson = new JsonObject();
        setField(finishedJson, "isFinished", true);
        // Populate with a pre‑existing collection to ensure it is untouched.
        List<String> preList = new ArrayList<>(Collections.singletonList("pre"));
        setField(finishedJson, "target", preList);
        // Even though items are present, they must be ignored.
        setField(finishedJson, "items", new Object[] {"ignored"});

        // Invoke again.
        traverse.invoke(resolver, finishedJson);

        // The collection must remain unchanged.
        assertEquals("Collection should remain unchanged when already finished",
                Collections.singletonList("pre"), preList);
        // The finished flag must still be true.
        assertTrue((boolean) getField(finishedJson, "isFinished"));
    }

    // ------------------------------------------------------------------------
    // Helper reflection utilities
    // ------------------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + cls);
    }
}
