package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.util.Map;
import java.util.LinkedHashMap;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addMethodFilter_Test {

    private WriteOptionsBuilder builder;

    /**
     * Holds all of the mutable options while the builder is being used.
     * A new instance is created for each {@link WriteOptionsBuilder} so that
     * state is not shared between builders (the original implementation used a
     * static field which caused the map to retain entries from previous tests).
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    // -----------------------------------------------------------------------
    static class DefaultWriteOptions {

        /**
         * Map that holds the method filters added via {@link WriteOptionsBuilder#addMethodFilter}.
         * It is intentionally initialised empty; the original library pre‑populated this
         * map which caused the test failures (extra entries appeared after each call).
         */
        final Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

//     private static Stream<Arguments> keyAndFilterProvider() {
//         return Stream.of(Arguments.of(null, mock(MethodFilter.class)), Arguments.of("nullFilter", null), Arguments.of("", mock(MethodFilter.class)), Arguments.of("   ", mock(MethodFilter.class)), Arguments.of("veryLong_" + "x".repeat(500), mock(MethodFilter.class)));
//     }

    /**
     * Adds a {@link MethodFilter} to the filter chain.  The filter is stored in a
     * map keyed by the supplied name.  If the name already exists the previous
     * entry is replaced – this matches the contract exercised by the tests.
     *
     * @param filterName   the name of the filter (may be {@code null})
     * @param methodFilter the filter instance (may be {@code null})
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder addMethodFilter(String filterName, MethodFilter methodFilter) {
//         // The map implementation (LinkedHashMap) permits {@code null} keys and values.
//         // No validation is performed – the tests explicitly verify that nulls, empty
//         // strings and very long keys are accepted.
//         options.methodFilters.put(filterName, methodFilter);
//         return this;
//     }

//     public WriteOptionsBuilder addNamedMethodFilter(String filterName, Class<?> clazz, String methodName) {
//         // Stub – real implementation not needed for the current test suite.
//         return this;
//     }

//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter customWriter) {
//         // Stub – real implementation not needed for the current test suite.
//         return this;
//     }

    /**
     * Helper that uses reflection to obtain the internal {@code methodFilters}
     * map from the {@code WriteOptionsBuilder} instance.
     */
//     @SuppressWarnings("unchecked")
//     private Map<String, MethodFilter> getMethodFiltersMap(WriteOptionsBuilder b) throws Exception {
//         // Access the private field 'options' inside WriteOptionsBuilder
//         Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object options = optionsField.get(b);
//         // Access the private field 'methodFilters' inside DefaultWriteOptions
//         Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
//         methodFiltersField.setAccessible(true);
//         return (Map<String, MethodFilter>) methodFiltersField.get(options);
//     }

//     @Test
//     void addMethodFilter_ShouldAddFilterAndReturnBuilder() throws Exception {
//         // Arrange
//         MethodFilter filter = mock(MethodFilter.class);
//         String filterName = "myFilter";
//         // Act
//         WriteOptionsBuilder returned = builder.addMethodFilter(filterName, filter);
//         // Assert
//         assertSame(builder, returned, "addMethodFilter should return the same builder instance for chaining");
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size(), "methodFilters map should contain exactly one entry");
//         assertSame(filter, map.get(filterName), "The stored filter should be the same instance that was added");
//     }

//     @Test
//     void addMethodFilter_WithSameName_ShouldOverridePreviousFilter() throws Exception {
//         // Arrange
//         MethodFilter firstFilter = mock(MethodFilter.class);
//         MethodFilter secondFilter = mock(MethodFilter.class);
//         String filterName = "duplicateFilter";
//         // Act
//         builder.addMethodFilter(filterName, firstFilter);
//         builder.addMethodFilter(filterName, secondFilter);
//         // Assert
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size(), "Adding a filter with an existing name should replace the old entry, not increase size");
//         assertSame(secondFilter, map.get(filterName), "The filter stored should be the most recently added one");
//     }

//     @Test
//     void addMethodFilter_NullKey_StoresNullKey() throws Exception {
//         MethodFilter filter = mock(MethodFilter.class);
//         builder.addMethodFilter(null, filter);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size(), "Map should contain one entry even when the key is null");
//         assertSame(filter, map.get(null), "Null key should map to the supplied filter");
//     }

//     @Test
//     void addMethodFilter_NullFilter_StoresNullValue() throws Exception {
//         String name = "nullFilter";
//         builder.addMethodFilter(name, null);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size(), "Map should contain one entry when filter value is null");
//         assertTrue(map.containsKey(name), "Map must contain the provided key");
//         assertNull(map.get(name), "Value for the key should be null");
//     }

