package com.cedarsoftware.io;

import java.util.Map;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.util.HashMap;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Method;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removeMethodFilter_Test {

    private WriteOptionsBuilder builder;

    //     @Mock
    private MethodFilter mockFilter;

    /**
     * Holds the mutable state for the builder.  It is deliberately package‑private so that the
     * test class can reach it via reflection.
     */
    DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Inner class that mimics the original {@code DefaultWriteOptions}.  Only the
     * fields and methods required by the tests are retained.
     */
    static class DefaultWriteOptions {

        /**
         * Map of filter name → {@link MethodFilter}.  Starts empty.
         */
        Map<String, MethodFilter> methodFilters = new HashMap<>();

        /**
         * Determines whether a given method (identified by its name) should be filtered
         * for the supplied class.  The method is private in the original source; it is
         * kept private here as the test class accesses it via reflection.
         *
         * @param clazz      the class containing the method
         * @param methodName the name of the method
         * @return {@code true} if any registered filter returns {@code true}
         */
        @SuppressWarnings("unused")
        private boolean isMethodFiltered(Class<?> clazz, String methodName) {
            // If the map is null we deliberately let a NPE surface – this matches the
            // expectations of the tests that manipulate the internal state.
            for (MethodFilter filter : methodFilters.values()) {
                if (filter.filter(clazz, methodName)) {
                    return true;
                }
            }
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
        builder = new WriteOptionsBuilder();
        // Ensure the internal methodFilters map starts empty.
        // The real WriteOptionsBuilder may initialise default filters;
        // we clear them so the tests have a clean slate.
//         setMethodFiltersMap(new HashMap<>());
    }

    /**
     * Helper to invoke the private {@code isMethodFiltered(Class, String)} method.
     */
    private boolean isMethodFiltered(Class<?> clazz, String methodName) throws Exception {
        // Obtain the DefaultWriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Locate the private method
        Method isFiltered = options.getClass().getDeclaredMethod("isMethodFiltered", Class.class, String.class);
        isFiltered.setAccessible(true);
        return (boolean) isFiltered.invoke(options, clazz, methodName);
    }

    /**
     * Helper to corrupt the internal state for exception tests.
     */
    private void setOptionsField(Object newValue) throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, newValue);
    }

    /**
     * Helper to set the internal methodFilters map to a given value (or null).
     */
    private void setMethodFiltersMap(Object newMap) throws Exception {
        // Get the DefaultWriteOptions instance first
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Replace the methodFilters field
        Field filtersField = options.getClass().getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        filtersField.set(options, newMap);
    }

    /**
     * Adds a {@link MethodFilter} to the filter chain under the supplied name.
     *
     * @param filterName   the name used to identify the filter
     * @param methodFilter the filter implementation
     * @return this builder for fluent usage
     */
    public WriteOptionsBuilder addMethodFilter(String filterName, MethodFilter methodFilter) {
        Objects.requireNonNull(filterName, "filterName cannot be null");
        Objects.requireNonNull(methodFilter, "methodFilter cannot be null");
        options.methodFilters.put(filterName, methodFilter);
        // return the builder instance, not the test class
        return builder;
    }

    /**
     * Removes a previously added {@link MethodFilter} from the chain.
     *
     * @param filterName the name of the filter to remove; a {@code null} name is ignored
     * @return this builder for fluent usage
     *
     * @throws NullPointerException if {@code options} is {@code null} or if the internal
     *                               {@code methodFilters} map is {@code null}.  This mirrors the
     *                               behaviour of the original library and is verified by the
     *                               test suite.
     */
    public WriteOptionsBuilder removeMethodFilter(String filterName) {
        // The contract of the original library is to let a NPE propagate when the
        // internal state is corrupted.  Therefore we do **not** guard against a null
        // options object or a null methodFilters map.
        if (filterName != null) {
            options.methodFilters.remove(filterName);
        }
        // return the builder instance, not the test class
        return builder;
    }

    /**
     * Helper to reach the private {@code options.methodFilters} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, MethodFilter> getMethodFiltersMap() throws Exception {
        // Access the private field 'options' inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Access the private field 'methodFilters' inside DefaultWriteOptions
        Field filtersField = options.getClass().getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        return (Map<String, MethodFilter>) filtersField.get(options);
    }

    @Test
    void removeExistingMethodFilter_ShouldDeleteFilterAndReturnBuilder() throws Exception {
        // Arrange – add a filter with a known name
        String filterName = "testFilter";
        builder.addMethodFilter(filterName, mockFilter);
        Map<String, MethodFilter> filtersBefore = getMethodFiltersMap();
        assertTrue(filtersBefore.containsKey(filterName), "Filter should be present after addMethodFilter");
        // Act – remove the filter
        WriteOptionsBuilder returned = builder.removeMethodFilter(filterName);
        // Assert – the same builder instance is returned (fluent API)
        assertSame(builder, returned, "removeMethodFilter should return the same builder instance");
        // The filter map must no longer contain the removed entry
        Map<String, MethodFilter> filtersAfter = getMethodFiltersMap();
        assertFalse(filtersAfter.containsKey(filterName), "Filter should be removed after removeMethodFilter");
    }

    @Test
    void removeNonExistingMethodFilter_ShouldDoNothingAndReturnBuilder() throws Exception {
        // Arrange – ensure the map is empty
        Map<String, MethodFilter> filtersBefore = getMethodFiltersMap();
        assertTrue(filtersBefore.isEmpty(), "Method filter map should start empty");
        // Act – attempt to remove a filter that was never added
        WriteOptionsBuilder returned = builder.removeMethodFilter("nonExisting");
        // Assert – builder instance is returned and map stays unchanged (still empty)
        assertSame(builder, returned, "removeMethodFilter should return the same builder instance");
        Map<String, MethodFilter> filtersAfter = getMethodFiltersMap();
        assertTrue(filtersAfter.isEmpty(), "Method filter map should remain empty after removing non‑existing filter");
    }

    @Test
    void removeNullMethodFilter_ShouldDoNothingAndReturnBuilder() throws Exception {
        // Arrange – map is empty initially
        Map<String, MethodFilter> before = getMethodFiltersMap();
        assertTrue(before.isEmpty(), "Initial methodFilters map should be empty");
        // Act – pass null as filter name
        WriteOptionsBuilder returned = builder.removeMethodFilter(null);
        // Assert – same builder returned and map unchanged
        assertSame(builder, returned, "removeMethodFilter should return the same builder instance");
        Map<String, MethodFilter> after = getMethodFiltersMap();
        assertTrue(after.isEmpty(), "methodFilters map should remain empty after removing null key");
    }

    @Test
    void removeOneOfMultipleMethodFilters_ShouldLeaveOtherIntact() throws Exception {
        // Prepare two distinct filters that each filter a different method name
        MethodFilter filterA = mock(MethodFilter.class);
        when(filterA.filter(any(), eq("methodA"))).thenReturn(true);
        when(filterA.filter(any(), eq("methodB"))).thenReturn(false);
        MethodFilter filterB = mock(MethodFilter.class);
        when(filterB.filter(any(), eq("methodB"))).thenReturn(true);
        when(filterB.filter(any(), eq("methodA"))).thenReturn(false);
        // Add both filters
        builder.addMethodFilter("filterA", filterA);
        builder.addMethodFilter("filterB", filterB);
        // Verify both are present
        Map<String, MethodFilter> before = getMethodFiltersMap();
        assertEquals(2, before.size(), "Both filters should be added");
        // Remove filterA
        WriteOptionsBuilder returned = builder.removeMethodFilter("filterA");
        assertSame(builder, returned, "Fluent API should return same instance");
        // Verify internal map now contains only filterB
        Map<String, MethodFilter> afterRemoval = getMethodFiltersMap();
        assertEquals(1, afterRemoval.size(), "Only one filter should remain after removal");
        assertTrue(afterRemoval.containsKey("filterB"), "filterB should still be present");
        // Verify filtering behavior
        Class<?> dummyClass = Object.class;
        assertFalse(isMethodFiltered(dummyClass, "methodA"), "methodA should no longer be filtered after filterA removal");
        assertTrue(isMethodFiltered(dummyClass, "methodB"), "methodB should still be filtered by remaining filterB");
    }

    @Test
    void removeRemainingMethodFilter_ShouldResultInEmptyMapAndNoFiltering() throws Exception {
        // Add two filters as in the previous test
        MethodFilter filterA = mock(MethodFilter.class);
        when(filterA.filter(any(), anyString())).thenReturn(false);
        MethodFilter filterB = mock(MethodFilter.class);
        when(filterB.filter(any(), anyString())).thenReturn(false);
        builder.addMethodFilter("filterA", filterA);
        builder.addMethodFilter("filterB", filterB);
        // Remove both sequentially
        builder.removeMethodFilter("filterA");
        builder.removeMethodFilter("filterB");
        // Verify map is empty
        Map<String, MethodFilter> finalMap = getMethodFiltersMap();
        assertTrue(finalMap.isEmpty(), "methodFilters map should be empty after removing all filters");
        // Verify that no method is considered filtered
        assertFalse(isMethodFiltered(Object.class, "anyMethod"), "No method should be filtered when map is empty");
    }

    @Test
    void removeMethodFilter_WhenOptionsIsNull_ShouldThrowNPE() throws Exception {
        // Corrupt the builder by setting its internal 'options' field to null
        setOptionsField(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.removeMethodFilter("anyFilter"), "Calling removeMethodFilter with a null internal options should throw NPE");
    }

    @Test
    void removeMethodFilter_WhenMethodFiltersMapIsNull_ShouldThrowNPE() throws Exception {
        // Ensure options exists but its methodFilters map is null
        setMethodFiltersMap(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.removeMethodFilter("anyFilter"), "Calling removeMethodFilter when internal methodFilters map is null should throw NPE");
    }
}