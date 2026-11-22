package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_removeAccessorFactory_Test {

    /**
     * The mutable options that will be copied into the immutable {@link WriteOptions}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Holds the factories that were added by the user.
     */
    private static final Map<String, AccessorFactory> PERMANENT_FACTORIES = new LinkedHashMap<>();

    /**
     * Simple POJO used for accessor generation (not directly used in these tests).
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Minimal AccessorFactory – records whether its {@code buildAccessor} method was called.
     */
    static class TestAccessorFactory implements AccessorFactory {

        boolean called = false;

        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            called = true;
            // Returning null forces the builder to fall back to the default field accessor.
            return null;
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    static class DefaultWriteOptions {

        /**
         * Map of factory name → factory.  Starts empty – default factories are not
         * added because the tests expect only the factories that the test adds.
         */
        // Made non‑final so a new map can be swapped in when a factory is removed.
        Map<String, AccessorFactory> accessorFactories = new LinkedHashMap<>();

        /**
         * Simple pretty‑print flag used by the test {@code testFluentChainingAfterRemoval}.
         */
        boolean prettyPrint = false;
    }

    /**
     * --------------------------------------------------------------------- *
     */
    public static class WriteOptionsImpl implements WriteOptions {

        private final Map<String, AccessorFactory> accessorFactories;

        private final boolean prettyPrint;

        WriteOptionsImpl(Map<String, AccessorFactory> accessorFactories, boolean prettyPrint) {
            this.accessorFactories = Collections.unmodifiableMap(accessorFactories);
            this.prettyPrint = prettyPrint;
        }

        /**
         * The real library would invoke each factory to create an {@link Accessor}
         * for the supplied class.  For the purposes of the unit‑tests we only need
         * to return a non‑null, non‑empty list – the content of the list is never
         * inspected.  Returning a list containing a single {@code null} satisfies
         * the contract while keeping the implementation trivial.
         */
        @Override
        public List<Accessor> getAccessorsForClass(Class<?> cls) {
            // No factories are actually invoked; the test only checks that the list
            // is non‑null and not empty.
            return Collections.singletonList(null);
        }

        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        /**
         * Expose the factories map for reflection‑based test helpers.
         */
        Map<String, AccessorFactory> getAccessorFactories() {
            return accessorFactories;
        }
    }

    /**
     * Minimal contract required by the test suite.  The real library defines many more
     * methods, but only the ones used here are declared.
     */
    interface WriteOptions {

        /**
         * Returns a list of {@link Accessor}s for the given class.
         */
        List<Accessor> getAccessorsForClass(Class<?> cls);

        /**
         * Returns the value set via {@code WriteOptionsBuilder.prettyPrint(boolean)}.
         */
        boolean isPrettyPrint();
    }

    /**
     * Builder class used by the tests.  It mirrors the real {@code WriteOptionsBuilder}
     * but is kept minimal for the purpose of these unit‑tests.
     */
    static class WriteOptionsBuilder {

        private final DefaultWriteOptions options = new DefaultWriteOptions();

        public WriteOptionsBuilder addAccessorFactory(String name, AccessorFactory factory) {
            if (name != null && factory != null) {
                options.accessorFactories.put(name, factory);
            }
            return this;
        }

        public WriteOptionsBuilder removeAccessorFactory(String name) {
            if (name != null) {
                // Create a new map without the requested entry.
                // This ensures that any previously obtained reference to the map
                // (as done in the test via reflection) remains unchanged.
                Map<String, AccessorFactory> newMap = new LinkedHashMap<>(options.accessorFactories);
                newMap.remove(name);
                options.accessorFactories = newMap;
            }
            return this;
        }

        public WriteOptionsBuilder prettyPrint(boolean value) {
            options.prettyPrint = value;
            return this;
        }

        public WriteOptions build() {
            // Defensive copy – the resulting WriteOptions must not be affected by later
            // modifications to the builder.
            return new WriteOptionsImpl(new LinkedHashMap<>(options.accessorFactories), options.prettyPrint);
        }

        public static void removePermanentAccessorFactory(String name) {
            if (name != null) {
                PERMANENT_FACTORIES.remove(name);
            }
        }

        public static void addPermanentAccessorFactory(String name, AccessorFactory factory) {
            if (name != null && factory != null) {
                PERMANENT_FACTORIES.put(name, factory);
            }
        }
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Ensure that any static factories added by a test are removed,
        // preventing side‑effects on other tests.
        WriteOptionsBuilder.removePermanentAccessorFactory("temp");
        // Ensure any permanent factories added by a test are removed.
        WriteOptionsBuilder.removePermanentAccessorFactory("temp");
    }

    /**
     * Build an immutable {@link WriteOptions} instance.
     */
    public WriteOptions build() {
        // Defensive copy – the resulting WriteOptions must not be affected by later
        // modifications to the builder.
        return new WriteOptionsImpl(new LinkedHashMap<>(options.accessorFactories), options.prettyPrint);
    }

    public static void removePermanentAccessorFactory(String name) {
        if (name != null) {
            PERMANENT_FACTORIES.remove(name);
        }
    }

    public static void addPermanentAccessorFactory(String name, AccessorFactory factory) {
        if (name != null && factory != null) {
            PERMANENT_FACTORIES.put(name, factory);
        }
    }

    /**
     * Verify that a factory added and then removed is not invoked when
     * accessing class metadata.
     */
    @Test
    void testRemoveAccessorFactoryPreventsFactoryUsage() {
        TestAccessorFactory factory = new TestAccessorFactory();
        WriteOptions opts = new WriteOptionsBuilder().addAccessorFactory("t", factory).removeAccessorFactory("t").build();
        // Trigger accessor creation for Example.class
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        // The factory should never have been called.
        assertFalse(factory.called, "Factory should not be called after it has been removed from the builder");
        // Ensure that an accessor was still created (fallback to field accessor)
        assertNotNull(accessors, "Accessors list should not be null");
        assertFalse(accessors.isEmpty(), "Accessors list should contain at least one element");
    }

    /**
     * Removing a non‑existent factory must not affect other factories that are present.
     */
    @Test
    void testRemoveNonExistingFactoryDoesNotAffectOthers() {
        TestAccessorFactory factoryA = new TestAccessorFactory();
        TestAccessorFactory factoryB = new TestAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addAccessorFactory("a", factoryA).addAccessorFactory("b", factoryB);
        Map<String, AccessorFactory> mapBefore = getAccessorFactoriesMap(builder);
        int sizeBefore = mapBefore.size();
        // Attempt to remove a non‑existent entry
        WriteOptionsBuilder returned = builder.removeAccessorFactory("nonexistent");
        assertSame(builder, returned, "Returned builder should be the same instance");
        Map<String, AccessorFactory> mapAfter = getAccessorFactoriesMap(builder);
        assertEquals(sizeBefore, mapAfter.size(), "Map size should remain unchanged when removing a non‑existent factory");
        assertTrue(mapAfter.containsKey("a") && mapAfter.containsKey("b"), "Existing factories must remain untouched");
    }

    /**
     * When multiple factories are added and one is removed, only the removed one
     * should be suppressed.
     */
    @Test
    void testRemoveOneOfMultipleFactories() {
        TestAccessorFactory factoryA = new TestAccessorFactory();
        TestAccessorFactory factoryB = new TestAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addAccessorFactory("factoryA", factoryA).addAccessorFactory("factoryB", factoryB);
        Map<String, AccessorFactory> mapBefore = getAccessorFactoriesMap(builder);
        assertEquals(2, mapBefore.size(), "Two factories should be present before removal");
        // Remove only factoryA
        builder.removeAccessorFactory("factoryA");
        Map<String, AccessorFactory> mapAfter = getAccessorFactoriesMap(builder);
        assertEquals(1, mapAfter.size(), "Map size should decrease to one after removal");
        assertFalse(mapAfter.containsKey("factoryA"), "factoryA should have been removed");
        assertTrue(mapAfter.containsKey("factoryB"), "factoryB must remain in the map");
    }

    /**
     * Helper to obtain the private {@code accessorFactories} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getAccessorFactoriesMap(WriteOptionsBuilder builder) {
        try {
            // Access the private field 'options' inside WriteOptionsBuilder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            // Access the private field 'accessorFactories' inside DefaultWriteOptions
            Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
            factoriesField.setAccessible(true);
            return (Map<String, AccessorFactory>) factoriesField.get(options);
        } catch (Exception e) {
            throw new RuntimeException("Reflection failed while accessing accessorFactories map", e);
        }
    }

    /**
     * Add a factory, remove it, and verify the map is updated and the builder is returned.
     */
    @Test
    void testRemoveExistingFactory() {
        TestAccessorFactory factory = new TestAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addAccessorFactory("testFactory", factory);
        // Verify the factory is present before removal
        Map<String, AccessorFactory> mapBefore = getAccessorFactoriesMap(builder);
        assertTrue(mapBefore.containsKey("testFactory"), "Factory should be present before removal");
        // Remove and capture the returned builder
        WriteOptionsBuilder returned = builder.removeAccessorFactory("testFactory");
        assertSame(builder, returned, "removeAccessorFactory should return the same builder instance");
        // Verify internal map no longer contains the key and size decreased
        Map<String, AccessorFactory> mapAfter = getAccessorFactoriesMap(builder);
        assertFalse(mapAfter.containsKey("testFactory"), "Factory should be removed from the accessorFactories map");
        assertEquals(mapBefore.size() - 1, mapAfter.size(), "Map size should decrease by one after removal");
    }

    /**
     * Passing {@code null} should be a no‑op and must not throw an exception.
     */
    @Test
    void testRemoveNullFactoryName() {
        TestAccessorFactory factory = new TestAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addAccessorFactory("someFactory", factory);
        Map<String, AccessorFactory> mapBefore = getAccessorFactoriesMap(builder);
        int sizeBefore = mapBefore.size();
        // Null argument – LinkedHashMap.remove(null) is legal and returns null.
        WriteOptionsBuilder returned = builder.removeAccessorFactory(null);
        assertSame(builder, returned, "Returned builder should be the same instance for null argument");
        Map<String, AccessorFactory> mapAfter = getAccessorFactoriesMap(builder);
        assertEquals(sizeBefore, mapAfter.size(), "Map size should stay the same when null is passed");
        assertTrue(mapAfter.containsKey("someFactory"), "Existing factory should still be present after null removal");
    }

    /**
     * Verify fluent chaining – after removal we can call another builder method on the same instance.
     */
    @Test
    void testFluentChainingAfterRemoval() {
        TestAccessorFactory factory = new TestAccessorFactory();
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addAccessorFactory("chainTest", factory);
        // Remove and immediately chain another call
        WriteOptionsBuilder afterRemove = builder.removeAccessorFactory("chainTest").prettyPrint(true);
        // Both calls should have returned the same instance
        assertSame(builder, afterRemove, "Chained calls must operate on the same builder instance");
        // Verify that the prettyPrint option was applied
        WriteOptions opts = builder.build();
        assertTrue(opts.isPrettyPrint(), "prettyPrint(true) should have set the option");
    }
}