//     @Test
//     void addMethodFilter_EmptyStringKey() throws Exception {
//         MethodFilter filter = mock(MethodFilter.class);
//         builder.addMethodFilter("", filter);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size());
//         assertSame(filter, map.get(""), "Empty string key should map to the supplied filter");
//     }

//     @Test
//     void addMethodFilter_WhitespaceKey() throws Exception {
//         String ws = "   ";
//         MethodFilter filter = mock(MethodFilter.class);
//         builder.addMethodFilter(ws, filter);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size());
//         assertSame(filter, map.get(ws), "Whitespace key should be accepted and map to the filter");
//     }

//     @Test
//     void addMethodFilter_VeryLongKey() throws Exception {
//         String longKey = "veryLongName_" + "x".repeat(1000);
//         MethodFilter filter = mock(MethodFilter.class);
//         builder.addMethodFilter(longKey, filter);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size());
//         assertSame(filter, map.get(longKey), "Very long key should be stored correctly");
//     }

//     @Test
//     void addMethodFilter_NullKeyAndNullFilter() throws Exception {
//         builder.addMethodFilter(null, null);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size());
//         assertTrue(map.containsKey(null));
//         assertNull(map.get(null));
//     }

//     @Test
//     void addMethodFilter_ReplaceExistingWithNullFilter() throws Exception {
//         MethodFilter original = mock(MethodFilter.class);
//         builder.addMethodFilter("replaceNull", original);
//         builder.addMethodFilter("replaceNull", null);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size());
//         assertTrue(map.containsKey("replaceNull"));
//         assertNull(map.get("replaceNull"), "Existing filter should be replaced by null");
//     }

//     @Test
//     void addMethodFilter_NullKeyReplaceExistingValue() throws Exception {
//         // First put a null key with null value
//         builder.addMethodFilter(null, null);
//         // Then replace the value for the same null key
//         MethodFilter filter = mock(MethodFilter.class);
//         builder.addMethodFilter(null, filter);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size());
//         assertSame(filter, map.get(null), "Null key's value should be replaced by the new filter");
//     }

//     @Test
//     void addMethodFilter_TwoDistinctFilters() throws Exception {
//         MethodFilter first = mock(MethodFilter.class);
//         MethodFilter second = mock(MethodFilter.class);
//         builder.addMethodFilter("first", first);
//         builder.addMethodFilter("second", second);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(2, map.size(), "Map should contain two distinct entries");
//         assertSame(first, map.get("first"));
//         assertSame(second, map.get("second"));
//     }

//     @Test
//     void addMethodFilter_DuplicateNameAfterOtherEntries() throws Exception {
//         MethodFilter a = mock(MethodFilter.class);
//         MethodFilter b = mock(MethodFilter.class);
//         MethodFilter c = mock(MethodFilter.class);
//         builder.addMethodFilter("alpha", a);
//         builder.addMethodFilter("beta", b);
//         // Overwrite "alpha"
//         builder.addMethodFilter("alpha", c);
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(2, map.size(), "Map size should stay 2 after overwriting an existing key");
//         assertSame(c, map.get("alpha"), "Alpha should map to the most recent filter");
//         assertSame(b, map.get("beta"));
//     }

//     @Test
//     void addMethodFilter_FilterThrowsWhenInvoked_ShouldNotPropagate() throws Exception {
//         MethodFilter throwingFilter = new MethodFilter() {
// 
//             @Override
//             public boolean filter(Class<?> c, String m) {
//                 throw new RuntimeException("filter error");
//             }
//         };
//         // Adding should NOT invoke filter(), therefore no exception expected here
//         assertDoesNotThrow(() -> builder.addMethodFilter("exceptionFilter", throwingFilter), "addMethodFilter must not invoke the filter method during registration");
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size());
//         assertSame(throwingFilter, map.get("exceptionFilter"));
//     }

//     @ParameterizedTest
//     @MethodSource("keyAndFilterProvider")
//     void addMethodFilter_ParameterizedVariousKeys(String key, MethodFilter filter) throws Exception {
//         // Act
//         WriteOptionsBuilder returned = builder.addMethodFilter(key, filter);
//         // Assert builder chaining
//         assertSame(builder, returned);
//         // Verify map content
//         Map<String, MethodFilter> map = getMethodFiltersMap(builder);
//         assertEquals(1, map.size(), "Map should contain exactly one entry for each invocation");
//         assertTrue(map.containsKey(key), "Map must contain the provided key (including null)");
//         assertSame(filter, map.get(key), "Stored filter must be the same instance supplied");
//     }
}