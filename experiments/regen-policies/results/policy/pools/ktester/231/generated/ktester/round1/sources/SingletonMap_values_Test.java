package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class SingletonMap_values_Test {

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> singletonMap;

    @Nested
    class EmptyMapImmutabilityTests {

        private Collection<String> emptyValues;

        @BeforeEach
        void init() {
            // empty collection
            emptyValues = emptyMap.values();
        }

        @Test
        void addShouldThrow() {
            assertThrows(UnsupportedOperationException.class, () -> emptyValues.add("any"));
        }

        @Test
        void addAllShouldThrow() {
            assertThrows(UnsupportedOperationException.class, () -> emptyValues.addAll(Collections.singleton("any")));
        }

        @Test
        void removeShouldThrow() {
            assertThrows(UnsupportedOperationException.class, () -> emptyValues.remove("any"));
        }

        @Test
        void removeAllShouldThrow() {
            assertThrows(UnsupportedOperationException.class, () -> emptyValues.removeAll(Collections.singleton("any")));
        }

        @Test
        void retainAllShouldThrow() {
            assertThrows(UnsupportedOperationException.class, () -> emptyValues.retainAll(Collections.singleton("any")));
        }

        @Test
        void clearShouldThrow() {
            assertThrows(UnsupportedOperationException.class, emptyValues::clear);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        singletonMap = new SingletonMap<>("key", "value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up references for GC; not strictly required
        emptyMap = null;
        singletonMap = null;
    }

    @Test
    void valuesShouldBeEmptyWhenMapIsUninitialized() {
        Collection<String> values = emptyMap.values();
        assertNotNull(values, "values() must never return null");
        assertTrue(values.isEmpty(), "Empty SingletonMap should return an empty collection");
    }

    @Test
    void valuesShouldContainSingleElementWhenMapIsInitialized() {
        Collection<String> values = singletonMap.values();
        assertNotNull(values, "values() must never return null");
        assertEquals(1, values.size(), "Initialized SingletonMap should contain exactly one value");
        assertEquals(Collections.singletonList("value"), values, "The value returned must match the stored value");
    }

    @Test
    void valuesShouldReflectUpdatesMadeViaPut() {
        // initial state
        assertEquals(Collections.singletonList("value"), singletonMap.values());
        // change the value
        singletonMap.put("key", "newValue");
        Collection<String> valuesAfterPut = singletonMap.values();
        assertEquals(1, valuesAfterPut.size());
        assertEquals(Collections.singletonList("newValue"), valuesAfterPut);
    }

    @Test
    void valuesCollectionShouldBeUnmodifiable() {
        Collection<String> values = singletonMap.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add("another"));
        assertThrows(UnsupportedOperationException.class, () -> values.remove("value"));
    }

    @Test
    void valuesShouldHandleNullValueCorrectly() {
        SingletonMap<String, String> mapWithNull = new SingletonMap<>("k", null);
        Collection<String> values = mapWithNull.values();
        // According to the implementation, a null value is stored as the actual null,
        // not as UNINITIALIZED, because the constructor only substitutes UNINITIALIZED
        // when the argument itself is null.
        assertEquals(1, values.size());
        assertTrue(values.contains(null), "Values collection must contain the null value");
    }

    @Test
    void valuesCollectionShouldBeUnmodifiableWhenMapIsInitialized() {
        Collection<String> values = singletonMap.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add("another"));
        assertThrows(UnsupportedOperationException.class, () -> values.remove("value"));
    }

    @Test
    void valuesShouldBeEmptyAfterClear() {
        // map starts with a value
        assertFalse(emptyMap.values().isEmpty(), "pre‑condition: map should not be empty after put");
        singletonMap.clear();
        Collection<String> values = singletonMap.values();
        assertTrue(values.isEmpty(), "After clear() the collection must be empty");
        assertThrows(UnsupportedOperationException.class, () -> values.add("any"));
    }

    @Test
    void valuesShouldBeEmptyAfterRemoval() {
        singletonMap.remove("key");
        Collection<String> values = singletonMap.values();
        assertTrue(values.isEmpty(), "Removing the sole entry should yield an empty collection");
        assertThrows(UnsupportedOperationException.class, () -> values.remove("any"));
    }

    @Test
    void valuesShouldReflectEntryReplacementWithDifferentKey() {
        // first entry
        singletonMap.put("first", "firstValue");
        // replace with a different key
        singletonMap.put("second", "secondValue");
        Collection<String> values = singletonMap.values();
        assertEquals(1, values.size());
        assertEquals(Collections.singletonList("secondValue"), values, "Values must reflect the most recent put regardless of key");
    }

    @Test
    void valuesIteratorShouldBeImmutable() {
        Collection<String> values = singletonMap.values();
        Iterator<String> it = values.iterator();
        assertTrue(it.hasNext(), "Iterator should have one element");
        assertEquals("value", it.next());
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    @Test
    void valuesShouldBeEqualToSingletonList() {
        Collection<String> values = singletonMap.values();
        assertEquals(Collections.singletonList("value"), values, "values() collection must be equal to Collections.singletonList(storedValue)");
    }
}
