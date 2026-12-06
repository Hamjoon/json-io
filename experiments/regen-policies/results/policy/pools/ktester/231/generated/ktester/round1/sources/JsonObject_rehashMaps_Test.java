package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link JsonObject#rehashMaps()}.
 *
 * The test class lives in the same package as {@code JsonObject} so it can
 * access package‑private members (fields and the {@code rehashMaps()} method)
 * directly.  Helper methods use reflection to manipulate the private {@code hash}
 * field.
 */
@ExtendWith(MockitoExtension.class)
class JsonObject_rehashMaps_Test {

    /** Instance created for each test. */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    /* --------------------------------------------------------------------- *
     *  Reflection helpers for the private {@code hash} field.                *
     * --------------------------------------------------------------------- */

    private void setPrivateHash(Integer value) throws Exception {
        Field f = JsonObject.class.getDeclaredField("hash");
        f.setAccessible(true);
        f.set(jsonObject, value);
    }

    private Integer getPrivateHash() {
        try {
            Field f = JsonObject.class.getDeclaredField("hash");
            f.setAccessible(true);
            return (Integer) f.get(jsonObject);
        } catch (Exception e) {
            fail("Unable to access private field 'hash': " + e);
            return null; // never reached
        }
    }

    /* --------------------------------------------------------------------- *
     *  Reflection helpers for the package‑private {@code target} field.      *
     * --------------------------------------------------------------------- */

    private void setTarget(Object target) throws Exception {
        Field f = JsonObject.class.getDeclaredField("target");
        f.setAccessible(true);
        f.set(jsonObject, target);
    }

