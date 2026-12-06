package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentMethodFilter_Test {

    /**
     * Clears the static map before each test to guarantee isolation.
     */
    @BeforeEach
    void clearStaticState() {
        getBaseMethodFiltersMap().clear();
    }

    /**
     * Holds a reference to the private static map {@code BASE_METHOD_FILTERS}.
     */
    private static Map<String, MethodFilter> getBaseMethodFiltersMap() {
        try {
            Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> map = (Map<String, MethodFilter>) field.get(null);
            return map;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access BASE_METHOD_FILTERS via reflection", e);
        }
    }

    @Test
    void addPermanentMethodFilter_NullName_throwsNullPointerException() {
        MethodFilter dummyFilter = new DefaultMethodFilter();
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentMethodFilter(null, dummyFilter), "A null name should cause NullPointerException because the underlying ConcurrentHashMap does not allow null keys.");
    }

    @Test
    void addPermanentMethodFilter_NullFilter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentMethodFilter("someName", null), "A null MethodFilter should cause NullPointerException because the underlying ConcurrentHashMap does not allow null values.");
    }

    @Test
    void addPermanentMethodFilter_ValidArguments_DoesNotThrow() {
        MethodFilter filter = new DefaultMethodFilter();
        assertDoesNotThrow(() -> WriteOptionsBuilder.addPermanentMethodFilter("validName", filter), "Providing a non‑null name and filter should not throw any exception.");
    }

    @Test
    void addPermanentMethodFilter_AddNewFilter_StoredAndRetrievable() {
        MethodFilter filter = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter("myFilter", filter);
        Map<String, MethodFilter> map = getBaseMethodFiltersMap();
        assertTrue(map.containsKey("myFilter"), "Map should contain the key \"myFilter\" after insertion.");
        assertSame(filter, map.get("myFilter"), "The stored filter instance must be the same as the one added.");
    }

    @Test
    void addPermanentMethodFilter_OverwriteExistingFilter_ReplacesInstance() {
        // first insertion
        MethodFilter first = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter("myFilter", first);
        // second insertion with the same key but a different filter
        MethodFilter second = new NamedMethodFilter(Object.class, "toString");
        WriteOptionsBuilder.addPermanentMethodFilter("myFilter", second);
        Map<String, MethodFilter> map = getBaseMethodFiltersMap();
        assertEquals(1, map.size(), "Map should still contain only one entry after overwriting.");
        assertSame(second, map.get("myFilter"), "The value associated with \"myFilter\" must be the second filter (overwritten).");
    }

    @Test
    void addPermanentMethodFilter_EmptyStringName_StoredCorrectly() {
        MethodFilter filter = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter("", filter);
        Map<String, MethodFilter> map = getBaseMethodFiltersMap();
        assertTrue(map.containsKey(""), "Empty string should be a valid key in the map.");
        assertSame(filter, map.get(""), "The filter stored under the empty string key must match the added instance.");
    }

    @Test
    void addPermanentMethodFilter_WhitespaceName_StoredCorrectly() {
        String whitespace = "   ";
        MethodFilter filter = new NamedMethodFilter(Object.class, "hashCode");
        WriteOptionsBuilder.addPermanentMethodFilter(whitespace, filter);
        Map<String, MethodFilter> map = getBaseMethodFiltersMap();
        assertTrue(map.containsKey(whitespace), "Whitespace string should be a valid key in the map.");
        assertSame(filter, map.get(whitespace), "The filter stored under the whitespace key must match the added instance.");
    }

    @Test
    void addPermanentMethodFilter_MultipleDistinctFilters_BothStored() {
        // filter A
        MethodFilter filterA = new DefaultMethodFilter();
        WriteOptionsBuilder.addPermanentMethodFilter("filterA", filterA);
        // filter B – a different NamedMethodFilter instance
        MethodFilter filterB = new NamedMethodFilter(String.class, "length");
        WriteOptionsBuilder.addPermanentMethodFilter("filterB", filterB);
        Map<String, MethodFilter> map = getBaseMethodFiltersMap();
        assertEquals(2, map.size(), "Map should contain exactly two entries after adding two distinct filters.");
        assertTrue(map.containsKey("filterA"), "Map must contain key \"filterA\".");
        assertTrue(map.containsKey("filterB"), "Map must contain key \"filterB\".");
        assertSame(filterA, map.get("filterA"), "Instance for \"filterA\" must be the one originally added.");
        assertSame(filterB, map.get("filterB"), "Instance for \"filterB\" must be the one originally added.");
    }
}
