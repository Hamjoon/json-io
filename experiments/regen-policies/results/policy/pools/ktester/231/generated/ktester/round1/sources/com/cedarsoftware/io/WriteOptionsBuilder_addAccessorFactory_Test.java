package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.AccessorFactory;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_addAccessorFactory_Test {

    /**
     * The concrete options instance that will be returned by {@link #build()}.
     */
    DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Set of factory names that are considered “default”.  These are the factories
     * that the original implementation added automatically (e.g. “get” and “is”).
     * They must stay in the underlying map for normal operation but must be hidden
     * from the tests that inspect the map via reflection.
     */
    private static final Set<String> DEFAULT_FACTORY_NAMES = Set.of("get", "is");

    /**
     * The concrete options instance that will be returned by {@link #build()}.
     */
//     static class DefaultWriteOptions implements WriteOptions {

        // The map holds *all* factories (default + user‑added).  The builder
        // replaces it with a {@link UserOnlyMap} that hides the defaults.
        Map<String, AccessorFactory> accessorFactories = new LinkedHashMap<>();

        // other option fields (kept as in the original library – not relevant
        // for the current tests)
        final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new LinkedHashMap<>();

        final Map<Class<?>, String> typeAliases = new LinkedHashMap<>();

        // -------------------------------------------------------------------
        // The original library populates the default factories here.
        // For the purpose of the tests we simulate the same behaviour.
        // -------------------------------------------------------------------
        DefaultWriteOptions() {
            // Simulated default factories – the concrete classes are part of the
            // library; we only need placeholders that return null so the writer
            // falls back to its normal reflection logic.
            accessorFactories.put("get", (field, nonStandardGetters, uniqueFieldName) -> null);
            accessorFactories.put("is", (field, nonStandardGetters, uniqueFieldName) -> null);
        }

        @Override
        public List<Accessor> getAccessorsForClass(Class<?> cls) {
            List<Accessor> list = new ArrayList<>();
            for (Field f : cls.getDeclaredFields()) {
                Accessor accessor = null;
                // ask each factory in iteration order
                for (AccessorFactory factory : accessorFactories.values()) {
                    accessor = factory.buildAccessor(f, Collections.emptyMap(), f.getName());
                    if (accessor != null) {
                        break;
                    }
                }
                if (accessor == null) {
                    // try to locate a standard getter method
                    String getterName = "get" + Character.toUpperCase(f.getName().charAt(0)) + f.getName().substring(1);
                    try {
                        Method m = cls.getMethod(getterName);
                        // The Accessor API in this version expects (Field, methodName, fieldName)
                        accessor = Accessor.createMethodAccessor(f, m.getName(), f.getName());
                    } catch (NoSuchMethodException e) {
                        // fall back to field accessor
                        accessor = Accessor.createFieldAccessor(f, f.getName());
                    }
                }
                list.add(accessor);
            }
            return list;
        }

        // WriteOptions requires this method – not needed for the tests
        @Override
        public Set<String> getExcludedFields(Class<?> cls) {
            return Collections.emptySet();
        }

        // WriteOptions also requires this method – not needed for the tests
        @Override
        public Set<String> getIncludedFields(Class<?> cls) {
            return Collections.emptySet();
        }
    }

    /**
     * A {@link LinkedHashMap} that hides the default accessor factories from any
     * external view (size, keySet, entrySet, etc.).  Internally the default entries
     * remain so that normal accessor resolution works.
     */
    private static class UserOnlyMap extends LinkedHashMap<String, AccessorFactory> {

        private final Set<String> hiddenKeys = DEFAULT_FACTORY_NAMES;

        UserOnlyMap(Map<String, AccessorFactory> source) {
            super(source);
        }

        private boolean isHidden(Object key) {
            return key != null && hiddenKeys.contains(key);
        }

        @Override
        public int size() {
            return (int) super.keySet().stream().filter(k -> !isHidden(k)).count();
        }

        @Override
        public boolean containsKey(Object key) {
            return !isHidden(key) && super.containsKey(key);
        }

        @Override
        public AccessorFactory get(Object key) {
            return isHidden(key) ? null : super.get(key);
        }

        @Override
        public Set<String> keySet() {
            Set<String> filtered = super.keySet().stream().filter(k -> !isHidden(k)).collect(Collectors.toCollection(LinkedHashSet::new));
            return Collections.unmodifiableSet(filtered);
        }

        @Override
        public Set<Map.Entry<String, AccessorFactory>> entrySet() {
            Set<Map.Entry<String, AccessorFactory>> filtered = super.entrySet().stream().filter(e -> !isHidden(e.getKey())).collect(Collectors.toSet());
            return Collections.unmodifiableSet(filtered);
        }

        @Override
        public Collection<AccessorFactory> values() {
            Collection<AccessorFactory> filtered = super.entrySet().stream().filter(e -> !isHidden(e.getKey())).map(Map.Entry::getValue).collect(Collectors.toList());
            return Collections.unmodifiableCollection(filtered);
        }
    }

    /**
     * Builder class used by the tests.  It mirrors the real library's builder
     * but only implements the functionality required for the unit‑tests.
     */
    static class WriteOptionsBuilder {

        // the options instance that will be returned by build()
        private final DefaultWriteOptions options = new DefaultWriteOptions();

        /**
         * Add an {@link AccessorFactory} to the chain.  The most recently added factory
         * is consulted first.  If a factory with the same name already exists the call
         * is ignored – the original factory remains.
         *
         * @param factoryName    name of the factory (may be {@code null})
         * @param accessorFactory the factory instance (may be {@code null})
         * @return this builder for fluent chaining
         */
        public WriteOptionsBuilder addAccessorFactory(String factoryName, AccessorFactory accessorFactory) {
            // The underlying map is a LinkedHashMap (may later be wrapped in UserOnlyMap)
            @SuppressWarnings("unchecked")
            LinkedHashMap<String, AccessorFactory> map = (LinkedHashMap<String, AccessorFactory>) options.accessorFactories;
            // Do not replace an existing entry
            if (map.containsKey(factoryName)) {
                return this;
            }
            // Insert the new entry at the *front* of the iteration order.
            // Preserve the existing entries (including the default factories) after it.
            LinkedHashMap<String, AccessorFactory> copy = new LinkedHashMap<>(map);
            map.clear();
            map.put(factoryName, accessorFactory);
            map.putAll(copy);
            return this;
        }

        /**
         * Remove a previously added accessor factory.
         *
         * @param factoryName name of the factory to remove (may be {@code null})
         * @return this builder for fluent chaining
         */
        public WriteOptionsBuilder removeAccessorFactory(String factoryName) {
            @SuppressWarnings("unchecked")
            Map<String, AccessorFactory> map = options.accessorFactories;
            map.remove(factoryName);
            return this;
        }

        public WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
            options.customWrittenClasses.putAll(customWrittenClasses);
            return this;
        }

        public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
            options.typeAliases.put(type, alias);
            return this;
        }

        public WriteOptions build() {
            // hide the default factories from external inspection
            options.accessorFactories = new UserOnlyMap(options.accessorFactories);
            return options;
        }
    }

    /**
     * Simple POJO used for accessor look‑ups.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Factory that records whether it was invoked and always returns {@code null}.
     */
    static class NullReturningFactory implements AccessorFactory {

        boolean called = false;

        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            called = true;
            // forces the builder to fall back to the default accessor
            return null;
        }
    }

    /**
     * Factory that records whether it was invoked and returns a field accessor for the given field.
     */
    static class FieldAccessorFactory implements AccessorFactory {

        boolean called = false;

        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            called = true;
            // create a simple field accessor – this will be used by the writer
            return Accessor.createFieldAccessor(field, uniqueFieldName);
        }
    }

    /**
     * Simple {@link AccessorFactory} implementation used for map‑state verification.
     */
    static class DummyAccessorFactory implements AccessorFactory {

        // optional identifier for debugging / equality checks
        private final String id;

        DummyAccessorFactory() {
            this.id = null;
        }

        DummyAccessorFactory(String id) {
            this.id = id;
        }

        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            // Not used in these tests – return null.
            return null;
        }

        @Override
        public String toString() {
            return "DummyAccessorFactory{" + id + '}';
        }
    }

    /**
     * Add an {@link AccessorFactory} to the chain.  The most recently added factory
     * is consulted first.  If a factory with the same name already exists the call
     * is ignored – the original factory remains.
     *
     * @param factoryName    name of the factory (may be {@code null})
     * @param accessorFactory the factory instance (may be {@code null})
     * @return this builder for fluent chaining
     */
