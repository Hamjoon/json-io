import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_values_Test {

    private JsonObject jsonObject;

    class BadHash {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad hash");
        }
    }

    class BadEquals {

        @Override
        public int hashCode() {
            // force hash collision
            return 1;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("bad equals");
        }
    }

    /**
     * Helper class that throws from hashCode
     */
//     class BadHash {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad hash");
        }
    }

    /**
     * Helper class that throws from equals
     */
//     class BadEquals {

        @Override
        public int hashCode() {
            // force hash collision
            return 1;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("bad equals");
        }
    }

//     class BadHash {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad hash");
        }
    }

//     class BadEquals {

        @Override
        public int hashCode() {
            // force hash collision
            return 1;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("bad equals");
        }
    }

    // force hash collision
    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        jsonObject = null;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> itemsArrayProvider() {
        return Stream.of(Arguments.of(new Object[] { "x", "y", "z" }, List.of("x", "y", "z")), Arguments.of(new Object[] { null, "foo" }, Arrays.asList(null, "foo")), Arguments.of(new Object[] {}, Collections.emptyList()));
    }

    @Test
    @DisplayName("values() returns collection of items when items array is set")
    void valuesReturnsItemsCollectionWhenArrayPresent() {
        // given
        Object[] items = new Object[] { "alpha", 42, true };
        jsonObject.setItems(items);
        // when
        Collection<Object> values = jsonObject.values();
        // then
        assertNotNull(values, "values() should never return null");
        // The implementation uses a LinkedHashSet, which preserves insertion order.
        // Assert that the collection contains exactly the array elements.
        assertEquals(items.length, values.size(), "The size of the returned collection must match the items array length");
        // Verify each expected element is present.
        for (Object item : items) {
            assertTrue(values.contains(item), "Returned collection should contain the item: " + item);
        }
        // Ensure the collection type is a Set (LinkedHashSet) – not strictly required,
        // but it confirms the implementation detail that duplicates are eliminated.
        assertTrue(values instanceof LinkedHashSet, "When items are present, values() should return a LinkedHashSet");
    }

    @Test
    @DisplayName("values() returns jsonStore values when items array is null")
    void valuesReturnsMapValuesWhenNoArray() {
        // given – populate the JsonObject as a map
        jsonObject.put("first", "one");
        jsonObject.put("second", 2);
        jsonObject.put("third", false);
        // when
        Collection<Object> values = jsonObject.values();
        // then
        assertNotNull(values, "values() should never return null");
        assertEquals(3, values.size(), "Should contain exactly three values");
        // The underlying jsonStore is a LinkedHashMap, so iteration order matches insertion order.
        // Verify the expected values are present.
        assertTrue(values.contains("one"));
        assertTrue(values.contains(2));
        assertTrue(values.contains(false));
        // Verify that the collection is the live view of the map's values.
        // Removing an element from the collection should remove the corresponding entry from the map.
        values.remove("one");
        assertFalse(jsonObject.containsKey("first"), "Removing a value from the returned collection must remove the entry from the JsonObject");
        assertEquals(2, jsonObject.size(), "JsonObject size should reflect the removal performed via the values collection");
    }

    @Test
    @DisplayName("values() returns empty collection for a newly created JsonObject")
    void valuesEmptyWhenObjectIsNew() {
        // given – a fresh JsonObject with no items and no map entries
        // when
        Collection<Object> values = jsonObject.values();
        // then
        assertNotNull(values, "values() should never return null");
        assertTrue(values.isEmpty(), "A brand‑new JsonObject must yield an empty values collection");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() deduplicates duplicate elements in items array")
    void valuesDeduplicatesDuplicatesInItemsArray() {
        jsonObject.setItems(new Object[] { 1, 2, 1, 2 });
        Collection<Object> values = jsonObject.values();
        assertEquals(Set.of(1, 2), values, "Duplicates must be removed by the LinkedHashSet");
        assertEquals(2, values.size());
        // Order must be insertion order of first occurrences
        Iterator<Object> it = values.iterator();
        assertEquals(1, it.next());
        assertEquals(2, it.next());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() includes null elements from items array")
    void valuesIncludesNullFromItemsArray() {
        jsonObject.setItems(new Object[] { null, "foo" });
        Collection<Object> values = jsonObject.values();
        assertEquals(2, values.size());
        assertTrue(values.contains(null));
        assertTrue(values.contains("foo"));
        // Preserve order: null first, then "foo"
        Iterator<Object> it = values.iterator();
        assertNull(it.next());
        assertEquals("foo", it.next());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() returns empty collection when items array is empty")
    void valuesEmptyWhenItemsArrayEmpty() {
        jsonObject.setItems(new Object[0]);
        Collection<Object> values = jsonObject.values();
        assertNotNull(values);
        assertTrue(values.isEmpty(), "Empty items array must yield empty collection");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() ignores jsonStore when items array is non‑null")
    void valuesIgnoresJsonStoreWhenItemsPresent() {
        jsonObject.setItems(new Object[] { "a", "b" });
        // populate map – should be ignored
        jsonObject.put("k1", "v1");
        Collection<Object> values = jsonObject.values();
        assertEquals(2, values.size());
        assertTrue(values.containsAll(List.of("a", "b")));
        assertFalse(values.contains("v1"));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() reflects duplicate values from jsonStore")
    void valuesReflectsDuplicateValuesFromJsonStore() {
        jsonObject.put("k1", "dup");
        jsonObject.put("k2", "dup");
        jsonObject.put("k3", "unique");
        Collection<Object> values = jsonObject.values();
        assertEquals(3, values.size());
        // The values view preserves insertion order and duplicates
        Iterator<Object> it = values.iterator();
        assertEquals("dup", it.next());
        assertEquals("dup", it.next());
        assertEquals("unique", it.next());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() includes null values from jsonStore")
    void valuesIncludesNullFromJsonStore() {
        jsonObject.put("k1", null);
        jsonObject.put("k2", "val");
        Collection<Object> values = jsonObject.values();
        assertEquals(2, values.size());
        assertTrue(values.contains(null));
        assertTrue(values.contains("val"));
        // Verify order: null first (inserted first)
        Iterator<Object> it = values.iterator();
        assertNull(it.next());
        assertEquals("val", it.next());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() live view reflects new entries added to jsonStore")
    void valuesLiveViewReflectsAdditions() {
        // initially empty
        Collection<Object> values = jsonObject.values();
        jsonObject.put("newKey", "newVal");
        assertTrue(values.contains("newVal"), "The collection returned earlier must reflect the newly added map entry");
        assertEquals(1, values.size());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() returns distinct collection instances on successive calls")
    void valuesDistinctInstancesWhenItemsPresent() {
        jsonObject.setItems(new Object[] { "x" });
        Collection<Object> first = jsonObject.values();
        Collection<Object> second = jsonObject.values();
        assertNotSame(first, second, "Each call should produce a new collection instance");
        // Mutating one must not affect the other
        ((Set<Object>) first).add("extra");
        assertFalse(second.contains("extra"));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() propagates RuntimeException from element hashCode")
    void valuesPropagatesExceptionFromHashCode() {
        class BadHash {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad hash");
            }
        }
        jsonObject.setItems(new Object[] { new BadHash() });
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonObject.values(), "Exception from hashCode should propagate");
        assertEquals("bad hash", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() propagates RuntimeException from element equals")
    void valuesPropagatesExceptionFromEquals() {
        class BadEquals {

            @Override
            public int hashCode() {
                // force hash collision
                return 1;
            }

            @Override
            public boolean equals(Object obj) {
                throw new RuntimeException("bad equals");
            }
        }
        BadEquals a = new BadEquals();
        BadEquals b = new BadEquals();
        jsonObject.setItems(new Object[] { a, b });
        RuntimeException ex = assertThrows(RuntimeException.class, () -> jsonObject.values(), "Exception from equals should propagate during duplicate detection");
        assertEquals("bad equals", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("values() throws NullPointerException when internal jsonStore is null")
    void valuesThrowsWhenJsonStoreNull() throws Exception {
        // Use reflection to break the invariant
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> jsonObject.values(), "Calling values() with jsonStore == null must throw NPE");
        // Message is not defined; we only assert the type.
    }

    @ParameterizedTest(name = "items array {0} yields collection {1}")
    @MethodSource("itemsArrayProvider")
    @DisplayName("values() correctly converts various items arrays")
    void valuesConvertsVariousItemsArrays(Object[] items, List<Object> expected) {
        jsonObject.setItems(items);
        Collection<Object> values = jsonObject.values();
        assertEquals(expected.size(), values.size());
        assertTrue(values.containsAll(expected));
        // Verify order for non‑empty cases
        if (!expected.isEmpty()) {
            Iterator<Object> it = values.iterator();
            for (Object exp : expected) {
                assertEquals(exp, it.next());
            }
        }
    }
}