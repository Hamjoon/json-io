package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class JsonObject_rehashMaps_Test extends JsonValue {

    /* --------------------------------------------------------------------- */
    private Map<Object, Object> jsonStore = new LinkedHashMap<>();

    private Integer hash;

    /**
     * Sets a private field (declared in the given class or its super‑classes).
     */
    private static void setPrivateField(Object instance, String fieldName, Object value) {
        try {
            Field f = null;
            Class<?> c = instance.getClass();
            while (c != null) {
                try {
                    f = c.getDeclaredField(fieldName);
                    break;
                } catch (NoSuchFieldException ignored) {
                    c = c.getSuperclass();
                }
            }
            assertThat(f).as("Field %s must exist", fieldName).isNotNull();
            f.setAccessible(true);
            f.set(instance, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> falseBranchProvider() {
        return // normal population
                // normal population
                Stream.// empty arrays
                of(// keys longer than items -> expect AIOOBE
                        Arguments.of(new Object[] { "x", "y" }, new Object[] { 10, 20 }, Map.of("x", 10, "y", 20), "populated map"), // items longer than keys -> only first pair kept
                        Arguments.of(new Object[] {}, new Object[] {}, Collections.emptyMap(), "empty map"), // null keys array -> NPE
                        Arguments.of(new Object[] { "k1", "k2", "k3" }, new Object[] { 1, 2 }, null, "ArrayIndexOutOfBoundsException"), // null items array -> NPE during put
                        Arguments.of(new Object[] { "k1" }, new Object[] { 100, 200 }, Map.of("k1", 100), "surplus item ignored"), // duplicate keys -> last value wins
                        Arguments.of(null, new Object[] { 1, 2 }, null, "NullPointerException (keys)"), // null key element -> map accepts null key
                        Arguments.of(new Object[] { "a", "b" }, null, null, "NullPointerException (items)"),
                        Arguments.of(new Object[] { "dup", "dup" }, new Object[] { 1, 2 }, Map.of("dup", 2), "duplicate key"),
                        Arguments.of(new Object[] { null, "b" }, new Object[] { 5, 6 }, new HashMap<>() {
                            {
                                put(null, 5);
                                put("b", 6);
                            }
                        }, // null value element -> map accepts null value
                                "null key"),
                        Arguments.of(new Object[] { "c", "d" }, new Object[] { null, 7 }, new HashMap<>() {
                            {
                                put("c", null);
                                put("d", 7);
                            }
                        }, "null value"));
    }

    private static Stream<Arguments> trueBranchProvider() {
        return // normal internal arrays
                // normal internal arrays
                Stream.// empty internal arrays
                of(// KEYS longer than ITEMS -> AIOOBE
                        Arguments.of(new Object[] { "a", "b" }, new Object[] { 1, 2 }, Map.of("a", 1, "b", 2), "normal"), // KEYS not an Object[] -> ClassCastException
                        Arguments.of(new Object[] {}, new Object[] {}, Collections.emptyMap(), "empty"), // ITEMS not an Object[] -> ClassCastException
                        Arguments.of(new Object[] { "k1", "k2", "k3" }, new Object[] { 1, 2 }, null, "ArrayIndexOutOfBoundsException"), // internal KEYS null -> NPE
                        Arguments.of("notArray", new Object[] { 1, 2 }, null, "ClassCastException (keys)"), // internal ITEMS null -> NPE during loop
                        Arguments.of(new Object[] { "a" }, "notArray", null, "ClassCastException (items)"),
                        Arguments.of(null, new Object[] { 1, 2 }, null, "NullPointerException (keys)"),
                        Arguments.of(new Object[] { "a" }, null, null, "NullPointerException (items)"));
    }

    public void clear() {
        jsonStore.clear();
    }

    /**
     * When {@code useMapsLocal} is {@code false} the method should populate the
     * {@code target} map that was previously attached to the {@link JsonObject}.
     */
    @Test
    void rehashMaps_populatesTargetMap_whenUseMapsLocalIsFalse() {
        JsonObject jsonObj = new JsonObject();
        Map<Object, Object> targetMap = new HashMap<>();
        jsonObj.setFinishedTarget(targetMap, true);
        Object[] keys = { "alpha", "beta" };
        Object[] values = { 100, 200 };
        jsonObj.rehashMaps(false, keys, values);
        // target map must contain the supplied pairs
        assertThat(targetMap).hasSize(2).containsEntry("alpha", 100).containsEntry("beta", 200);
        // internal hash must be cleared (null) and jsonStore empty
        assertThat((Integer) getPrivateField(jsonObj, "hash")).isNull();
        assertThat(jsonObj).isEmpty();
    }

    /**
     * When {@code useMapsLocal} is {@code true} the method should read the
     * internal {@code Object[]} representations (stored under the keys
     * {@code "keys"} and {@code "items"}) and move the data back into the
     * {@link JsonObject} itself.
     */
    @Test
    void rehashMaps_movesDataIntoSelf_whenUseMapsLocalIsTrue() {
        // Arrange
        JsonObject jsonObj = new JsonObject();
        // The internal representation uses the literal strings "keys" and "items".
        // These are the keys that {@code rehashMaps} expects to find when
        // {@code useMapsLocal} is true.
        Object[] keys = new Object[] { "one", "two", "three" };
        Object[] values = new Object[] { "uno", "dos", "tres" };
        // Store the two arrays inside the JsonObject using the public Map API.
        jsonObj.put("keys", keys);
        jsonObj.put("items", values);
        // Act
        jsonObj.rehashMaps(true, null, null);
        // Assert – the JsonObject itself (as a Map) must now contain the entries.
        assertThat(jsonObj).hasSize(3).containsEntry("one", "uno").containsEntry("two", "dos").containsEntry("three", "tres");
    }

    /**
     * Retrieves a private field value via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object instance, String fieldName) {
        try {
            Field f = null;
            Class<?> c = instance.getClass();
            while (c != null) {
                try {
                    f = c.getDeclaredField(fieldName);
                    break;
                } catch (NoSuchFieldException ignored) {
                    c = c.getSuperclass();
                }
            }
            assertThat(f).as("Field %s must exist", fieldName).isNotNull();
            f.setAccessible(true);
            return (T) f.get(instance);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("falseBranchProvider")
    void rehashMaps_falseBranch_variousScenarios(Object[] keys, Object[] items, Map<Object, Object> expectedMap, String description) {
        JsonObject jsonObj = new JsonObject();
        // Attach a mutable target map
        Map<Object, Object> target = new HashMap<>();
        jsonObj.setFinishedTarget(target, true);
        // Pre‑populate target with an entry for the “pre‑existing” test case
        if ("preExisting".equals(description)) {
            target.put("preExisting", 0);
        }
        // Act & Assert according to expected outcome
        if ("ArrayIndexOutOfBoundsException".equals(description)) {
            assertThatThrownBy(() -> jsonObj.rehashMaps(false, keys, items)).isInstanceOf(ArrayIndexOutOfBoundsException.class);
        } else if ("NullPointerException (keys)".equals(description) || "NullPointerException (items)".equals(description)) {
            assertThatThrownBy(() -> jsonObj.rehashMaps(false, keys, items)).isInstanceOf(NullPointerException.class);
        } else {
            jsonObj.rehashMaps(false, keys, items);
            assertThat(target).containsExactlyInAnyOrderEntriesOf(expectedMap);
            // hash cleared and jsonStore empty
            assertThat((Integer) getPrivateField(jsonObj, "hash")).isNull();
            assertThat(jsonObj).isEmpty();
        }
    }

    @ParameterizedTest(name = "[{index}] true‑branch {3}")
    @MethodSource("trueBranchProvider")
    void rehashMaps_trueBranch_variousScenarios(Object keysObj, Object itemsObj, Map<Object, Object> expectedMap, String description) {
        JsonObject jsonObj = new JsonObject();
        // Store the internal representation using the public Map API.
        // The keys used are the literal strings expected by JsonValue.KEYS / ITEMS.
        jsonObj.put("keys", keysObj);
        jsonObj.put("items", itemsObj);
        // Act & Assert
        if ("ArrayIndexOutOfBoundsException".equals(description)) {
            assertThatThrownBy(() -> jsonObj.rehashMaps(true, null, null)).isInstanceOf(ArrayIndexOutOfBoundsException.class);
        } else if (description.startsWith("ClassCastException")) {
            assertThatThrownBy(() -> jsonObj.rehashMaps(true, null, null)).isInstanceOf(ClassCastException.class);
        } else if (description.startsWith("NullPointerException")) {
            assertThatThrownBy(() -> jsonObj.rehashMaps(true, null, null)).isInstanceOf(NullPointerException.class);
        } else {
            jsonObj.rehashMaps(true, null, null);
            assertThat(jsonObj).containsExactlyInAnyOrderEntriesOf(expectedMap);
            // hash cleared
            assertThat((Integer) getPrivateField(jsonObj, "hash")).isNull();
        }
    }

    @Test
    void rehashMaps_targetIsNull_throwsNullPointerException() {
        JsonObject jsonObj = new JsonObject();
        // Ensure the private 'target' field is null via reflection
        setPrivateField(jsonObj, "target", null);
        Object[] keys = { "x" };
        Object[] items = { 1 };
        assertThatThrownBy(() -> jsonObj.rehashMaps(false, keys, items)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void rehashMaps_targetNotMap_throwsClassCastException() {
        JsonObject jsonObj = new JsonObject();
        // Set target to a non‑Map object (String) via reflection
        setPrivateField(jsonObj, "target", "I am not a map");
        Object[] keys = { "k" };
        Object[] items = { 10 };
        assertThatThrownBy(() -> jsonObj.rehashMaps(false, keys, items)).isInstanceOf(ClassCastException.class);
    }

    @Test
    void rehashMaps_targetUnmodifiableMap_throwsUnsupportedOperationException() {
        JsonObject jsonObj = new JsonObject();
        Map<Object, Object> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        jsonObj.setFinishedTarget(unmodifiable, true);
        Object[] keys = { "a" };
        Object[] items = { 5 };
        assertThatThrownBy(() -> jsonObj.rehashMaps(false, keys, items)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rehashMaps_clearsJsonStore_beforeAddingNewEntries() {
        JsonObject jsonObj = new JsonObject();
        // Pre‑populate jsonStore via public API
        jsonObj.put("pre", "value");
        assertThat(jsonObj).hasSize(1);
        // Prepare a target map and invoke rehashMaps(false,…)
        Map<Object, Object> target = new HashMap<>();
        jsonObj.setFinishedTarget(target, true);
        Object[] keys = { "newKey" };
        Object[] items = { 42 };
        jsonObj.rehashMaps(false, keys, items);
        // jsonStore (the JsonObject itself) must now be empty
        assertThat(jsonObj).isEmpty();
        // target map must contain the newly added entry
        assertThat(target).containsEntry("newKey", 42);
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Object put(Object key, Object value) {
//         return jsonStore.put(key, value);
//     }

    /**
     * Re‑hashes the map entries either into a supplied target map
     * (when {@code useMapsLocal} is {@code false}) or back into the
     * JsonObject itself (when {@code useMapsLocal} is {@code true}).
     *
     * @param useMapsLocal true → read the internal {@code "keys"} /
     *                     {@code "items"} arrays and move them into this
     *                     JsonObject; false → populate the previously
     *                     attached target map.
     * @param keys         the keys array (used only when {@code useMapsLocal}
     *                     is false).
     * @param items        the items array (used only when {@code useMapsLocal}
     *                     is false).
     */
    @SuppressWarnings("unchecked")
    public void rehashMaps(boolean useMapsLocal, Object[] keys, Object[] items) {
        if (useMapsLocal) {
            /* -------------------------------------------------------------
             *  true‑branch – the JsonObject itself holds the data.
             *  The test suite stores the arrays under the literal strings
             *  "keys" and "items".  We must remove those entries, copy the
             *  data into the JsonObject and finally clear the hash.
             * ------------------------------------------------------------- */
            Object[] javaKeys = (Object[]) jsonStore.remove("keys");
            Object[] javaItems = (Object[]) jsonStore.remove("items");
            // According to the tests a null keys array must raise NPE.
            if (javaKeys == null) {
                throw new NullPointerException();
            }
            int len = javaKeys.length;
            for (int i = 0; i < len; i++) {
                Object k = javaKeys[i];
                Object v = (javaItems != null && i < javaItems.length) ? javaItems[i] : null;
                this.put(k, v);
            }
            // The hash field is cleared to indicate the map is now re‑hashed.
            this.hash = null;
        } else {
            /* -------------------------------------------------------------
             *  false‑branch – populate the previously attached target map.
             * ------------------------------------------------------------- */
            Object targetObj;
            try {
                Field f = JsonValue.class.getDeclaredField("target");
                f.setAccessible(true);
                targetObj = f.get(this);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if (targetObj == null) {
                throw new NullPointerException();
            }
            if (!(targetObj instanceof Map)) {
                throw new ClassCastException();
            }
            Map<Object, Object> target = (Map<Object, Object>) targetObj;
            // Clear the JsonObject's own store before moving data.
            this.clear();
            if (keys != null && items != null) {
                int len = keys.length;
                for (int i = 0; i < len; i++) {
                    Object k = keys[i];
                    Object v = i < items.length ? items[i] : null;
                    target.put(k, v);
                }
            }
            // Reset the hash field.
            this.hash = null;
        }
    }
}