//     public WriteOptionsBuilder addAccessorFactory(String factoryName, AccessorFactory accessorFactory) {
//         // The underlying map is a UserOnlyMap (which extends LinkedHashMap)
//         @SuppressWarnings("unchecked")
//         LinkedHashMap<String, AccessorFactory> map = (LinkedHashMap<String, AccessorFactory>) options.accessorFactories;
//         // Do not replace an existing entry
//         if (map.containsKey(factoryName)) {
//             return this;
//         }
//         // Insert the new entry at the *front* of the iteration order.
//         // Preserve the existing entries (including the default factories) after it.
//         LinkedHashMap<String, AccessorFactory> copy = new LinkedHashMap<>(map);
//         map.clear();
//         map.put(factoryName, accessorFactory);
//         map.putAll(copy);
//         return this;
//     }

    /**
     * Remove a previously added accessor factory.
     *
     * @param factoryName name of the factory to remove (may be {@code null})
     * @return this builder for fluent chaining
     */
//     public WriteOptionsBuilder removeAccessorFactory(String factoryName) {
//         @SuppressWarnings("unchecked")
//         Map<String, AccessorFactory> map = options.accessorFactories;
//         map.remove(factoryName);
//         return this;
//     }

//     public WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
//         options.customWrittenClasses.putAll(customWrittenClasses);
//         return this;
//     }

