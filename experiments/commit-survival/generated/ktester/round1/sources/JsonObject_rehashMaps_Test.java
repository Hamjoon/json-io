package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonObject_rehashMaps_Test {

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
        Stream.// normal population
        of(// empty arrays
        Arguments.of(new Object[] { "x", "y" }, new Object[] { 10, 20 }, Map.of("x", 10, "y", 20), "populated map"), // keys longer than items -> expect AIOOBE
        Arguments.of(new Object[] {}, new Object[] {}, Collections.emptyMap(), "empty map"), // items longer than keys -> only first pair kept
        Arguments.of(new Object[] { "k1", "k2", "k3" }, new Object[] { 1, 2 }, null, "ArrayIndexOutOfBoundsException"), // null keys array -> NPE
        Arguments.of(new Object[] { "k1" }, new Object[] { 100, 200 }, Map.of("k1", 100), "surplus item ignored"), // null items array -> NPE during put
        Arguments.of(null, new Object[] { 1, 2 }, null, "NullPointerException (keys)"), // duplicate keys -> last value wins
        Arguments.of(new Object[] { "a", "b" }, null, null, "NullPointerException (items)"), // null key element -> map accepts null key
        Arguments.of(new Object[] { "dup", "dup" }, new Object[] { 1, 2 }, Map.of("dup", 2), "duplicate key"), Arguments.of(new Object[] { null, "b" }, new Object[] { 5, 6 }, new HashMap<>() {

            {
                put(null, 5);
                put("b", 6);
            }
        }, // null value element -> map accepts null value
        "null key"), Arguments.of(new Object[] { "c", "d" }, new Object[] { null, 7 }, new HashMap<>() {

            {
                put("c", null);
                put("d", 7);
            }
        }, "null value"));
    }

    private static Stream<Arguments> trueBranchProvider() {
        return // normal internal arrays
        Stream.// normal internal arrays
        of(// empty internal arrays
        Arguments.of(new Object[] { "a", "b" }, new Object[] { 1, 2 }, Map.of("a", 1, "b", 2), "normal"), // KEYS longer than ITEMS -> AIOOBE
        Arguments.of(new Object[] {}, new Object[] {}, Collections.emptyMap(), "empty"), // KEYS not an Object[] -> ClassCastException
        Arguments.of(new Object[] { "k1", "k2", "k3" }, new Object[] { 1, 2 }, null, "ArrayIndexOutOfBoundsException"), // ITEMS not an Object[] -> ClassCastException
        Arguments.of("notArray", new Object[] { 1, 2 }, null, "ClassCastException (keys)"), // internal KEYS null -> NPE
        Arguments.of(new Object[] { "a" }, "notArray", null, "ClassCastException (items)"), // internal ITEMS null -> NPE during loop
        Arguments.of(null, new Object[] { 1, 2 }, null, "NullPointerException (keys)"), Arguments.of(new Object[] { "a" }, null, null, "NullPointerException (items)"));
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
}
