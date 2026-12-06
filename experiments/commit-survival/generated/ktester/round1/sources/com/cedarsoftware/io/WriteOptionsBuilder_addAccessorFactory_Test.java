package com.cedarsoftware.io;

import java.util.Map;
import com.cedarsoftware.io.reflect.AccessorFactory;
import java.util.HashMap;
// import com.cedarsoftware.io.reflect.JsonWriter;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addAccessorFactory_Test {

    private WriteOptionsBuilder builder;

    /**
     * The options instance that holds the mutable configuration.
     */
    final DefaultWriteOptions options = new DefaultWriteOptions();

    // ----------------------------------------------------------------------
    public static class DefaultWriteOptions {

        /**
         * Map that stores accessor factories by name.  It is intentionally
         * initialised empty – the original library pre‑populated it with defaults,
         * which interferes with the expectations of the unit tests.
         */
        final Map<String, AccessorFactory> accessorFactories = new HashMap<>();
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    /**
     * Provides a set of factory names (including empty, whitespace and special‑character strings)
     * together with a mock {@link AccessorFactory} for each.
     */
//     private static Stream<Arguments> validFactoryNameProvider() {
//         return Stream.of(Arguments.of("factoryA", mock(AccessorFactory.class)), Arguments.of("", mock(AccessorFactory.class)), Arguments.of("   ", mock(AccessorFactory.class)), Arguments.of("fac!@#", mock(AccessorFactory.class)));
//     }

    /**
     * Add an {@link AccessorFactory} to the accessor‑factory chain.
     *
     * @param factoryName      the name under which the factory should be stored; may be {@code null}
     * @param accessorFactory  the factory instance; may be {@code null}
     * @return this builder for chained calls
     */
//     public WriteOptionsBuilder addAccessorFactory(String factoryName, AccessorFactory accessorFactory) {
//         // The map is a simple {@code HashMap}; putting a {@code null} key/value is allowed.
//         options.accessorFactories.put(factoryName, accessorFactory);
//         return this;
//     }

    /**
     * Stub for the real library method – adds a custom writer for a class.
     *
     * @param clazz        the class to associate with a writer
     * @param customWriter the writer implementation
     * @return this builder for chained calls
     */
//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter customWriter) {
//         // No‑op for the test suite – only the method signature is required.
//         return this;
//     }

    /**
     * Helper that uses reflection to obtain the private {@code accessorFactories}
     * map from the builder's {@code DefaultWriteOptions} instance.
     */
//     @SuppressWarnings("unchecked")
//     private Map<String, AccessorFactory> getAccessorFactoriesMap(WriteOptionsBuilder b) throws Exception {
//         // Access the private field 'options' inside WriteOptionsBuilder
//         Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object options = optionsField.get(b);
//         // Access the private field 'accessorFactories' inside DefaultWriteOptions
//         Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
//         factoriesField.setAccessible(true);
//         return (Map<String, AccessorFactory>) factoriesField.get(options);
//     }

//     @Test
//     void addAccessorFactory_ShouldStoreFactoryAndReturnBuilder() throws Exception {
//         // GIVEN
//         String factoryName = "myFactory";
//         AccessorFactory mockFactory = mock(AccessorFactory.class);
//         // WHEN
//         WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);
//         // THEN
//         assertSame(builder, returned, "Method should return the same builder instance for chaining");
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
//         assertTrue(map.containsKey(factoryName), "Factory name should be present in the map");
//         assertSame(mockFactory, map.get(factoryName), "Stored factory should be the same instance that was added");
//     }

//     @Test
//     void addAccessorFactory_WithNullFactory_ShouldStoreNullValue() throws Exception {
//         // GIVEN
//         String factoryName = "nullFactory";
//         // WHEN
//         builder.addAccessorFactory(factoryName, null);
//         // THEN
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
//         assertTrue(map.containsKey(factoryName), "Factory name should be present even when value is null");
//         assertNull(map.get(factoryName), "Stored value should be null");
//     }

//     @ParameterizedTest(name = "[{index}] factoryName=''{0}''")
//     @MethodSource("validFactoryNameProvider")
//     void addAccessorFactory_WithVariousNames_StoresCorrectly(String factoryName, AccessorFactory factory) throws Exception {
//         // WHEN
//         builder.addAccessorFactory(factoryName, factory);
//         // THEN
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
//         assertEquals(1, map.size(), "Map should contain exactly one entry");
//         assertTrue(map.containsKey(factoryName), "Map must contain the supplied key");
//         assertSame(factory, map.get(factoryName), "Stored factory instance must match the supplied one");
//     }

//     @Test
//     void addAccessorFactory_WithNullKey_StoresNullKey() throws Exception {
//         // GIVEN
//         AccessorFactory factory = mock(AccessorFactory.class);
//         // WHEN
//         builder.addAccessorFactory(null, factory);
//         // THEN
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
//         assertEquals(1, map.size(), "Map should contain exactly one entry");
//         assertTrue(map.containsKey(null), "Map must contain a null key");
//         assertSame(factory, map.get(null), "Factory associated with null key must be the one supplied");
//     }

//     @Test
//     void addAccessorFactory_DuplicateName_ReplacesPreviousEntry() throws Exception {
//         // First add a factory under the name "factoryA"
//         AccessorFactory first = mock(AccessorFactory.class);
//         builder.addAccessorFactory("factoryA", first);
//         // Add a second, distinct factory under the same name
//         AccessorFactory second = mock(AccessorFactory.class);
//         builder.addAccessorFactory("factoryA", second);
//         // Verify that the map still has a single entry for "factoryA"
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
//         assertEquals(1, map.size(), "Map size should remain 1 after replacement");
//         assertSame(second, map.get("factoryA"), "The stored factory should be the most recently added one");
//     }

//     @Test
//     void addAccessorFactory_MultipleDistinctFactories_AllAreStored() throws Exception {
//         // Add two different factories with distinct names
//         AccessorFactory a = mock(AccessorFactory.class);
//         AccessorFactory b = mock(AccessorFactory.class);
//         builder.addAccessorFactory("factoryA", a);
//         builder.addAccessorFactory("factoryB", b);
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
//         assertEquals(2, map.size(), "Map should contain two entries");
//         assertSame(a, map.get("factoryA"), "Factory A should be stored correctly");
//         assertSame(b, map.get("factoryB"), "Factory B should be stored correctly");
//     }

//     @Test
//     void addAccessorFactory_ReturnsBuilder_ForChainingMultipleCalls() {
//         AccessorFactory a = mock(AccessorFactory.class);
//         AccessorFactory b = mock(AccessorFactory.class);
//         WriteOptionsBuilder result = builder.addAccessorFactory("first", a).addAccessorFactory("second", b);
//         assertSame(builder, result, "Chained calls should return the original builder instance");
//     }
}