package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_values_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    static Stream<Arguments> provideItemsArrayCases() {
        return Stream.of(// three distinct strings – order preserved
        Arguments.of(new Object[] { "a", "b", "c" }, List.of("a", "b", "c")), // duplicate values – LinkedHashSet removes duplicates, keeps first occurrence order
        Arguments.of(new Object[] { 1, 2, 1, 2 }, List.of(1, 2)), // empty array – should yield an empty collection
        Arguments.of(new Object[] {}, List.of()), // null element together with a non‑null element – null must be retained and order preserved
        Arguments.of(new Object[] { null, "x" }, Arrays.asList(null, "x")));
    }

    static Stream<Arguments> provideMapDistinctValuesCases() {
        return Stream.of(// three distinct values
        Arguments.of(Map.of("k1", "alpha", "k2", "beta", "k3", "gamma"), List.of("alpha", "beta", "gamma")));
    }

    /**
     * When {@code items} is set, {@code values()} should return a collection
     * containing exactly those items, independent of the map store.
     */
    @Test
    void valuesReturnsItemsCollectionWhenItemsArrayIsPresent() {
        Object[] items = new Object[] { "alpha", 42, true };
        jsonObject.setItems(items);
        // Populate the map store as well to ensure it is ignored
        jsonObject.put("key1", "value1");
        jsonObject.put("key2", "value2");
        Collection<Object> values = jsonObject.values();
        // Expect a LinkedHashSet containing the three items, order preserved
        assertTrue(values instanceof LinkedHashSet, "Expected a LinkedHashSet when items are present");
        assertEquals(3, values.size(), "Collection size should match items length");
        assertTrue(values.containsAll(Set.of("alpha", 42, true)), "All items must be present");
        // Verify that the collection is a snapshot – mutating it does not affect the JsonObject
        values.clear();
        assertEquals(3, jsonObject.values().size(), "Original JsonObject should remain unchanged after external mutation");
    }

    /**
     * When {@code items} is {@code null}, {@code values()} should delegate to the
     * underlying map's values collection.
     */
    @Test
    void valuesReturnsMapValuesWhenItemsArrayIsAbsent() {
        // Ensure items array is null (default state)
        assertNull(jsonObject.getItems(), "Items array should be null by default");
        // Populate the map store
        jsonObject.put("a", "A");
        jsonObject.put("b", 123);
        jsonObject.put("c", false);
        Collection<Object> values = jsonObject.values();
        // The returned collection should be the map's values view
        // calling again yields the same view
        Collection<Object> expected = jsonObject.values();
        assertSame(expected, values, "When items are null, values() should return the map's values view");
        // Verify contents
        assertEquals(3, values.size(), "Should contain three map values");
        assertTrue(values.containsAll(Set.of("A", 123, false)), "All map values must be present");
    }

    /**
     * Verify that calling {@code values()} twice when {@code items} is set returns
     * independent collections (i.e., not the same instance).
     */
    @Test
    void valuesReturnsNewCollectionEachCallWhenItemsArrayIsPresent() {
        jsonObject.setItems(new Object[] { "x", "y" });
        Collection<Object> first = jsonObject.values();
        Collection<Object> second = jsonObject.values();
        assertNotSame(first, second, "Each call should produce a new collection instance");
        assertEquals(first, second, "Both collections should contain the same elements");
    }

    /**
     * Parameterized test covering all cases where {@code items} is set.
     * The method should return a {@link LinkedHashSet} containing the distinct
     * elements of the array, preserving the first‑occurrence order.
     */
    @ParameterizedTest(name = "{index}: items={0} → expected={1}")
    @MethodSource("provideItemsArrayCases")
    void valuesWhenItemsArrayIsSet(Object[] items, List<Object> expected) {
        // Arrange
        jsonObject.setItems(items);
        // Act
        Collection<Object> values = jsonObject.values();
        // Assert – the collection must be a LinkedHashSet (as per implementation)
        assertTrue(values instanceof LinkedHashSet, "When items are present, values() should return a LinkedHashSet");
        // Convert to a list to verify order and content (including possible nulls)
        List<Object> actual = new ArrayList<>(values);
        assertEquals(expected, actual, "The collection returned by values() must match the expected distinct elements in order");
    }

    /**
     * When no items array and the internal map is empty, values() must return
     * an empty collection.
     */
    @Test
    void valuesWhenItemsNullAndStoreEmpty() {
        assertNull(jsonObject.getItems(), "Items array should be null by default");
        Collection<Object> values = jsonObject.values();
        assertTrue(values.isEmpty(), "Expected an empty collection for a newly constructed JsonObject");
    }

    /**
     * Parameterized test for distinct values stored in the map when items is null.
     * The returned collection should reflect insertion order of the LinkedHashMap.
     */
    @ParameterizedTest(name = "{index}: mapEntries={0} → expected={1}")
    @MethodSource("provideMapDistinctValuesCases")
    void valuesWhenItemsNullAndStoreHasDistinctValues(Map<String, Object> entries, List<Object> expected) {
        // Populate the JsonObject's map store
        entries.forEach(jsonObject::put);
        Collection<Object> values = jsonObject.values();
        // The view returned by values() should be the same instance each call
        assertSame(values, jsonObject.values(), "When items are null, values() should return the map's live values view");
        // Verify order and content
        List<Object> actual = new ArrayList<>(values);
        assertEquals(expected, actual, "The collection must contain map values in insertion order");
    }

    /**
     * Verify that duplicate values stored in the map are all present in the
     * collection (the values view does not deduplicate).
     */
    @Test
    void valuesWhenItemsNullAndStoreHasDuplicateValues() {
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // duplicate value
        jsonObject.put("c", 1);
        Collection<Object> values = jsonObject.values();
        List<Object> actual = new ArrayList<>(values);
        assertEquals(List.of(1, 2, 1), actual, "Values view must reflect duplicate values in insertion order");
    }

    /**
     * Ensure that null values stored in the map are included and order is kept.
     */
    @Test
    void valuesWhenItemsNullAndStoreContainsNull() {
        jsonObject.put("k1", null);
        jsonObject.put("k2", "present");
        Collection<Object> values = jsonObject.values();
        List<Object> actual = new ArrayList<>(values);
        assertEquals(Arrays.asList(null, "present"), actual, "Collection must contain null and non‑null values preserving insertion order");
    }

    /**
     * The collection returned by {@code values()} when {@code items} is null is a
     * live view of the underlying map. Modifications to the map must be reflected.
     */
    @Test
    void valuesReflectsMapModificationsWhenItemsNull() {
        // Populate map with three entries
        jsonObject.put("first", "first");
        jsonObject.put("second", "second");
        jsonObject.put("third", "third");
        // Obtain the live collection view
        Collection<Object> valuesView = jsonObject.values();
        // Remove one entry from the map
        jsonObject.remove("first");
        // The view should now reflect the removal
        List<Object> afterRemoval = new ArrayList<>(valuesView);
        assertEquals(List.of("second", "third"), afterRemoval, "Values collection must reflect removal of the corresponding map entry");
    }
}