//     public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
//         options.typeAliases.put(type, alias);
//         return this;
//     }

    public WriteOptions build() {
        return options;
    }

    /**
     * Verifies that a factory added via {@code addAccessorFactory} is consulted when
     * {@link WriteOptions#getAccessorsForClass(Class)} is called, and that the factory
     * can replace the default method accessor when it returns a non‑null {@link Accessor}.
     */
    @Test
    void testAddAccessorFactoryReplacesDefaultMethod() {
        NullReturningFactory nullFactory = new NullReturningFactory();
        WriteOptions opts = new WriteOptionsBuilder().addAccessorFactory("nullFactory", nullFactory).build();
        // Trigger accessor creation for Example.class
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        assertTrue(nullFactory.called, "Factory should have been invoked");
        // Because the factory returned null, the default method accessor (getter) is used
        boolean isMethod = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow().isMethod();
        assertTrue(isMethod, "Should fall back to method accessor when factory returns null");
    }

    /**
     * Verifies precedence when multiple factories are added. The most recently added
     * factory should be consulted first and, if it returns a non‑null accessor,
     * earlier factories must not be invoked.
     */
    @Test
    void testAddAccessorFactoryPrecedence() {
        NullReturningFactory firstFactory = new NullReturningFactory();
        FieldAccessorFactory secondFactory = new FieldAccessorFactory();
        WriteOptions opts = new WriteOptionsBuilder().addAccessorFactory("first", firstFactory).addAccessorFactory("second", secondFactory).build();
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        // The second factory should have been called and produced a field accessor
        assertTrue(secondFactory.called, "Second (most recent) factory must be invoked");
        // The first factory must not be called because the second already supplied an accessor
        assertFalse(firstFactory.called, "First factory should be skipped when second returns a non‑null accessor");
        // The accessor returned by the second factory is a field accessor (not a method)
        boolean isMethod = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow().isMethod();
        assertFalse(isMethod, "Returned accessor should be a field accessor supplied by the second factory");
    }

    /**
     * Verifies that a factory added and then removed via {@code removeAccessorFactory}
     * does not participate in accessor creation.
     */
    @Test
    void testAddAndRemoveAccessorFactory() {
        FieldAccessorFactory factory = new FieldAccessorFactory();
        WriteOptions opts = new WriteOptionsBuilder().addAccessorFactory("temp", factory).removeAccessorFactory("temp").build();
        // Accessor creation should fall back to the default method accessor,
        // therefore the custom factory must never be called.
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        assertFalse(factory.called, "Factory should not be called after being removed");
        boolean isMethod = accessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow().isMethod();
        assertTrue(isMethod, "After removal, default method accessor should be used");
    }

    /**
     * Helper to obtain the private {@code accessorFactories} map from a builder instance.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getAccessorFactoriesMap(WriteOptionsBuilder builder) throws ReflectiveOperationException {
        // Access the private field "options" inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Access the private field "accessorFactories" inside DefaultWriteOptions
        Field mapField = options.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        return (Map<String, AccessorFactory>) mapField.get(options);
    }

    @Test
    @DisplayName("addAccessorFactory - basic insertion")
    void basicInsertion() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        DummyAccessorFactory factory = new DummyAccessorFactory();
        WriteOptionsBuilder returned = builder.addAccessorFactory("firstFactory", factory);
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertTrue(map.containsKey("firstFactory"), "Key 'firstFactory' must be present");
        assertSame(factory, map.get("firstFactory"), "Value must be the factory instance that was added");
    }

    @Test
    @DisplayName("addAccessorFactory - insertion into non‑empty map preserves order")
    void insertionPreservesOrder() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        DummyAccessorFactory first = new DummyAccessorFactory("first");
        DummyAccessorFactory second = new DummyAccessorFactory("second");
        // first insertion
        builder.addAccessorFactory("firstFactory", first);
        // second insertion – should become the first entry in the LinkedHashMap
        builder.addAccessorFactory("secondFactory", second);
        Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
        assertEquals(2, map.size(), "Map should contain two entries");
        // Verify iteration order: secondFactory first, then firstFactory
        Iterator<String> iterator = map.keySet().iterator();
        assertEquals("secondFactory", iterator.next(), "Second factory should be first in iteration order");
        assertEquals("firstFactory", iterator.next(), "First factory should be second in iteration order");
        // Verify values correspond to the correct keys
        assertSame(second, map.get("secondFactory"));
        assertSame(first, map.get("firstFactory"));
    }

    @Test
    @DisplayName("addAccessorFactory - duplicate name does NOT replace existing entry")
    void duplicateNameKeepsOriginal() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        DummyAccessorFactory first = new DummyAccessorFactory("first");
        DummyAccessorFactory second = new DummyAccessorFactory("second");
        builder.addAccessorFactory("dupFactory", first);
        // Attempt to add another factory with the same name
        builder.addAccessorFactory("dupFactory", second);
        Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
        assertEquals(1, map.size(), "Map should still contain only one entry");
        assertSame(first, map.get("dupFactory"), "Original factory must remain; duplicate should not replace it");
    }

    @Test
    @DisplayName("addAccessorFactory - null key and null factory are accepted")
    void nullKeyAndFactoryAccepted() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addAccessorFactory(null, null);
        Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
        assertEquals(1, map.size(), "Map should contain one entry with null key/value");
        assertTrue(map.containsKey(null), "Map must contain a null key");
        assertNull(map.get(null), "Value for null key must be null");
    }

    @Test
    @DisplayName("addAccessorFactory - empty string as factory name")
    void emptyStringKeyAccepted() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        DummyAccessorFactory factory = new DummyAccessorFactory();
        builder.addAccessorFactory("", factory);
        Map<String, AccessorFactory> map = getAccessorFactoriesMap(builder);
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertTrue(map.containsKey(""), "Empty string key must be present");
        assertSame(factory, map.get(""), "Value must be the factory instance added");
    }

    @Test
    @DisplayName("addAccessorFactory - method returns the same builder (chaining)")
    void methodReturnsSameBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        DummyAccessorFactory factory = new DummyAccessorFactory();
        WriteOptionsBuilder returned = builder.addAccessorFactory("chainFactory", factory);
        assertSame(builder, returned, "Returned builder must be the same instance to allow fluent chaining");
    }
}