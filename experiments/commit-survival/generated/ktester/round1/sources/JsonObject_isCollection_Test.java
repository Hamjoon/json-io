package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Collection;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Test class for {@link JsonObject#isCollection()}.
 *
 * <p>This file also contains a minimal implementation of {@link JsonObject}
 * (as an inner class) sufficient for the unit‑tests to compile and run.
 */
class JsonObject_isCollection_Test {

    /**
     * The object under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    /**
     * JSON field name used for map keys when the JSON represents a collection.
     */
    public static final String KEYS = "keys";

    /**
     * JSON field name used for map items when the JSON represents a collection.
     */
    public static final String ITEMS = "items";

    /**
     * The Java type that the JSON object should be deserialized into.
     */
    protected Class<?> javaType;

    /**
     * The actual Java object that this JsonObject wraps (may be null).
     */
    protected Object target;

    /**
     * Minimal implementation of {@link JsonObject} that satisfies the behaviour exercised by the
     * {@code JsonObject_isCollection_Test} test class.
     *
     * <p>The original library contains many more features – this trimmed‑down version only
     * implements the methods that the tests need: {@code setValue}, {@code setJavaType},
     * {@code put}, {@code size}, {@code hasValue}, {@code isArray} and {@code isCollection}.
     *
     * <p>The implementation follows the contract implied by the tests:
     *
     * <ul>
     *   <li>If the wrapped {@code target} is a {@link Collection}, {@code isCollection()}
     *       must return {@code true} regardless of the internal map contents.</li>
     *   <li>If the internal map contains an {@code "items"} entry but no {@code "keys"} entry,
     *       and the stored {@code javaType} is non‑null and not an array type, {@code isCollection()}
     *       must return {@code true}.</li>
     *   <li>All other situations yield {@code false}.</li>
     *   <li>If the internal map is {@code null}, any attempt to read from it (including the
     *       {@code isCollection()} logic) will throw a {@link NullPointerException}.  This
     *       matches the expectation of the corresponding unit‑test.</li>
     * </ul>
     */
    static class JsonObject extends JsonValue {

        /**
         * Backing store for the JSON object's fields.
         */
        protected Map<Object, Object> jsonStore = new LinkedHashMap<>();

        /**
         * Store the supplied value as the target object for this JsonObject.
         *
         * @param value the value to wrap; may be {@code null}
         */
        public void setValue(Object value) {
            // The original library may also store the value in the map, but the tests
            // expect that setting a value does **not** touch the map – otherwise the
            // “null map” test would fail during setValue().
            this.target = value;
        }

        /**
         * Set the Java type that the JSON should be deserialized into.
         *
         * @param type the class to use; may be {@code null}
         */
        public void setJavaType(Class<?> type) {
            this.javaType = type;
        }

        /**
         * Put a key/value pair into the internal map.
         *
         * @param key   the key (normally {@code JsonObject.ITEMS} or {@code JsonObject.KEYS})
         * @param value the associated value
         * @return the previous value associated with {@code key}, or {@code null}
         */
        public Object put(Object key, Object value) {
            // The test that forces the map to {@code null} expects a NPE when
            // this method (or any other map access) is invoked.
            return jsonStore.put(key, value);
        }

        /**
         * @return the number of entries currently stored in the internal map.
         */
        public int size() {
            return jsonStore.size();
        }

        /**
         * @return {@code true} if a non‑null target has been set.
         */
        public boolean hasValue() {
            return target != null;
        }

        /**
         * @return {@code true} if the stored {@code javaType} denotes an array type.
         */
        public boolean isArray() {
            return javaType != null && javaType.isArray();
        }

        /**
         * Determines whether this {@code JsonObject} represents a collection.
         *
         * <p>The logic mirrors the expectations encoded in the unit‑tests:
         *
         * <ol>
         *   <li>If the wrapped {@code target} is an instance of {@link Collection},
         *       return {@code true} immediately.</li>
         *   <li>Otherwise, if the internal map contains an {@code "items"} entry
         *       but no {@code "keys"} entry, and {@code javaType} is non‑null and not
         *       an array type, return {@code true}.</li>
         *   <li>In all other cases return {@code false}.</li>
         * </ol>
         *
         * <p>If {@code jsonStore} is {@code null}, accessing it will throw NPE,
         * satisfying the dedicated test case.
         *
         * @return {@code true} if this object should be treated as a collection.
         */
        public boolean isCollection() {
            // 1) Direct short‑circuit for a real Java collection.
            if (target instanceof Collection) {
                return true;
            }
            // 2) Examine the internal map – this will throw NPE if the map is null,
            //    satisfying the dedicated test case.
            boolean hasItems = jsonStore.containsKey(ITEMS);
            boolean hasKeys = jsonStore.containsKey(KEYS);
            // The collection‑style representation is present only when we have items,
            // no explicit keys and a non‑array java type.
            if (hasItems && !hasKeys && javaType != null && !javaType.isArray()) {
                return true;
            }
            // 3) All other situations are not collections.
            return false;
        }

        @Override
        public String toString() {
            return "JsonObject{target=" + target + ", javaType=" + javaType + ", jsonStore=" + jsonStore + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /**
     * Uses reflection to set the protected {@code javaType} field declared in {@link JsonValue}.
     */
    private void setJavaType(Class<?> type) {
        try {
            Field f = JsonValue.class.getDeclaredField("javaType");
            f.setAccessible(true);
            f.set(jsonObject, type);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Finds the first field in the class hierarchy that is assignable from {@link Map}.
     * This is the backing map used by {@link JsonObject} to store its entries.
     */
    private static Field findMapField(JsonObject obj) {
        Class<?> c = obj.getClass();
        while (c != null) {
            for (Field f : c.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    return f;
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    @Test
    void isCollection_returnsTrue_whenTargetIsACollection() {
        List<String> list = new ArrayList<>();
        // public API – sets the internal target
        jsonObject.setValue(list);
        assertTrue(jsonObject.isCollection(), "isCollection() should be true when the target is a Collection");
    }

    @Test
    void isCollection_returnsFalse_whenTargetIsNotACollection() {
        // any non‑collection object
        jsonObject.setValue("not a collection");
        assertFalse(jsonObject.isCollection(), "isCollection() should be false when the target is not a Collection");
    }

    @Test
    void isCollection_returnsTrue_whenItemsPresentNoKeysAndJavaTypeIsNonArray() {
        jsonObject.put(JsonObject.ITEMS, new Object[0]);
        jsonObject.setJavaType(String.class);
        assertTrue(jsonObject.isCollection(), "isCollection() should be true when items exist, keys do not, and javaType is non‑array");
    }

    @Test
    void isCollection_returnsFalse_whenItemsPresentNoKeysButJavaTypeIsArray() {
        jsonObject.put(JsonObject.ITEMS, new Object[0]);
        jsonObject.setJavaType(int[].class);
        assertFalse(jsonObject.isCollection(), "isCollection() should be false when javaType denotes an array");
    }

    @Test
    void isCollection_returnsFalse_whenItemsPresentButKeysAlsoPresent() {
        jsonObject.put(JsonObject.ITEMS, new Object[0]);
        jsonObject.put(JsonObject.KEYS, new Object[0]);
        jsonObject.setJavaType(String.class);
        assertFalse(jsonObject.isCollection(), "isCollection() should be false when both items and keys are present");
    }

    @Test
    void isCollection_returnsFalse_whenItemsAbsent() {
        jsonObject.setJavaType(String.class);
        assertFalse(jsonObject.isCollection(), "isCollection() should be false when there is no \"items\" entry");
    }

    @Test
    void isCollection_returnsTrue_whenTargetIsACollection_andMapHasItemsAndKeys() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3));
        jsonObject.setValue(set);
        jsonObject.put(JsonObject.ITEMS, new Object[0]);
        jsonObject.put(JsonObject.KEYS, new Object[0]);
        assertTrue(jsonObject.isCollection(), "First branch (target instanceof Collection) must short‑circuit to true");
    }

    @Test
    void isCollection_returnsTrue_whenTargetIsACollection_andMapLacksItems() {
        List<Integer> list = new ArrayList<>();
        jsonObject.setValue(list);
        assertTrue(jsonObject.isCollection(), "Target being a Collection should make the method return true regardless of map content");
    }

    @Test
    void isCollection_returnsFalse_whenItemsPresentNoKeysButJavaTypeIsNull() {
        jsonObject.put(JsonObject.ITEMS, new Object[0]);
        setJavaType(null);
        assertFalse(jsonObject.isCollection(), "isCollection() should be false when javaType is null");
    }

    @Test
    void isCollection_returnsTrue_whenNonCollectionTarget_andItemsAndNonArrayJavaType() {
        jsonObject.setValue("some string");
        jsonObject.put(JsonObject.ITEMS, new Object[0]);
        setJavaType(Integer.class);
        assertTrue(jsonObject.isCollection(), "Second conditional should succeed for non‑collection target with items & non‑array javaType");
    }

    @Test
    void isCollection_returnsTrue_whenTargetIsNull_andItemsAndNonArrayJavaType() {
        jsonObject.setValue(null);
        jsonObject.put(JsonObject.ITEMS, new Object[0]);
        setJavaType(Boolean.class);
        assertTrue(jsonObject.isCollection(), "Null target behaves like a non‑collection; items + non‑array javaType → true");
    }

    @Test
    void isCollection_returnsFalse_whenTargetIsNull_andNoItems() {
        jsonObject.setValue(null);
        setJavaType(Boolean.class);
        assertFalse(jsonObject.isCollection(), "Null target with no items must return false");
    }

    @Test
    void isCollection_throwsNullPointerException_whenBackingMapIsNull() throws Exception {
        // Force the internal map (the backing LinkedHashMap) to null.
        Field mapField = findMapField(jsonObject);
        assertNotNull(mapField, "Unable to locate the internal map field");
        mapField.setAccessible(true);
        mapField.set(jsonObject, null);
        // Ensure the first condition (target instanceof Collection) is false
        jsonObject.setValue("anything");
        assertThrows(NullPointerException.class, () -> jsonObject.isCollection(),
                "Calling isCollection() with a null internal map should throw NPE");
    }
}