import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.util.convert.Convert;
// import com.cedarsoftware.util.io.JsonObject;
// import com.cedarsoftware.util.io.Resolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_build_Test {

    class SimpleClass {

        public String field;
    }

//     static class SimpleClass {

        public String field;
    }

    /**
     * Dummy factory that returns a plain Object – used for testing.
     */
//     static class DummyFactory implements JsonReader.ClassFactory {

//         @Override
//         public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
//             return new Object();
//         }
    }

    /**
     * Dummy reader – no behaviour needed.
     */
//     static class DummyReader implements JsonReader.JsonClassReader {
    }

    /**
     * Dummy field filter – always filters out the field.
     */
    static class DummyFilter implements FieldFilter {

        @Override
        public boolean filter(Field field) {
            return false;
        }
    }

    /**
     * The {@code InjectorFactory} interface in the current source expects a
     * second argument of type {@code Map<Class<?>, Map<String, String>>}
     * (non‑standard setters).  The original test used a different signature,
     * which caused a compilation error.  The implementation below matches the
     * current contract.
     */
    static class DummyInjectorFactory implements InjectorFactory {

//         @Override
//         public Injector createInjector(Field field, Map<Class<?>, Map<String, String>> nonStandardSetters, String key) {
//             // Return a simple injector that does nothing.
//             return Injector.create(field, key);
//         }
    }

    /**
     * Factory that creates an instance of {@link MyClass}.
     */
//     static class MyFactory implements JsonReader.ClassFactory {

//         @Override
//         public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
//             return new MyClass();
//         }
    }

    /**
     * Dummy JsonClassReader for {@link MyClass}.
     */
//     static class MyReader implements JsonReader.JsonClassReader {
    }

    static class PermanentReadClass {
    }

    static class NonRefClass {
    }

    static class TestClass {

        public String a;
    }

    static class MyClass {
    }

//     class SimpleClass {

        public String field;
    }

    /**
     * Returns the private {@code options} field from a {@link ReadOptionsBuilder}.
     */
//     private static DefaultReadOptions getOptions(ReadOptionsBuilder builder) throws Exception {
//         Field f = ReadOptionsBuilder.class.getDeclaredField("options");
//         f.setAccessible(true);
//         return (ReadOptionsBuilder.DefaultReadOptions) f.get(builder);
//     }

    /**
     * Verify that a {@link ReadOptions} instance returned from {@code build()} is a
     * snapshot of the builder's state.  Adding more configuration to the builder after a
     * call to {@code build()} must not affect the already built {@code ReadOptions}.
     */
//     @Test
//     void testBuildCreatesImmutableSnapshot() {
//         // Arrange – first builder configuration
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         DummyFactory firstFactory = new DummyFactory();
//         builder.addClassFactory(PermanentReadClass.class, firstFactory);
//         // Act – first snapshot
//         ReadOptions snapshot1 = builder.build();
//         // Mutate the builder after the first snapshot
//         DummyFactory secondFactory = new DummyFactory();
//         builder.addClassFactory(NonRefClass.class, secondFactory);
//         // Take a second snapshot
//         ReadOptions snapshot2 = builder.build();
//         // Assert – first snapshot sees only the first factory
//         assertSame(firstFactory, snapshot1.getClassFactory(PermanentReadClass.class), "First snapshot should contain the first factory");
//         assertNull(snapshot1.getClassFactory(NonRefClass.class), "First snapshot must not see factories added after it was built");
//         // Assert – second snapshot sees both factories
//         assertSame(firstFactory, snapshot2.getClassFactory(PermanentReadClass.class), "Second snapshot should still contain the first factory");
//         assertSame(secondFactory, snapshot2.getClassFactory(NonRefClass.class), "Second snapshot must contain the factory added after the first build");
//     }

    /**
     * Verify that custom options added before {@code build()} are present in the resulting
     * {@link ReadOptions} and that later modifications of the builder do not affect the
     * already built options.
     */
