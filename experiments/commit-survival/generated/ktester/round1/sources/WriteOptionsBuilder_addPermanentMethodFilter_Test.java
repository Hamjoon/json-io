package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentMethodFilter_Test {

    /**
     * A mock {@link MethodFilter} used in the tests.
     */
    @Mock
    private MethodFilter mockFilter;

    /**
     * Save the original content of the static map so we can restore it after all tests.
     */
    private static java.util.Map<String, MethodFilter> originalMapSnapshot;

    @BeforeAll
    static void setupBeforeAll() {
        // Take a shallow copy of the current map content (if any) so we can restore it later.
        originalMapSnapshot = new HashMap<>(getBaseMethodFilters());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean slate for each test.
        getBaseMethodFilters().clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test in case a test forgets to clear the map.
        getBaseMethodFilters().clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original map content to avoid side‑effects for other test classes.
        Map<String, MethodFilter> map = getBaseMethodFilters();
        map.clear();
        map.putAll(originalMapSnapshot);
    }

    @Test
    void addPermanentMethodFilter_ShouldStoreFilterInMap() {
        // given
        String filterName = "myFilter";
        // when
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, mockFilter);
        // then
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertTrue(map.containsKey(filterName), "The map should contain the newly added filter name.");
        assertSame(mockFilter, map.get(filterName), "The stored filter should be the same instance that was passed in.");
    }

    @Test
    void addPermanentMethodFilter_WithExistingKey_ShouldOverwritePreviousFilter() {
        // given
        String filterName = "duplicateFilter";
        MethodFilter firstFilter = mock(MethodFilter.class);
        MethodFilter secondFilter = mock(MethodFilter.class);
        // first insertion
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, firstFilter);
        assertSame(firstFilter, getBaseMethodFilters().get(filterName));
        // when – add another filter with the same name
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, secondFilter);
        // then – the map should now hold the second filter
        assertSame(secondFilter, getBaseMethodFilters().get(filterName), "A second call with the same name should replace the previous filter.");
    }

    @Test
    void addPermanentMethodFilter_NullName_ShouldThrowNPE() {
        MethodFilter filter = mock(MethodFilter.class);
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentMethodFilter(null, filter));
        assertTrue(getBaseMethodFilters().isEmpty(), "Map must stay empty after NPE");
    }

    @Test
    void addPermanentMethodFilter_NullFilter_ShouldThrowNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentMethodFilter("nullFilter", null));
        assertTrue(getBaseMethodFilters().isEmpty(), "Map must stay empty after NPE");
    }

    @Test
    void addPermanentMethodFilter_BothNull_ShouldThrowNPEAndLeaveMapUnchanged() {
        int sizeBefore = getBaseMethodFilters().size();
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentMethodFilter(null, null));
        assertEquals(sizeBefore, getBaseMethodFilters().size(), "Map size must remain unchanged after failing call");
    }

    @Test
    void addPermanentMethodFilter_EmptyStringKey_ShouldStoreFilter() {
        String name = "";
        MethodFilter filter = mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter(name, filter);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertEquals(1, map.size());
        assertSame(filter, map.get(name));
    }

    @Test
    void addPermanentMethodFilter_WhitespaceKey_ShouldStoreFilter() {
        String name = "   ";
        MethodFilter filter = mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter(name, filter);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertEquals(1, map.size());
        assertSame(filter, map.get(name));
    }

    @Test
    void addPermanentMethodFilter_SpecialCharactersKey_ShouldStoreFilter() {
        String name = "filter!@#";
        MethodFilter filter = mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter(name, filter);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertEquals(1, map.size());
        assertSame(filter, map.get(name));
    }

    @Test
    void addPermanentMethodFilter_SameFilterInstanceUnderTwoNames_ShouldCreateTwoEntries() {
        MethodFilter shared = mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter("firstFilter", shared);
        WriteOptionsBuilder.addPermanentMethodFilter("secondFilter", shared);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertEquals(2, map.size());
        assertSame(shared, map.get("firstFilter"));
        assertSame(shared, map.get("secondFilter"));
    }

    @Test
    void addPermanentMethodFilter_CaseSensitiveKeys_ShouldBeDistinct() {
        MethodFilter filterA = mock(MethodFilter.class);
        MethodFilter filterB = mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter("CaseSensitive", filterA);
        WriteOptionsBuilder.addPermanentMethodFilter("casesensitive", filterB);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertEquals(2, map.size());
        assertSame(filterA, map.get("CaseSensitive"));
        assertSame(filterB, map.get("casesensitive"));
    }

    @Test
    void addPermanentMethodFilter_WithPreExistingEntries_ShouldOnlyIncreaseSizeByOne() {
        // pre‑populate the map with three dummy entries
        WriteOptionsBuilder.addPermanentMethodFilter("a", mock(MethodFilter.class));
        WriteOptionsBuilder.addPermanentMethodFilter("b", mock(MethodFilter.class));
        WriteOptionsBuilder.addPermanentMethodFilter("c", mock(MethodFilter.class));
        int preSize = getBaseMethodFilters().size();
        MethodFilter newFilter = mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter("newLargeFilter", newFilter);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertEquals(preSize + 1, map.size(), "Map size should increase by exactly one");
        assertSame(newFilter, map.get("newLargeFilter"));
    }

//     @Test
//     void addPermanentMethodFilter_LambdaImplementation_ShouldBeStored() {
//         // always reject
//         MethodFilter lambda = (Method m) -> false;
//         WriteOptionsBuilder.addPermanentMethodFilter("lambdaFilter", lambda);
//         assertEquals(1, WriteOptionsBuilder.BASE_METHOD_FILTERS.size());
//         MethodFilter stored = WriteOptionsBuilder.BASE_METHOD_FILTERS.get("lambdaFilter");
//         assertNotNull(stored);
//         // Verify the lambda behaviour on a dummy method
//         Method dummyMethod = Object.class.getMethods()[0];
//         assertFalse(stored.include(dummyMethod));
//     }

    /**
     * Helper to obtain the private static {@code BASE_METHOD_FILTERS} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> getBaseMethodFilters() {
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
            f.setAccessible(true);
            return (Map<String, MethodFilter>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void addPermanentMethodFilter_MockImplementation_ShouldBeStored() {
        // Use a mock to represent a filter that always returns false.
        MethodFilter mockFilter = mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter("mockFilter", mockFilter);
        Map<String, MethodFilter> map = getBaseMethodFilters();
        assertEquals(1, map.size());
        MethodFilter stored = map.get("mockFilter");
        assertNotNull(stored);
        assertSame(mockFilter, stored);
    }
}