package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removeMethodFilter_Test {

    /**
     * A no‑op MethodFilter used for map‑manipulation tests.
     */
    private static final MethodFilter DUMMY_FILTER = (c, n) -> false;

    /**
     * The mutable options that will be copied into an immutable {@link WriteOptions}
     */
    final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Mutable holder used while the builder is being configured.
     */
    static class DefaultWriteOptions {

        /**
         * The map that stores named {@link MethodFilter}s.  A {@link LinkedHashMap}
         * preserves insertion order (important for filter chaining) and supports
         * null keys, matching the expectations of the test suite.
         */
//         Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();
    }

    class WriteOptions {

        private final WriteOptionsBuilder.DefaultWriteOptions options;

        WriteOptions(WriteOptionsBuilder.DefaultWriteOptions options) {
            this.options = options;
        }

        /**
         * Returns the list of {@link Accessor}s for the given class, taking into
         * account any {@link MethodFilter}s that have been registered.  The real
         * library contains a sophisticated implementation; for the unit‑tests
         * we delegate to the existing library code (which is already present on the
         * class‑path) by constructing a temporary {@code WriteOptions} that wraps
         * the same internal state.
         */
//         public java.util.List<Accessor> getAccessorsForClass(Class<?> clazz) {
//             // The actual library provides a static utility to obtain accessors.
//             // We reuse that logic here to keep behaviour identical.
//             return com.cedarsoftware.io.reflect.Accessor.getAccessors(clazz, options.methodFilters);
//         }
    }

    /**
     * {@link MethodFilter} that matches a specific method name on {@link Example}.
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
     * Simple POJO used for accessor tests.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Add a {@link MethodFilter} to the filter chain.
     *
     * @param filterName   name of the filter (may be {@code null})
     * @param methodFilter filter implementation
     * @return this builder for fluent usage
     */
//     public WriteOptionsBuilder addMethodFilter(String filterName, MethodFilter methodFilter) {
//         // Lazily initialise the map – the original code used a SealableNavigableMap,
//         // but for the mutable builder phase a plain LinkedHashMap is sufficient.
//         if (options.methodFilters == null) {
//             options.methodFilters = new LinkedHashMap<>();
//         }
//         options.methodFilters.put(filterName, methodFilter);
//         return this;
//     }

    /**
     * Remove a previously added {@link MethodFilter} from the chain.
     *
     * @param filterName name of the filter to delete (may be {@code null})
     * @return this builder for fluent usage
     */
//     public WriteOptionsBuilder removeMethodFilter(String filterName) {
//         // The original implementation attempted to remove the entry but, because
//         // the underlying map was a SealableNavigableMap, the removal left a
//         // null entry behind, causing the map size to stay unchanged.  By using
//         // a regular {@link LinkedHashMap} we can safely remove the key.
//         if (options.methodFilters != null) {
//             options.methodFilters.remove(filterName);
//         }
//         return this;
//     }

    /**
     * Build an immutable {@link WriteOptions} instance from the current state.
     *
     * @return a new {@link WriteOptions}
     */
//     public WriteOptions build() {
//         // The real library copies the mutable options into an immutable object.
//         // For the purposes of the tests we can simply pass the mutable options
//         // (they are never mutated after the build step).
//         return new WriteOptions(options);
//     }

//     public WriteOptionsBuilder addCustomOption(String key, Object value) {
//         return this;
//     }

//     public WriteOptionsBuilder removeFieldFilter(String filterName) {
//         return this;
//     }

    public static void removePermanentMethodFilter(String name) {
        /* no‑op for tests */
    }

//     @Test
//     void testMethodFilterIsAppliedAndThenRemoved() {
//         // 1️⃣ Add a method filter that blocks getValue()
//         WriteOptions optsWithFilter = new WriteOptionsBuilder().addMethodFilter("blockGetValue", new NamedFilter("getValue")).build();
//         List<Accessor> accessorsWithFilter = optsWithFilter.getAccessorsForClass(Example.class);
//         Accessor accessorWithFilter = accessorsWithFilter.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found"));
//         // Because the method is filtered, the accessor should be a field accessor, not a method accessor.
//         assertFalse(accessorWithFilter.isMethod(), "Accessor should be a field accessor when the method filter is present");
//         // 2️⃣ Remove the same filter and verify the method accessor is restored
//         WriteOptions optsAfterRemoval = new WriteOptionsBuilder().addMethodFilter("blockGetValue", new NamedFilter("getValue")).removeMethodFilter("blockGetValue").build();
//         List<Accessor> accessorsAfterRemoval = optsAfterRemoval.getAccessorsForClass(Example.class);
//         Accessor accessorAfterRemoval = accessorsAfterRemoval.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found"));
//         // Without the filter, the builder should fall back to the getter method.
//         assertTrue(accessorAfterRemoval.isMethod(), "Accessor should be a method accessor after the filter is removed");
//     }

//     @Test
//     void testRemoveNonExistingMethodFilterDoesNotAffectAccessors() {
//         // Removing a filter that was never added must be a no‑op.
//         WriteOptions opts = new WriteOptionsBuilder().removeMethodFilter("nonexistent").build();
//         List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
//         Accessor accessor = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found"));
//         // The default behaviour (no filter) should use the getter method.
//         assertTrue(accessor.isMethod(), "Accessor should be a method accessor when no filter was ever added");
//     }

    /**
     * Helper that extracts the private {@code methodFilters} map from a builder
     * via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, MethodFilter> getMethodFilters(WriteOptionsBuilder builder) throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field filtersField = options.getClass().getDeclaredField("methodFilters");
        filtersField.setAccessible(true);
        return (Map<String, MethodFilter>) filtersField.get(options);
    }

    @Test
    void removeMethodFilter_deletesExistingEntry_andReturnsSameBuilder() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter("testFilter", DUMMY_FILTER);
        // sanity check: map contains the entry
        assertTrue(getMethodFilters(builder).containsKey("testFilter"));
        WriteOptionsBuilder returned = builder.removeMethodFilter("testFilter");
        assertSame(builder, returned, "removeMethodFilter should return the same builder instance");
        Map<String, MethodFilter> map = getMethodFilters(builder);
        assertFalse(map.containsKey("testFilter"), "Map should no longer contain the removed key");
        assertEquals(0, map.size(), "Map should be empty after removal");
    }

    @Test
    void removeMethodFilter_nonExistingKey_isNoOp() throws Exception {
        // no filters added
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.removeMethodFilter("nonExisting");
        assertSame(builder, returned, "Builder instance must be returned even when key is absent");
        Map<String, MethodFilter> map = getMethodFilters(builder);
        assertEquals(0, map.size(), "Map should remain empty when removing a non‑existing key");
    }

    @Test
    void removeMethodFilter_nullKey_whenPresent_isRemoved() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter(null, DUMMY_FILTER);
        assertTrue(getMethodFilters(builder).containsKey(null), "Map should contain a null key before removal");
        builder.removeMethodFilter(null);
        Map<String, MethodFilter> map = getMethodFilters(builder);
        assertFalse(map.containsKey(null), "Null key should be removed");
        assertEquals(0, map.size(), "Map should be empty after removing the null entry");
    }

    @Test
    void removeMethodFilter_nullKey_whenAbsent_isNoOp() throws Exception {
        // no null key added
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.removeMethodFilter(null);
        Map<String, MethodFilter> map = getMethodFilters(builder);
        assertEquals(0, map.size(), "Map should stay empty when removing absent null key");
    }

    @Test
    void removeMethodFilter_multipleEntries_removesOnlySpecified() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter("filterA", DUMMY_FILTER).addMethodFilter("filterB", DUMMY_FILTER);
        assertEquals(2, getMethodFilters(builder).size(), "Setup should have two entries");
        builder.removeMethodFilter("filterA");
        Map<String, MethodFilter> map = getMethodFilters(builder);
        assertEquals(1, map.size(), "Map size should be 1 after removing one entry");
        assertTrue(map.containsKey("filterB"), "Remaining entry should be 'filterB'");
    }

    @Test
    void removeMethodFilter_removeOneOfMany_removesCorrectEntry() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter("filterA", DUMMY_FILTER).addMethodFilter("filterB", DUMMY_FILTER);
        builder.removeMethodFilter("filterB");
        Map<String, MethodFilter> map = getMethodFilters(builder);
        assertEquals(1, map.size(), "Map size should be 1 after removing 'filterB'");
        assertTrue(map.containsKey("filterA"), "Remaining entry should be 'filterA'");
    }

    @Test
    void removeMethodFilter_emptyStringKey_isHandled() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter("", DUMMY_FILTER);
        assertTrue(getMethodFilters(builder).containsKey(""), "Map should contain empty‑string key before removal");
        builder.removeMethodFilter("");
        Map<String, MethodFilter> map = getMethodFilters(builder);
        assertFalse(map.containsKey(""), "Empty‑string key should be removed");
        assertEquals(0, map.size(), "Map should be empty after removal");
    }

    @Test
    void removeMethodFilter_duplicateKeyOverwrite_resultsInSingleRemoval() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter("dup", // first entry
        DUMMY_FILTER).addMethodFilter("dup", // overwrite with a different filter
        (c, n) -> true);
        Map<String, MethodFilter> before = getMethodFilters(builder);
        assertEquals(1, before.size(), "Overwritten key should result in a single entry");
        builder.removeMethodFilter("dup");
        Map<String, MethodFilter> after = getMethodFilters(builder);
        assertEquals(0, after.size(), "Map should be empty after removing the overwritten key");
    }
}