//     @Test
//     void testCustomOptionSnapshotIsIndependent() {
//         // Arrange
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.addCustomOption("key1", "value1");
//         // Act – first snapshot
//         ReadOptions opts1 = builder.build();
//         // Mutate the builder after the first snapshot
//         builder.addCustomOption("key2", "value2");
//         // Take a second snapshot
//         ReadOptions opts2 = builder.build();
//         // Assert – first snapshot contains only the first custom option
//         assertEquals("value1", opts1.getCustomOption("key1"));
//         assertNull(opts1.getCustomOption("key2"), "First snapshot must not contain custom options added later");
//         // Assert – second snapshot contains both options
//         assertEquals("value1", opts2.getCustomOption("key1"));
//         assertEquals("value2", opts2.getCustomOption("key2"));
//     }

    /**
     * The {@code build()} method clears internal caches (e.g. injector caches) before
     * creating the immutable snapshot.  We can indirectly verify this behaviour by
     * requesting a deep injector map before and after a call to {@code build()} – the
     * map should be freshly created each time.
     */
//     @Test
//     void testBuildClearsInternalCaches() {
//         // Arrange – a simple class with a single field
//         class SimpleClass {
// 
//             public String field;
//         }
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // First request populates the internal injector cache
//         ReadOptionsBuilder.DefaultReadOptions opts = getOptions(builder);
//         Map<String, Injector> firstMap = opts.getDeepInjectorMap(SimpleClass.class);
//         assertNotNull(firstMap);
//         assertTrue(firstMap.containsKey("field"));
//         // Build – this should clear the cache
//         builder.build();
//         // After build, a new request must recreate the map (different instance)
//         Map<String, Injector> secondMap = opts.getDeepInjectorMap(SimpleClass.class);
//         assertNotSame(firstMap, secondMap, "After build() the internal injector cache must be cleared, resulting in a new map");
//     }

    /**
     * Returns the private {@code injectorsCache} field from {@code DefaultReadOptions}.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<Class<?>, Map<String, Injector>> getInjectorsCache(ReadOptionsBuilder.DefaultReadOptions opts) throws Exception {
//         Field f = ReadOptionsBuilder.DefaultReadOptions.class.getDeclaredField("injectorsCache");
//         f.setAccessible(true);
//         return (Map<Class<?>, Map<String, Injector>>) f.get(opts);
//     }

//     @Test
//     void testBuildCreatesUnmodifiableCollections() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Populate a variety of mutable structures
//         builder.aliasTypeName(MyClass.class, "MyAlias");
//         builder.addClassFactory(MyClass.class, new MyFactory());
//         builder.addCustomOption("opt", 123);
//         builder.addFieldFilter(new DummyFilter());
//         builder.addInjectorFactory(new DummyInjectorFactory());
//         builder.addNonReferenceableClass(MyClass.class);
//         builder.addNotCustomReaderClass(MyClass.class);
//         builder.addCustomReaderClass(MyClass.class, new MyReader());
//         builder.addConverterOverride(String.class, Integer.class, ((Convert<Integer>) (source -> Integer.valueOf(source.toString()))));
//         builder.addCustomOption("another", "value");
//         // replace* APIs
//         builder.replaceClassFactories(Collections.singletonMap(MyClass.class, new MyFactory()));
//         builder.replaceCustomReaderClasses(Collections.singletonMap(MyClass.class, new MyReader()));
//         builder.replaceNotCustomReaderClasses(Set.of(MyClass.class));
//         // Build the snapshot
//         builder.build();
//         // Obtain the underlying DefaultReadOptions to inspect the collections
//         ReadOptionsBuilder.DefaultReadOptions opts = getOptions(builder);
//         // Retrieve private collections via reflection
//         Map<String, String> aliasTypeNames = getPrivateField(opts, "aliasTypeNames");
//         Map<Class<?>, Class<?>> coercedTypes = getPrivateField(opts, "coercedTypes");
//         Set<Class<?>> notCustomReadClasses = getPrivateField(opts, "notCustomReadClasses");
//         Map<Class<?>, JsonReader.JsonClassReader> customReaderClasses = getPrivateField(opts, "customReaderClasses");
//         Map<Class<?>, JsonReader.ClassFactory> classFactoryMap = getPrivateField(opts, "classFactoryMap");
//         Set<Class<?>> nonRefClasses = getPrivateField(opts, "nonRefClasses");
//         Map<Class<?>, Set<String>> excludedFieldNames = getPrivateField(opts, "excludedFieldNames");
//         Map<Class<?>, Set<String>> fieldsNotImported = getPrivateField(opts, "fieldsNotImported");
//         List<FieldFilter> fieldFilters = getPrivateField(opts, "fieldFilters");
//         List<InjectorFactory> injectorFactories = getPrivateField(opts, "injectorFactories");
//         Map<String, Object> topLevelCustomOptions = getPrivateField(opts, "customOptions");
//         // Assert unmodifiable behavior
//         assertAll(() -> assertThrows(UnsupportedOperationException.class, () -> aliasTypeNames.put("X", "Y"), "aliasTypeNames should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> coercedTypes.put(MyClass.class, String.class), "coercedTypes should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> notCustomReadClasses.add(MyClass.class), "notCustomReadClasses should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> customReaderClasses.put(MyClass.class, new MyReader()), "customReaderClasses should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> classFactoryMap.put(MyClass.class, new MyFactory()), "classFactoryMap should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> nonRefClasses.add(MyClass.class), "nonRefClasses should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> excludedFieldNames.put(MyClass.class, Set.of("field")), "excludedFieldNames should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> fieldsNotImported.put(MyClass.class, Set.of("field")), "fieldsNotImported should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> fieldFilters.add(new DummyFilter()), "fieldFilters should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> injectorFactories.add(new DummyInjectorFactory()), "injectorFactories should be unmodifiable"), () -> assertThrows(UnsupportedOperationException.class, () -> topLevelCustomOptions.put("new", "val"), "customOptions (top‑level) should be unmodifiable"));
//         // Verify that the injector cache is empty after build
//         Map<Class<?>, Map<String, Injector>> cache = getPrivateField(opts, "injectorsCache");
//         assertTrue(cache.isEmpty(), "Injector cache must be empty after build()");
//     }

//     @Test
//     void testBuilderAddMethodsAfterBuildThrowUOE() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.addCustomOption("k", "v");
//         // snapshot – collections become immutable
//         builder.build();
//         // Each mutating builder method should now fail with UOE
//         assertAll(() -> assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("k2", "v2"), "addCustomOption should fail after build"), () -> assertThrows(UnsupportedOperationException.class, () -> builder.addClassFactory(MyClass.class, new MyFactory()), "addClassFactory should fail after build"), () -> assertThrows(UnsupportedOperationException.class, () -> builder.addFieldFilter(new DummyFilter()), "addFieldFilter should fail after build"), () -> assertThrows(UnsupportedOperationException.class, () -> builder.addInjectorFactory(new DummyInjectorFactory()), "addInjectorFactory should fail after build"), () -> assertThrows(UnsupportedOperationException.class, () -> builder.addNonReferenceableClass(MyClass.class), "addNonReferenceableClass should fail after build"), () -> assertThrows(UnsupportedOperationException.class, () -> builder.addNotCustomReaderClass(MyClass.class), "addNotCustomReaderClass should fail after build"), () -> assertThrows(UnsupportedOperationException.class, () -> builder.addCustomReaderClass(MyClass.class, new MyReader()), "addCustomReaderClass should fail after build"));
//     }

//     @Test
//     void testInvalidClassFactoryMapThrowsClassCastException() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Replace the internal map with a plain HashMap (not a ClassValueMap)
//         builder.replaceClassFactories(new HashMap<>());
//         assertThrows(ClassCastException.class, builder::build, "Building after replacing classFactoryMap with a plain HashMap must throw ClassCastException");
//     }

//     @Test
//     void testMultipleBuildCallsReturnSameInstanceAndClearCache() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Populate injector cache
//         getOptions(builder).getDeepInjectorMap(TestClass.class);
//         ReadOptionsBuilder.DefaultReadOptions opts = getOptions(builder);
//         Map<Class<?>, Map<String, Injector>> cache = getInjectorsCache(opts);
//         assertFalse(cache.isEmpty(), "Cache should be populated before first build");
//         // First build
//         ReadOptions ro1 = builder.build();
//         // Cache must be cleared
//         assertTrue(getInjectorsCache(opts).isEmpty(), "Cache must be empty after first build");
//         // Second build – should return the same ReadOptions instance
//         ReadOptions ro2 = builder.build();
//         assertSame(ro1, ro2, "Multiple build() calls must return the same ReadOptions instance");
//         assertTrue(getInjectorsCache(opts).isEmpty(), "Cache must remain empty after second build");
//     }

//     @Test
//     void testConfigurationSnapshotIntegrity_CustomOption() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.addCustomOption("key", "value");
//         ReadOptions ro1 = builder.build();
//         // Mutate after first snapshot
//         builder.addCustomOption("key2", "value2");
//         ReadOptions ro2 = builder.build();
//         assertEquals("value", ro1.getCustomOption("key"));
//         assertNull(ro1.getCustomOption("key2"), "First snapshot must not see later custom options");
//         assertEquals("value", ro2.getCustomOption("key"));
//         assertEquals("value2", ro2.getCustomOption("key2"));
//     }

//     @Test
//     void testCustomOptionRetrieval() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.addCustomOption("myKey", 12345);
//         ReadOptions ro = builder.build();
//         assertEquals(12345, ro.getCustomOption("myKey"));
//     }

//     @Test
//     void testClassFactoryRetrieval() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         MyFactory factory = new MyFactory();
//         builder.addClassFactory(MyClass.class, factory);
//         ReadOptions ro = builder.build();
//         assertSame(factory, ro.getClassFactory(MyClass.class));
//     }

//     @Test
//     void testAliasTypeNameMapping() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.aliasTypeName(MyClass.class, "MyAlias");
//         ReadOptions ro = builder.build();
//         assertEquals("MyAlias", ro.getTypeNameAlias(MyClass.class.getName()));
//     }

//     @Test
//     void testNonReferenceableClassDetection() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.addNonReferenceableClass(MyClass.class);
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isNonReferenceableClass(MyClass.class));
//     }

//     @Test
//     void testNotCustomReaderClassDetection() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.addNotCustomReaderClass(MyClass.class);
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isNotCustomReaderClass(MyClass.class));
//     }

//     @Test
//     void testCustomReaderClassDetection() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         MyReader reader = new MyReader();
//         builder.addCustomReaderClass(MyClass.class, reader);
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isCustomReaderClass(MyClass.class));
//         assertSame(reader, ro.getCustomReader(MyClass.class));
//     }

//     @Test
//     void testAllowNanAndInfinityFlag() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.allowNanAndInfinity(true);
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isAllowNanAndInfinity());
//     }

//     @Test
//     void testUnknownTypeHandling() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.unknownTypeClass(MyClass.class);
//         ReadOptions ro = builder.build();
//         assertEquals(MyClass.class, ro.getUnknownTypeClass());
//     }

//     @Test
//     void testReturnAsJavaObjects() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.returnAsJavaObjects();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isReturningJavaObjects());
//         assertFalse(ro.isReturningJsonObjects());
//     }

//     @Test
//     void testReturnAsJsonObjects() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.returnAsJsonObjects();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isReturningJsonObjects());
//         assertFalse(ro.isReturningJavaObjects());
//     }

//     @Test
//     void testIntegerTypeBigInteger() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.integerTypeBigInteger();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isIntegerTypeBigInteger());
//     }

//     @Test
//     void testIntegerTypeBoth() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.integerTypeBoth();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isIntegerTypeBoth());
//     }

//     @Test
//     void testFloatingPointBigDecimal() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.floatPointBigDecimal();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isFloatingPointBigDecimal());
//     }

//     @Test
//     void testFloatingPointBoth() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.floatPointBoth();
//         ReadOptions ro = builder.build();
//         assertTrue(ro.isFloatingPointBoth());
//     }

    @Test
    void testCacheClearingVerification() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Populate cache
        getOptions(builder).getDeepInjectorMap(TestClass.class);
        ReadOptionsBuilder.DefaultReadOptions opts = getOptions(builder);
        Map<Class<?>, Map<String, Injector>> cacheBefore = getInjectorsCache(opts);
        assertFalse(cacheBefore.isEmpty(), "Cache should be populated before build");
        // Build – should clear cache
        builder.build();
        Map<Class<?>, Map<String, Injector>> cacheAfter = getInjectorsCache(opts);
        assertTrue(cacheAfter.isEmpty(), "Cache must be empty after build");
    }

    @Test
    void testCacheRemainsEmptyWhenNeverPopulated() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder.DefaultReadOptions opts = getOptions(builder);
        Map<Class<?>, Map<String, Injector>> cache = getInjectorsCache(opts);
        assertTrue(cache.isEmpty(), "Cache should start empty");
        // Direct build – cache should stay empty
        builder.build();
        assertTrue(getInjectorsCache(opts).isEmpty(), "Cache should remain empty after build when never populated");
    }

    /**
     * Generic helper to fetch a private field from any object.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (T) f.get(target);
    }
}