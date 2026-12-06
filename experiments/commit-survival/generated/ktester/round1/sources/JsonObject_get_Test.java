package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

// retained from the template; not used but harmless
@ExtendWith(MockitoExtension.class)
class JsonObject_get_Test {

    private JsonObject jsonObject;

    /**
     * Simple key that uses a String identifier for equality and hashCode.
     */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            CustomKey that = (CustomKey) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Key whose hashCode method deliberately throws a RuntimeException.
     */
    private static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("Bad hashCode");
        }

        @Override
        public boolean equals(Object obj) {
            return super.equals(obj);
        }
    }

    /**
     * Key whose equals method deliberately throws a RuntimeException.
     */
    private static final class BadEqualsKey {

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Bad equals");
        }
    }

    /**
     * Mutable key whose hashCode depends on an internal mutable field.
     */
    private static final class MutableKey {

        private String id;

        MutableKey(String id) {
            this.id = id;
        }

        void setId(String newId) {
            this.id = newId;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MutableKey))
                return false;
            MutableKey that = (MutableKey) o;
            return Objects.equals(id, that.id);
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

    private static Stream<Arguments> basicCases() {
        return Stream.of(// existing String key
        Arguments.of("alpha", "alpha", "value1", "value1", "Retrieves a value for an existing String key."), // missing key
        Arguments.of("missing", null, null, null, "Requests a key that is not present – should return null."), // null key present
        Arguments.of(null, null, "nullValue", "nullValue", "Null key present – get(null) returns the stored value."), // null key absent
        Arguments.of(null, null, null, null, "Null key absent – get(null) returns null."), // numeric (Integer) key
        Arguments.of(12345, 12345, "numericKey", "numericKey", "Integer key works like any Object key."), // replace existing entry
        Arguments.of("alpha", "alpha", "newValue", "newValue", "Replaces an existing entry – get reflects the updated value."), // size unchanged after get (size check performed inside test)
        Arguments.of("alpha", "alpha", "newValue", "newValue", "Calling get does not modify the size of the JsonObject."));
    }

    private static Stream<Arguments> complexKeyCases() {
        // custom key with proper equals/hashCode
        CustomKey customKeyA = new CustomKey("A");
        CustomKey customKeyAEqual = new CustomKey("A");
        // Boolean key
        Boolean boolKey = Boolean.TRUE;
        // Double.NaN key (Double treats NaN as equal to NaN)
        Double nanKey = Double.NaN;
        // Array identity key
        int[] arrayKey = new int[] { 1, 2, 3 };
        // same reference
        int[] sameArrayInstance = arrayKey;
        int[] differentArrayInstance = new int[] { 1, 2, 3 };
        // Map key
        LinkedHashMap<String, String> mapKey = new LinkedHashMap<>();
        return Stream.of(Arguments.of(customKeyAEqual, customKeyA, "customValue", "customValue", "Custom key objects with equal content should retrieve the stored value."), Arguments.of(boolKey, boolKey, "boolValue", "boolValue", "Boolean objects can be used as keys."), Arguments.of(nanKey, nanKey, "nanValue", "nanValue", "Double.NaN works as a map key because Double.equals treats NaN as equal."), Arguments.of(sameArrayInstance, arrayKey, "arrayKeyValue", "arrayKeyValue", "Arrays are compared by identity – same instance returns the value."), Arguments.of(differentArrayInstance, arrayKey, "arrayKeyValue", null, "Different array instance with same contents is not equal – returns null."), Arguments.of(mapKey, mapKey, "mapKeyValue", "mapKeyValue", "Map instances can serve as keys – same instance retrieves the value."));
    }

    private static Stream<Arguments> exceptionKeyCases() {
        return Stream.of(Arguments.of(new BadHashKey(), "Key with hashCode() that throws should propagate RuntimeException."), Arguments.of(new BadEqualsKey(), "Key with equals() that throws should propagate RuntimeException."));
    }

    @Test
    void get_returnsValueWhenKeyExists() {
        // given
        String key = "hero";
        String expected = "Batman";
        jsonObject.put(key, expected);
        // when
        Object actual = jsonObject.get(key);
        // then
        assertEquals(expected, actual, "JsonObject#get should return the value associated with the key");
    }

    @Test
    void get_returnsNullWhenKeyDoesNotExist() {
        // given
        String missingKey = "villain";
        // when
        Object actual = jsonObject.get(missingKey);
        // then
        assertNull(actual, "JsonObject#get should return null for a non‑existent key");
    }

    @Test
    void get_allowsNullKey() {
        // given
        String expected = "nullKeyValue";
        jsonObject.put(null, expected);
        // when
        Object actual = jsonObject.get(null);
        // then
        assertEquals(expected, actual, "JsonObject#get should support null keys just like a regular Map");
    }

    @Test
    void get_isIndependentOfOtherEntries() {
        // given
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        jsonObject.put("c", 3);
        // when
        Object valueB = jsonObject.get("b");
        Object valueMissing = jsonObject.get("missing");
        // then
        assertEquals(2, valueB, "JsonObject#get should return the correct value for the requested key");
        assertNull(valueMissing, "JsonObject#get should return null for keys that were never added");
    }

    @Test
    void get_behavesLikeLinkedHashMapPreservingInsertionOrder() {
        // given
        jsonObject.put("first", "1st");
        jsonObject.put("second", "2nd");
        jsonObject.put("third", "3rd");
        // when
        // Retrieve values in the order of insertion
        Object first = jsonObject.get("first");
        Object second = jsonObject.get("second");
        Object third = jsonObject.get("third");
        // then
        assertAll(() -> assertEquals("1st", first), () -> assertEquals("2nd", second), () -> assertEquals("3rd", third));
    }

    /* -------------------------------------------------------------
     *  Group: JsonObject.get(Object) – basic behaviours
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("basicCases")
    void basic_get_behaviours(Object keyToGet, Object prePutKey, Object prePutValue, Object expected, String description) {
        // Arrange – optionally pre‑populate the map
        if (prePutKey != null || prePutValue != null) {
            jsonObject.put(prePutKey, prePutValue);
        }
        // Act
        Object actual = jsonObject.get(keyToGet);
        // Assert
        assertEquals(expected, actual, description);
    }

    @Test
    void basic_get_doesNotChangeSize() {
        jsonObject.put("alpha", "newValue");
        int sizeBefore = jsonObject.size();
        Object value = jsonObject.get("alpha");
        int sizeAfter = jsonObject.size();
        assertEquals("newValue", value, "Value should be returned correctly.");
        assertEquals(sizeBefore, sizeAfter, "Size must remain unchanged after get().");
    }

    /* -------------------------------------------------------------
     *  Group: JsonObject.get(Object) – complex keys
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("complexKeyCases")
    void complexKeys_get_behaviours(Object keyToGet, Object prePutKey, Object prePutValue, Object expected, String description) {
        // Arrange
        jsonObject.put(prePutKey, prePutValue);
        // Act
        Object actual = jsonObject.get(keyToGet);
        // Assert
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Group: JsonObject.get(Object) – after removal
     * ------------------------------------------------------------- */
    @Test
    void get_afterRemoval_keyIsAbsent() {
        jsonObject.put("toBeRemoved", "someValue");
        jsonObject.remove("toBeRemoved");
        assertNull(jsonObject.get("toBeRemoved"), "After removal, get should return null for the removed key.");
    }

    @Test
    void get_afterRemoval_otherKeyRemains() {
        jsonObject.put("stillThere", "stillValue");
        jsonObject.put("other", "value");
        jsonObject.remove("other");
        assertEquals("stillValue", jsonObject.get("stillThere"), "Removal of a different key must not affect existing entries.");
    }

    /* -------------------------------------------------------------
     *  Group: JsonObject.get(Object) – after clear
     * ------------------------------------------------------------- */
    @Test
    void get_afterClear_returnsNull() {
        jsonObject.put("anyKey", "anyValue");
        jsonObject.put("another", 42);
        jsonObject.clear();
        assertNull(jsonObject.get("anyKey"), "After clear(), the map is empty – get should return null for any key.");
    }

    /* -------------------------------------------------------------
     *  Group: JsonObject.get(Object) – after putAll
     * ------------------------------------------------------------- */
    @Test
    void get_afterPutAll_copiesAllEntries() {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("first", "firstVal");
        source.put("second", 42);
        jsonObject.putAll(source);
        assertAll(() -> assertEquals("firstVal", jsonObject.get("first"), "putAll should copy string value."), () -> assertEquals(42, jsonObject.get("second"), "putAll should copy heterogeneous value types."));
    }

    /* -------------------------------------------------------------
     *  Group: JsonObject.get(Object) – key mutability after insertion
     * ------------------------------------------------------------- */
    @Test
    void get_mutableKeyAfterMutation_returnsNull() {
        MutableKey mutableKey = new MutableKey("initial");
        jsonObject.put(mutableKey, "mutableValue");
        // Change internal state that influences hashCode / equals
        mutableKey.setId("changed");
        assertNull(jsonObject.get(mutableKey), "A mutable key whose hashCode changes after insertion breaks lookup – get should return null.");
    }

    /* -------------------------------------------------------------
     *  Group: JsonObject.get(Object) – null value handling
     * ------------------------------------------------------------- */
    @Test
    void get_nullValueKey_returnsNullButKeyExists() {
        jsonObject.put("nullValueKey", null);
        // The returned value is null, but the key is present.
        assertNull(jsonObject.get("nullValueKey"), "When a key maps to null, get returns null – indistinguishable from missing key, which is the Map contract.");
        assertTrue(jsonObject.containsKey("nullValueKey"), "The map must still contain the key even though the associated value is null.");
    }

    /* -------------------------------------------------------------
     *  Group: JsonObject.get(Object) – exception scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("exceptionKeyCases")
    void get_exceptionPropagation(Object badKey, String description) {
        // The map is empty; the exception is thrown during hashCode/equals evaluation.
        assertThrows(RuntimeException.class, () -> jsonObject.get(badKey), description);
    }
}