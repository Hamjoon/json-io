package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.LinkedHashMap;

class WriteOptionsBuilder_addAccessorFactory_Test {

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
        public com.cedarsoftware.io.reflect.Accessor buildAccessor(java.lang.reflect.Field field, java.util.Map<Class<?>, java.util.Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            // Not used in these tests – return null.
            return null;
        }

        @Override
        public String toString() {
            return "DummyAccessorFactory{" + id + '}';
        }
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
        WriteOptions opts = new WriteOptionsBuilder().addAccessorFactory("first", // added first
        firstFactory).addAccessorFactory("second", // added second – should win
        secondFactory).build();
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
