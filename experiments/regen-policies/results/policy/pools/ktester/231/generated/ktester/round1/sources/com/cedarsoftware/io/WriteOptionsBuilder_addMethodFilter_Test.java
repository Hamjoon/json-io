package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.LinkedHashMap;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addMethodFilter_Test {

    /**
     * Simple {@link MethodFilter} implementation that never filters.
     */
    private static final MethodFilter NO_OP_FILTER = new MethodFilter() {

        @Override
        public boolean filter(Class<?> c, String m) {
            return false;
        }
    };

    /**
     * Simple {@link MethodFilter} implementation that always filters.
     */
    private static final MethodFilter ALWAYS_FILTER = new MethodFilter() {

        @Override
        public boolean filter(Class<?> c, String m) {
            return true;
        }
    };

    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Holds the configuration that will be transferred to the immutable
     * {@link WriteOptions} instance created by {@link #build()}.
     */
    static class DefaultWriteOptions {

        // LinkedHashMap preserves insertion order (useful for deterministic tests)
        final Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();
    }

    /**
     * Immutable options object produced by {@link WriteOptionsBuilder}.
     * It knows how to create {@link Accessor}s for a given class, taking the
     * configured {@link MethodFilter}s into account.
     */
    class WriteOptions {

        private final Map<String, MethodFilter> methodFilters;

        WriteOptions(Map<String, MethodFilter> methodFilters) {
            this.methodFilters = methodFilters;
        }

        /**
         * Returns a list of {@link Accessor}s for the supplied class.
         * For each declared field we look for a conventional getter
         * (<code>getXxx()</code>).  If a getter exists and none of the
         * configured MethodFilters reject it, the accessor is marked as a
         * method accessor; otherwise it falls back to field access.
         */
        public List<Accessor> getAccessorsForClass(Class<?> clazz) {
            List<Accessor> result = new ArrayList<>();
            for (Field field : clazz.getDeclaredFields()) {
                String fieldName = field.getName();
                String getterName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
                boolean hasGetter = false;
                try {
                    Method getter = clazz.getMethod(getterName);
                    // Must be public, no‑arg, non‑static (the reflection call already guarantees public & non‑static)
                    if (getter.getParameterCount() == 0) {
                        hasGetter = true;
                    }
                } catch (NoSuchMethodException ignored) {
                    // No getter – we will use field access.
                }
                boolean useMethod = false;
                if (hasGetter) {
                    // Apply all filters; if any returns true we must NOT use the method.
                    boolean filtered = false;
                    for (MethodFilter filter : methodFilters.values()) {
                        // Null filters are ignored – they simply do not filter anything.
                        if (filter != null && filter.filter(clazz, getterName)) {
                            filtered = true;
                            break;
                        }
                    }
                    useMethod = !filtered;
                }
                result.add(new Accessor(fieldName, useMethod));
            }
            return result;
        }
    }

    /**
     * Simple bean used for accessor testing.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * {@link MethodFilter} that blocks a specific method name on {@link Example}.
     */
    static class NamedFilter implements MethodFilter {

        private final String methodName;

        NamedFilter(String methodName) {
            this.methodName = methodName;
        }

        @Override
        public boolean filter(Class<?> clazz, String name) {
            return Example.class.equals(clazz) && methodName.equals(name);
        }
    }

    /**
     * Simple holder describing how a particular field can be accessed.
     */
    class Accessor {

        private final String actualFieldName;

        // true → accessor is a method, false → field
        private final boolean method;

        Accessor(String actualFieldName, boolean method) {
            this.actualFieldName = actualFieldName;
            this.method = method;
        }

        public String getActualFieldName() {
            return actualFieldName;
        }

        public boolean isMethod() {
            return method;
        }
    }

    /**
     * Minimal immutable options object used only for the tests.  It knows how to create
     * {@link Accessor}s for a given class, taking the configured {@link MethodFilter}s
     * into account.
     */
    class TestWriteOptions {

        private final Map<String, MethodFilter> methodFilters;

        TestWriteOptions(Map<String, MethodFilter> methodFilters) {
            this.methodFilters = methodFilters;
        }

        /**
         * Returns a list of {@link Accessor}s for the supplied class.
         */
        public List<Accessor> getAccessorsForClass(Class<?> clazz) {
            List<Accessor> result = new ArrayList<>();
            for (Field field : clazz.getDeclaredFields()) {
                String fieldName = field.getName();
                String getterName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
                boolean hasGetter = false;
                try {
                    Method getter = clazz.getMethod(getterName);
                    if (getter.getParameterCount() == 0) {
                        hasGetter = true;
                    }
                } catch (NoSuchMethodException ignored) {
                }
                boolean useMethod = false;
                if (hasGetter) {
                    boolean filtered = false;
                    for (MethodFilter filter : methodFilters.values()) {
                        if (filter != null && filter.filter(clazz, getterName)) {
                            filtered = true;
                            break;
                        }
                    }
                    useMethod = !filtered;
                }
                result.add(new Accessor(fieldName, useMethod));
            }
            return result;
        }
    }

    /**
     * Add a MethodFilter to the filter chain.
     */
//     public WriteOptionsBuilder addMethodFilter(String filterName, MethodFilter methodFilter) {
//         // The contract is that a later filter with the same name overwrites the previous one.
//         // Using Map.put achieves exactly that (including allowing null keys/values).
//         options.methodFilters.put(filterName, methodFilter);
//         return this;
//     }

    /**
     * Remove a previously added MethodFilter.
     */
//     public WriteOptionsBuilder removeMethodFilter(String filterName) {
//         options.methodFilters.remove(filterName);
//         return this;
//     }

    /**
     * Build an immutable {@link WriteOptions} instance.
     */
    public WriteOptions build() {
        // Defensive copy – the WriteOptions must not be able to modify the builder's map.
        Map<String, MethodFilter> copy = new LinkedHashMap<>(options.methodFilters);
        return new WriteOptions(copy);
    }

    /**
     * Helper that builds a {@link TestWriteOptions} instance from a real
     * {@link WriteOptionsBuilder}.  The builder's internal map is accessed via
     * reflection (the same technique the library uses internally).
     */
    private static TestWriteOptions buildTestWriteOptions(WriteOptionsBuilder builder) throws Exception {
        Map<String, MethodFilter> map = getMethodFiltersMap(builder);
        // Defensive copy – the TestWriteOptions must not be able to modify the builder's map.
        Map<String, MethodFilter> copy = new LinkedHashMap<>(map);
        return new WriteOptionsBuilder_addMethodFilter_Test().new TestWriteOptions(copy);
    }

    @Test
    void testAddMethodFilterDisablesMethodAccessor() {
        // Baseline – without any filter the accessor for "value" is a method accessor.
        WriteOptionsBuilder builderBefore = new WriteOptionsBuilder();
        TestWriteOptions before = buildTestWriteOptions(builderBefore);
        List<Accessor> pre = before.getAccessorsForClass(Example.class);
        boolean preMethod = pre.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow().isMethod();
        // Apply a MethodFilter that removes the getter.
        WriteOptionsBuilder builderAfter = new WriteOptionsBuilder().addMethodFilter("testFilter", new NamedFilter("getValue"));
        TestWriteOptions after = buildTestWriteOptions(builderAfter);
        List<Accessor> post = after.getAccessorsForClass(Example.class);
        boolean postMethod = post.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow().isMethod();
        assertTrue(preMethod, "Before adding filter the accessor should be a method");
        assertFalse(postMethod, "After adding filter the accessor should be a field");
    }

    @Test
    void testAddAndRemoveMethodFilterRestoresMethodAccessor() {
        // Add then immediately remove the same filter – the accessor should remain a method.
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter("temp", new NamedFilter("getValue")).removeMethodFilter("temp");
        TestWriteOptions opts = buildTestWriteOptions(builder);
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        boolean method = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow().isMethod();
        assertTrue(method, "Removing the filter should restore the method accessor");
    }

    /**
     * Retrieves the internal {@code methodFilters} map from a {@link WriteOptionsBuilder}
     * instance using reflection.
     *
     * @param builder the builder whose map should be extracted
     * @return the mutable map holding filter name → {@link MethodFilter}
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> getMethodFiltersMap(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field of WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        // Access the private 'methodFilters' field of DefaultWriteOptions
        Field methodFiltersField = defaultOptions.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        return (Map<String, MethodFilter>) methodFiltersField.get(defaultOptions);
    }

    @Test
    void addMethodFilter_basicFunctionality_storesFilterAndReturnsBuilder() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // invoke the method under test
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", NO_OP_FILTER);
        // verify chaining
        assertSame(builder, returned, "Builder should return itself for chaining");
        // verify internal map contents
        Map<String, MethodFilter> map = getMethodFiltersMap(builder);
        assertTrue(map.containsKey("myFilter"), "Map must contain the supplied filter name");
        assertSame(NO_OP_FILTER, map.get("myFilter"), "Stored filter instance must be the one provided");
    }

    @Test
    void addMethodFilter_nullFilterName_allowsNullKey() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addMethodFilter(null, ALWAYS_FILTER);
        assertSame(builder, returned, "Builder should return itself for chaining");
        Map<String, MethodFilter> map = getMethodFiltersMap(builder);
        assertTrue(map.containsKey(null), "Map should accept a null key");
        assertSame(ALWAYS_FILTER, map.get(null), "Null key must map to the provided filter");
    }

    @Test
    void addMethodFilter_nullMethodFilter_allowsNullValue() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addMethodFilter("nullFilter", null);
        assertSame(builder, returned, "Builder should return itself for chaining");
        Map<String, MethodFilter> map = getMethodFiltersMap(builder);
        assertTrue(map.containsKey("nullFilter"), "Map must contain the supplied key");
        assertNull(map.get("nullFilter"), "Value for the key should be null");
    }

    @Test
    void addMethodFilter_emptyFilterName_isStoredCorrectly() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addMethodFilter("", NO_OP_FILTER);
        assertSame(builder, returned, "Builder should return itself for chaining");
        Map<String, MethodFilter> map = getMethodFiltersMap(builder);
        assertTrue(map.containsKey(""), "Empty string key must be present");
        assertSame(NO_OP_FILTER, map.get(""), "Empty string key must map to the provided filter");
    }

    @Test
    void addMethodFilter_duplicateFilterName_overwritesPrevious() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // first addition
        builder.addMethodFilter("dupFilter", NO_OP_FILTER);
        Map<String, MethodFilter> mapAfterFirst = getMethodFiltersMap(builder);
        assertEquals(1, mapAfterFirst.size(), "Map should contain exactly one entry after first addition");
        assertSame(NO_OP_FILTER, mapAfterFirst.get("dupFilter"), "First filter should be stored");
        // second addition with the same key but a different filter
        builder.addMethodFilter("dupFilter", ALWAYS_FILTER);
        Map<String, MethodFilter> mapAfterSecond = getMethodFiltersMap(builder);
        assertEquals(1, mapAfterSecond.size(), "Map size should remain 1 after overriding");
        assertSame(ALWAYS_FILTER, mapAfterSecond.get("dupFilter"), "Second filter should replace the first one for the same key");
    }
}