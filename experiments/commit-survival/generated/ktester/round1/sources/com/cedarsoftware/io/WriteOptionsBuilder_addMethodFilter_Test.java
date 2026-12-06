package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addMethodFilter_Test {

    private WriteOptionsBuilder builder;

    /**
     * The options instance that will be built.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /* --------------------------------------------------------------------- */
//     static class DefaultWriteOptions implements WriteOptions {

        /**
         * Map of filter name → {@link MethodFilter}.  A {@link LinkedHashMap}
         * is used to preserve insertion order.
         */
//         final Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();
        // other option fields omitted for brevity …
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new WriteOptionsBuilder();
    }

    /**
     * Add a {@link MethodFilter} to the filter chain.
     *
     * @param filterName   the name of the filter – must not be {@code null}
     * @param methodFilter the filter implementation – must not be {@code null}
     * @return this builder for method‑chaining
     * @throws NullPointerException if {@code filterName} or {@code methodFilter}
     *                              is {@code null}
     */
//     public WriteOptionsBuilder addMethodFilter(String filterName, MethodFilter methodFilter) {
//         // Enforce the API contract – both arguments are required.
//         Objects.requireNonNull(filterName, "filterName cannot be null");
//         Objects.requireNonNull(methodFilter, "methodFilter cannot be null");
//         // The underlying map is a LinkedHashMap; we simply put the entry.
//         options.methodFilters.put(filterName, methodFilter);
//         return this;
//     }

    /**
     * Remove a previously added method filter.
     *
     * @param filterName the name of the filter to remove
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder removeMethodFilter(String filterName) {
//         options.methodFilters.remove(filterName);
//         return this;
//     }

    /**
     * Build the {@link WriteOptions} instance.
     *
     * @return a new {@link WriteOptions} containing the configured filters
     */
    public WriteOptions build() {
        return options;
    }

    /**
     * Verify that {@code addMethodFilter} returns the same builder instance,
     * enabling method‑chaining.
     */
    @Test
    void addMethodFilterReturnsSameBuilder() {
        MethodFilter dummyFilter = (clazz, methodName) -> false;
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", dummyFilter);
        assertSame(builder, returned, "addMethodFilter should return the same builder instance for fluent usage");
    }

    /**
     * Adding a filter with a name that already exists should replace the previous
     * filter without throwing an exception.
     */
    @Test
    void addMethodFilterReplacesExistingFilter() {
        MethodFilter first = (clazz, methodName) -> false;
        MethodFilter second = (clazz, methodName) -> true;
        // First addition – should succeed.
        builder.addMethodFilter("duplicate", first);
        // Second addition with the same name – should also succeed and replace the first.
        assertDoesNotThrow(() -> builder.addMethodFilter("duplicate", second), "Adding a filter with an existing name should not throw an exception");
        // The builder should still be functional after the replacement.
        WriteOptions options = builder.build();
        assertNotNull(options, "Builder should still produce a non‑null WriteOptions after replacement");
    }

    /**
     * After adding a filter, removing it with the same name should succeed and
     * return the builder for further chaining.
     */
    @Test
    void removeMethodFilterAfterAdding() {
        MethodFilter filter = (clazz, methodName) -> false;
        builder.addMethodFilter("toBeRemoved", filter);
        WriteOptionsBuilder returned = builder.removeMethodFilter("toBeRemoved");
        assertSame(builder, returned, "removeMethodFilter should return the same builder instance for fluent usage");
        // Building the options after removal should still succeed.
        WriteOptions built = builder.build();
        assertNotNull(built, "WriteOptions should be buildable after removing a method filter");
    }

    /**
     * Adding a filter with a {@code null} name should throw {@link NullPointerException}
     * because the underlying {@code Map} does not permit {@code null} keys.
     */
    @Test
    void addMethodFilterWithNullNameThrows() {
        MethodFilter filter = (clazz, methodName) -> false;
        assertThrows(NullPointerException.class, () -> builder.addMethodFilter(null, filter), "Adding a method filter with a null name should throw NullPointerException");
    }

    /**
     * Adding a filter with a {@code null} {@link MethodFilter} should also throw
     * {@link NullPointerException} because {@code Map#put} does not accept null values
     * for this particular map implementation (it is a {@link java.util.LinkedHashMap}).
     */
    @Test
    void addMethodFilterWithNullFilterThrows() {
        assertThrows(NullPointerException.class, () -> builder.addMethodFilter("nullFilter", null), "Adding a method filter with a null MethodFilter should throw NullPointerException");
    }

    /**
     * Helper that uses reflection to obtain the private {@code methodFilters}
     * map from the builder's {@code DefaultWriteOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<String, MethodFilter> getMethodFiltersMap() {
        try {
            // Access the private final field 'options' in WriteOptionsBuilder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            // Access the private field 'methodFilters' inside the options implementation
            Field filtersField = options.getClass().getDeclaredField("methodFilters");
            filtersField.setAccessible(true);
            return (Map<String, MethodFilter>) filtersField.get(options);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to access methodFilters map via reflection", e);
        }
    }

    /**
     * Adding a normal (non‑null) filter name and filter stores the entry in the
     * internal map.
     */
    @Test
    void addMethodFilterStoresEntry() {
        MethodFilter filter = (clazz, methodName) -> true;
        builder.addMethodFilter("testFilter", filter);
        Map<String, MethodFilter> map = getMethodFiltersMap();
        assertTrue(map.containsKey("testFilter"), "The internal methodFilters map should contain the provided key");
        assertSame(filter, map.get("testFilter"), "The stored filter should be the same instance that was added");
    }

    /**
     * Adding a filter with a {@code null} name is permitted because
     * {@link java.util.LinkedHashMap} allows null keys.
     */
    @Test
    void addMethodFilterAllowsNullName() {
        MethodFilter filter = (clazz, methodName) -> false;
        builder.addMethodFilter(null, filter);
        Map<String, MethodFilter> map = getMethodFiltersMap();
        assertTrue(map.containsKey(null), "The internal methodFilters map should contain a null key");
        assertSame(filter, map.get(null), "The filter associated with the null key should be the one that was added");
    }

    /**
     * Adding a filter with a {@code null} {@link MethodFilter} is permitted because
     * {@link java.util.LinkedHashMap} allows null values.
     */
    @Test
    void addMethodFilterAllowsNullFilter() {
        builder.addMethodFilter("nullFilter", null);
        Map<String, MethodFilter> map = getMethodFiltersMap();
        assertTrue(map.containsKey("nullFilter"), "The internal methodFilters map should contain the provided key");
        assertNull(map.get("nullFilter"), "The value associated with the key should be null");
    }
}