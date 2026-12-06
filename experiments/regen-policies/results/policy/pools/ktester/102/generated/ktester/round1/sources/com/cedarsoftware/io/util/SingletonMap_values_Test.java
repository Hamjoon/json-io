package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Iterator;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonMap_values_Test {

    @Test
    void values_returnsEmptyCollection_whenMapIsUninitialized() {
        // given: a freshly constructed SingletonMap with no key/value supplied
        SingletonMap<String, Integer> map = new SingletonMap<>();
        // when: values() is invoked
        Collection<Integer> values = map.values();
        // then: the collection is empty and immutable
        assertTrue(values.isEmpty(), "Expected values collection to be empty");
        assertEquals(Collections.emptyList(), values, "Expected values to be exactly Collections.emptyList()");
        assertThrows(UnsupportedOperationException.class, () -> values.add(1), "The returned collection should be unmodifiable");
    }

    @Test
    void values_returnsSingletonCollection_whenMapHasEntry() {
        // given: a SingletonMap containing a single key/value pair
        String key = "answer";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);
        // when: values() is invoked
        Collection<Integer> values = map.values();
        // then: the collection contains exactly the stored value
        assertFalse(values.isEmpty(), "Expected values collection to contain one element");
        assertEquals(1, values.size(), "Expected collection size to be 1");
        assertTrue(values.contains(value), "Expected collection to contain the stored value");
        // also verify that the collection is the immutable singleton list provided by Collections
        List<Integer> expected = Collections.singletonList(value);
        assertEquals(expected, values, "Expected values to be exactly Collections.singletonList(value)");
        // and that attempts to modify the collection fail
        assertThrows(UnsupportedOperationException.class, () -> values.clear(), "The returned collection should be unmodifiable");
    }

    @Test
    void values_returnsEmptyCollection_afterClear() {
        // given: a map with a single entry that is cleared
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("k", 10);
        // resets internal key to UNINITIALIZED
        map.clear();
        // when: values() is invoked
        Collection<Integer> values = map.values();
        // then: we get the empty immutable collection again
        assertTrue(values.isEmpty(), "Expected values collection to be empty after clear");
        assertEquals(Collections.emptyList(), values);
        assertThrows(UnsupportedOperationException.class, () -> values.remove(10));
    }

    @Test
    void values_returnsSingletonCollection_whenMapHasNonNullValue() {
        // given: a map containing a single non‑null entry
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("key1", "value1");
        // when
        Collection<String> values = map.values();
        // then
        assertEquals(1, values.size(), "Expected collection size to be 1");
        assertTrue(values.contains("value1"), "Expected collection to contain the stored value");
        assertEquals(Collections.singletonList("value1"), values, "Expected values to be exactly Collections.singletonList(value)");
        // immutability checks
        assertAll("immutability", () -> assertThrows(UnsupportedOperationException.class, () -> values.add("another")), () -> assertThrows(UnsupportedOperationException.class, () -> values.clear()), () -> assertThrows(UnsupportedOperationException.class, () -> values.remove("value1")));
    }

    @Test
    void values_returnsSingletonCollection_whenMapHasNullValue() {
        // given: a map where the stored value is null
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("key2", null);
        // when
        Collection<String> values = map.values();
        // then
        assertEquals(1, values.size(), "Expected collection size to be 1 even when value is null");
        assertTrue(values.contains(null), "Expected collection to contain null");
        assertEquals(Collections.singletonList(null), values);
        // immutability
        assertThrows(UnsupportedOperationException.class, () -> values.add("x"));
    }

    @Test
    void values_returnsSingletonCollection_whenKeyIsNullAndValueNonNull() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, "nullKeyValue");
        Collection<String> values = map.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("nullKeyValue"));
        assertEquals(Collections.singletonList("nullKeyValue"), values);
    }

    @Test
    void values_returnsSingletonCollection_whenKeyAndValueAreNull() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, null);
        Collection<String> values = map.values();
        assertEquals(1, values.size());
        assertTrue(values.contains(null));
        assertEquals(Collections.singletonList(null), values);
    }

    @Test
    void values_returnsNewSingletonAfterValueReplacement_andOldCollectionRemainsUnchanged() {
        // given: initial entry
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("key1", "value1");
        // should contain "value1"
        Collection<String> firstSnapshot = map.values();
        // when: replace the value for the same key
        map.put("key1", "value2");
        // should contain "value2"
        Collection<String> secondSnapshot = map.values();
        // then: second snapshot reflects new value
        assertEquals(Collections.singletonList("value2"), secondSnapshot);
        // and: first snapshot is still the original immutable list
        assertEquals(Collections.singletonList("value1"), firstSnapshot);
    }

    @Test
    void values_snapshotRemainsUnchanged_afterMapMutation() {
        // given: map with initial entry and a snapshot
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", "v1");
        // contains "v1"
        Collection<String> snapshot = map.values();
        // when: map is mutated
        map.put("k", "v2");
        // then: snapshot still contains the original value
        assertEquals(Collections.singletonList("v1"), snapshot);
    }

    @Test
    void iterator_remove_throwsUnsupportedOperationException() {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("a", 1);
        Collection<Integer> values = map.values();
        Iterator<Integer> it = values.iterator();
        assertTrue(it.hasNext(), "Iterator should have a next element");
        assertEquals(1, it.next());
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException for immutable collection");
    }

    @Test
    void iterator_behaviour_forSingletonCollection() {
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put("k", "v");
        Collection<String> values = map.values();
        Iterator<String> it = values.iterator();
        assertTrue(it.hasNext(), "Iterator should report hasNext() == true");
        assertEquals("v", it.next(), "Iterator should return the stored value");
        assertFalse(it.hasNext(), "After the single element, hasNext() must be false");
    }

    @ParameterizedTest
    @ValueSource(strings = { "remove", "clear", "addAll" })
    void collection_mutation_methods_throwUnsupportedOperationException(String method) {
        SingletonMap<String, Integer> map = new SingletonMap<>();
        map.put("x", 100);
        Collection<Integer> values = map.values();
        switch(method) {
            case "remove" ->
                assertThrows(UnsupportedOperationException.class, () -> values.remove(100), "remove(Object) must be unsupported");
            case "clear" ->
                assertThrows(UnsupportedOperationException.class, values::clear, "clear() must be unsupported");
            case "addAll" ->
                assertThrows(UnsupportedOperationException.class, () -> values.addAll(List.of(1, 2, 3)), "addAll(Collection) must be unsupported");
        }
    }
}