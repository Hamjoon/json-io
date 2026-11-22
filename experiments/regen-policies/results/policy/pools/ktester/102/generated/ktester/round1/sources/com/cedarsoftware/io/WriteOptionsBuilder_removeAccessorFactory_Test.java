package com.cedarsoftware.io;

import java.util.Map;
import com.cedarsoftware.io.reflect.AccessorFactory;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removeAccessorFactory_Test {

    private WriteOptionsBuilder builder;

    //     @Mock
    private AccessorFactory mockFactory;

    /**
     * Holds the mutable options that the builder works on.
     */
    DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Holds all mutable write‑options.  Only the {@code accessorFactories} map is needed for
     * the current tests, but the class can be expanded later without breaking the API.
     */
    static class DefaultWriteOptions {

        /**
         * Map of accessor‑factory name → factory instance.
         * <p>
         * A plain {@link HashMap} is used so that the map starts empty and permits {@code null}
         * keys – matching the expectations of the tests.
         */
        final Map<String, AccessorFactory> accessorFactories = new HashMap<>();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test.
        builder = new WriteOptionsBuilder();
        // Register a dummy factory so we have something to remove.
        builder.addAccessorFactory("dummyFactory", mockFactory);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        builder = null;
    }

    /**
     * Adds an {@link AccessorFactory} under the supplied name.
     *
     * @param factoryName     the name to associate with the factory; may be {@code null}
     * @param accessorFactory the factory instance; may be {@code null}
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder addAccessorFactory(String factoryName, AccessorFactory accessorFactory) {
//         // HashMap permits a {@code null} key, which the tests depend on.
//         options.accessorFactories.put(factoryName, accessorFactory);
//         return this;
//     }

    /**
     * Removes the {@link AccessorFactory} associated with the supplied name.
     *
     * @param factoryName the name of the factory to remove; may be {@code null}
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder removeAccessorFactory(String factoryName) {
//         options.accessorFactories.remove(factoryName);
//         return this;
//     }

    /**
     * Dummy method used only for the method‑chaining test.
     *
     * @param pretty {@code true} to enable pretty‑printing; value is stored but not used
     * @return this builder for method‑chaining
     */
//     public WriteOptionsBuilder prettyPrint(boolean pretty) {
//         // In a full implementation this would set a flag in the options.
//         // For the purposes of the unit tests we simply return {@code this}.
//         return this;
//     }

    /**
     * Exposes the internal {@link DefaultWriteOptions} for testing via reflection.
     * This method is not part of the public API; it exists solely so that the test
     * class can obtain the {@code accessorFactories} map without using reflection.
     *
     * @return the internal options instance
     */
    DefaultWriteOptions getOptions() {
        return options;
    }

    /**
     * Verify that {@code removeAccessorFactory} actually removes the entry from the internal
     * {@code accessorFactories} map and returns the same builder instance (fluent API).
     */
//     @Test
//     void testRemoveAccessorFactoryRemovesEntryAndReturnsBuilder() throws Exception {
//         // ----- GIVEN -----
//         // Ensure the factory is present before removal.
//         Map<String, AccessorFactory> factoriesBefore = getAccessorFactoriesMap(builder);
//         assertTrue(factoriesBefore.containsKey("dummyFactory"), "Factory should be present before removal");
//         // ----- WHEN -----
//         WriteOptionsBuilder returned = builder.removeAccessorFactory("dummyFactory");
//         // ----- THEN -----
//         // Fluent API: the same instance should be returned.
//         assertSame(builder, returned, "removeAccessorFactory should return the same builder instance");
//         // The internal map must no longer contain the removed key.
//         Map<String, AccessorFactory> factoriesAfter = getAccessorFactoriesMap(builder);
//         assertFalse(factoriesAfter.containsKey("dummyFactory"), "Factory should have been removed from accessorFactories map");
//     }

    /**
     * Helper that uses reflection to obtain the private {@code accessorFactories} map from the
     * builder's internal {@code DefaultWriteOptions} instance.
     *
     * @param builder the {@link WriteOptionsBuilder} under test
     * @return the mutable map of accessor factories
     * @throws Exception if reflection fails
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, AccessorFactory> getAccessorFactoriesMap(WriteOptionsBuilder builder) throws Exception {
//         // Access the private field 'options' in WriteOptionsBuilder
//         Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object defaultOptions = optionsField.get(builder);
//         // Access the private field 'accessorFactories' in DefaultWriteOptions
//         Field factoriesField = defaultOptions.getClass().getDeclaredField("accessorFactories");
//         factoriesField.setAccessible(true);
//         return (Map<String, AccessorFactory>) factoriesField.get(defaultOptions);
//     }

//     @Test
//     @DisplayName("removeAccessorFactory - basic removal")
//     void testBasicRemoval() throws Exception {
//         // pre‑condition: factory is present
//         Map<String, AccessorFactory> before = getAccessorFactoriesMap(builder);
//         assertTrue(before.containsKey("dummyFactory"), "Factory should be present before removal");
//         // act
//         WriteOptionsBuilder returned = builder.removeAccessorFactory("dummyFactory");
//         // assert fluent API
//         assertSame(builder, returned, "Method must return the same builder instance");
//         // assert removal
//         Map<String, AccessorFactory> after = getAccessorFactoriesMap(builder);
//         assertFalse(after.containsKey("dummyFactory"), "Factory should have been removed from the map");
//         assertEquals(0, after.size(), "Map should be empty after removing the only entry");
//     }

//     @Test
//     @DisplayName("removeAccessorFactory - non‑existing key")
//     void testRemovalOfNonExistingKey() throws Exception {
//         // map currently contains only "dummyFactory"
//         Map<String, AccessorFactory> before = getAccessorFactoriesMap(builder);
//         assertEquals(1, before.size(), "Pre‑condition: map should contain exactly one entry");
//         // act: try to remove a key that was never added
//         WriteOptionsBuilder returned = builder.removeAccessorFactory("unknownFactory");
//         // assert fluent API
//         assertSame(builder, returned, "Method must return the same builder instance");
//         // map must be unchanged
//         Map<String, AccessorFactory> after = getAccessorFactoriesMap(builder);
//         assertEquals(before, after, "Map should remain unchanged when removing a non‑existent key");
//         assertTrue(after.containsKey("dummyFactory"), "Existing factory must still be present");
//     }

//     @Test
//     @DisplayName("removeAccessorFactory - null key handling")
//     void testNullKeyRemoval() throws Exception {
//         // add a factory with a null key
//         builder.addAccessorFactory(null, mockFactory);
//         Map<String, AccessorFactory> withNull = getAccessorFactoriesMap(builder);
//         assertTrue(withNull.containsKey(null), "Map should contain a null key before removal");
//         assertEquals(2, withNull.size(), "Map should contain the original dummyFactory and the null‑key entry");
//         // act: remove the null key
//         WriteOptionsBuilder returned = builder.removeAccessorFactory(null);
//         assertSame(builder, returned, "Method must return the same builder instance");
//         // assert null key is gone, other entry stays
//         Map<String, AccessorFactory> after = getAccessorFactoriesMap(builder);
//         assertFalse(after.containsKey(null), "Null key should have been removed");
//         assertTrue(after.containsKey("dummyFactory"), "Other factories must remain untouched");
//         assertEquals(1, after.size(), "Only the non‑null entry should remain");
//     }

//     @Test
//     @DisplayName("removeAccessorFactory - method chaining")
//     void testMethodChaining() throws Exception {
//         // act: chain another builder call after removal
//         WriteOptionsBuilder chained = builder.removeAccessorFactory("dummyFactory").prettyPrint(true);
//         // assert that the returned object from removeAccessorFactory (and the whole chain) is the same instance
//         assertSame(builder, chained, "removeAccessorFactory must return 'this' to allow chaining");
//         // verify that the dummyFactory is indeed gone
//         Map<String, AccessorFactory> after = getAccessorFactoriesMap(builder);
//         assertFalse(after.containsKey("dummyFactory"), "Factory should have been removed even when chaining further calls");
//     }
}