    private Object getTarget() {
        try {
            Field f = JsonObject.class.getDeclaredField("target");
            f.setAccessible(true);
            return f.get(jsonObject);
        } catch (Exception e) {
            fail("Unable to access private field 'target': " + e);
            return null;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test cases                                                          *
     * --------------------------------------------------------------------- */

    @Test
    void testRehashMapsTransfersEntriesAndClearsArrays() throws Exception {
        // Arrange
        Object[] keys   = new Object[] { "alpha", "beta", "gamma" };
        Object[] values = new Object[] { 1, 2, 3 };

        // directly set the package‑private fields
        setField("keys",   keys);
        setField("items",  values);

        Map<Object, Object> targetMap = new LinkedHashMap<>();
        setTarget(targetMap);

        // Act
        jsonObject.rehashMaps();

        // Assert – arrays cleared
        assertNull(getField("keys"),   "keys array should be cleared after rehash");
        assertNull(getField("items"),  "items array should be cleared after rehash");

        // internal store
        assertEquals(1, jsonObject.get("alpha"));
        assertEquals(2, jsonObject.get("beta"));
        assertEquals(3, jsonObject.get("gamma"));
        assertEquals(3, jsonObject.size());

        // external target
        assertEquals(1, targetMap.get("alpha"));
        assertEquals(2, targetMap.get("beta"));
        assertEquals(3, targetMap.get("gamma"));
        assertEquals(3, targetMap.size());
    }

    @Test
    void testRehashMapsNoOpWhenArraysNull() throws Exception {
        // No keys/items set – they are null by default
        Map<Object, Object> targetMap = new LinkedHashMap<>();
        setTarget(targetMap);

        jsonObject.rehashMaps();

        assertNull(getField("keys"));
        assertNull(getField("items"));
        assertTrue(jsonObject.isEmpty(), "JsonObject should stay empty");
        assertTrue(targetMap.isEmpty(), "Target map should stay empty");
    }

    @Test
    void testEarlyReturnWhenKeysNullItemsNonNull() throws Exception {
        Object[] items = new Object[] { "value" };
        setField("items", items);
        // keys stay null
        setPrivateHash(42);

        jsonObject.rehashMaps();

        assertNull(getField("keys"));
        assertSame(items, getField("items"));
        assertEquals(42, getPrivateHash());
        assertTrue(jsonObject.isEmpty());
    }

    @Test
    void testEarlyReturnWhenItemsNullKeysNonNull() throws Exception {
        Object[] keys = new Object[] { "k" };
        setField("keys", keys);
        // items stay null
        setPrivateHash(99);

        jsonObject.rehashMaps();

        assertSame(keys, getField("keys"));
        assertNull(getField("items"));
        assertEquals(99, getPrivateHash());
        assertTrue(jsonObject.isEmpty());
    }

    @Test
    void testTransferEntriesWhenTargetIsNull() throws Exception {
        Object[] keys   = new Object[] { "x", "y" };
        Object[] values = new Object[] { 10, 20 };
        setField("keys", keys);
        setField("items", values);
        // target remains null

        jsonObject.rehashMaps();

        assertNull(getField("keys"));
        assertNull(getField("items"));
        assertNull(getPrivateHash());
        assertEquals(10, jsonObject.get("x"));
        assertEquals(20, jsonObject.get("y"));
        assertEquals(2, jsonObject.size());
        assertNull(getTarget());
    }

    @Test
    void testTransferEntriesWhenTargetMapIsPresent() throws Exception {
        Object[] keys   = new Object[] { "k1", "k2" };
        Object[] values = new Object[] { "v1", "v2" };
        setField("keys", keys);
        setField("items", values);
        Map<Object, Object> target = new LinkedHashMap<>();
        setTarget(target);

        jsonObject.rehashMaps();

        assertNull(getField("keys"));
        assertNull(getField("items"));
        assertNull(getPrivateHash());

        // internal store
        assertEquals("v1", jsonObject.get("k1"));
        assertEquals("v2", jsonObject.get("k2"));
        assertEquals(2, jsonObject.size());

        // external target
        assertEquals("v1", target.get("k1"));
        assertEquals("v2", target.get("k2"));
        assertEquals(2, target.size());
    }

    @Test
    void testEmptyArraysHandling() throws Exception {
        setField("keys", new Object[0]);
        setField("items", new Object[0]);
        setPrivateHash(123);

        jsonObject.rehashMaps();

        assertNull(getField("keys"));
        assertNull(getField("items"));
        assertNull(getPrivateHash());
        assertTrue(jsonObject.isEmpty());
    }

    @Test
    void testDuplicateKeysHandling() throws Exception {
        Object[] keys   = new Object[] { "a", "a" };
        Object[] values = new Object[] { 1, 2 };
        setField("keys", keys);
        setField("items", values);
        Map<Object, Object> target = new LinkedHashMap<>();
        setTarget(target);

        jsonObject.rehashMaps();

        assertEquals(2, jsonObject.get("a"));
        assertEquals(2, target.get("a"));
        assertEquals(1, jsonObject.size());
        assertEquals(1, target.size());
    }

    @Test
    void testNullKeysAndValuesHandling() throws Exception {
        Object[] keys   = new Object[] { null, "b" };
        Object[] values = new Object[] { "val", null };
        setField("keys", keys);
        setField("items", values);
        Map<Object, Object> target = new LinkedHashMap<>();
        setTarget(target);

        jsonObject.rehashMaps();

        assertEquals("val", jsonObject.get(null));
        assertNull(jsonObject.get("b"));
        assertEquals("val", target.get(null));
        assertNull(target.get("b"));
        assertEquals(2, jsonObject.size());
        assertEquals(2, target.size());
    }

    @Test
    void testIdempotentSecondCallAfterArraysCleared() throws Exception {
        Object[] keys   = new Object[] { "x" };
        Object[] values = new Object[] { 100 };
        setField("keys", keys);
        setField("items", values);

        jsonObject.rehashMaps();

        int sizeAfterFirst = jsonObject.size();
        Integer hashAfterFirst = getPrivateHash();

        jsonObject.rehashMaps(); // second call – should be a no‑op

        assertEquals(sizeAfterFirst, jsonObject.size());
        assertEquals(hashAfterFirst, getPrivateHash());
    }

    @Test
    void testArrayLengthMismatchThrowsArrayIndexOutOfBoundsException() throws Exception {
        setField("keys", new Object[] { "a", "b", "c" });
        setField("items", new Object[] { 1, 2 });

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> jsonObject.rehashMaps(),
                "Expected ArrayIndexOutOfBoundsException due to length mismatch");
    }

    @Test
    void testNonMapTargetCausesClassCastException() throws Exception {
        setField("keys", new Object[] { "k" });
        setField("items", new Object[] { "v" });
        setTarget("I am not a map");

        assertThrows(ClassCastException.class,
                () -> jsonObject.rehashMaps(),
                "Casting a non‑Map target should throw ClassCastException");
    }

    @Test
    void testUnmodifiableTargetMapThrowsUnsupportedOperationException() throws Exception {
        setField("keys", new Object[] { "k" });
        setField("items", new Object[] { "v" });
        Map<Object, Object> unmodifiable = Collections.unmodifiableMap(new LinkedHashMap<>());
        setTarget(unmodifiable);

        assertThrows(UnsupportedOperationException.class,
                () -> jsonObject.rehashMaps(),
                "Putting into an unmodifiable map should throw UnsupportedOperationException");
    }

    @Test
    void testTargetMapRejectsNullKeyThrowsNullPointerException() throws Exception {
        setField("keys", new Object[] { null });
        setField("items", new Object[] { "value" });
        setTarget(new TreeMap<>()); // TreeMap does not allow null keys

        assertThrows(NullPointerException.class,
                () -> jsonObject.rehashMaps(),
                "TreeMap should throw NullPointerException for null key");
    }

    /* --------------------------------------------------------------------- *
     *  Utility methods to read/write package‑private fields of JsonObject. *
     * --------------------------------------------------------------------- */

    private void setField(String name, Object value) throws Exception {
        Field f = JsonObject.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(jsonObject, value);
    }

    private Object getField(String name) {
        try {
            Field f = JsonObject.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(jsonObject);
        } catch (Exception e) {
            fail("Unable to access field '" + name + "': " + e);
            return null;
        }
    }
}