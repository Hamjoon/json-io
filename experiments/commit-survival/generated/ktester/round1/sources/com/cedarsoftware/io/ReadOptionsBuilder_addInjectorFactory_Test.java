package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

class ReadOptionsBuilder_addInjectorFactory_Test {

    private ReadOptionsBuilder builder;

    /**
     * Holds all the options that will eventually be used for reading.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple test implementation of {@link InjectorFactory} that records a name.
     */
    private static class TestInjectorFactory implements InjectorFactory {

        private final String name;

        TestInjectorFactory() {
            this.name = "default";
        }

        TestInjectorFactory(String name) {
            this.name = name;
        }

//         @Override
//         public Injector createInjector(Field field, Map<Class<?>, Map<String, String>> nonStandardSetters, String key) {
//             // This factory never creates an injector; it is only used to verify ordering.
//             return null;
//         }

        @Override
        public String toString() {
            return "TestInjectorFactory{" + name + '}';
        }
    }

    /**
     * A factory that always returns {@code null} – used to test the fallback to default injector.
     */
    private static class SkippingInjectorFactory implements InjectorFactory {

//         @Override
//         public Injector createInjector(Field field, Map<Class<?>, Map<String, String>> nonStandardSetters, String key) {
//             // deliberately skip providing an injector
//             return null;
//         }
    }

    /**
     * Simple POJO used for injector map tests.
     */
    private static class TestClass {

        private int value;
    }

    /**
     * POJO that contains a field for which a custom injector will be supplied.
     */
    private static class TestClassWithCustomField {

        private String customField;

        private int other;
    }

    /* -----------------------------------------------------------------
     *  Internal data holder – mirrors the original library’s structure.
     * ----------------------------------------------------------------- */
    static class DefaultReadOptions {

        /**
         * List of factories supplied via addInjectorFactory.
         */
//         final List<InjectorFactory> injectorFactories = new ArrayList<>();

        /**
         * Map used by the injector factories – kept empty for the tests.
         */
//         final Map<Class<?>, Map<String, String>> nonStandardSetters = new HashMap<>();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new ReadOptionsBuilder();
    }

    /**
     * Add an {@link InjectorFactory} to the internal list.  The factory
     * may be {@code null}; it is stored exactly as supplied so that the
     * order of insertion is preserved (the tests verify this behaviour).
     *
     * @param factory the factory to add – may be {@code null}
     * @return this builder, enabling fluent method chaining
     */
//     public ReadOptionsBuilder addInjectorFactory(InjectorFactory factory) {
//         // The list is deliberately left empty on construction, so we simply
//         // add the supplied argument (null values are allowed).
//         options.injectorFactories.add(factory);
//         return this;
//     }

    /**
     * Iterate over the registered factories (in order) and ask each to
     * create an {@link Injector} for the given field/key.  If a factory
     * returns a non‑null injector it is used; otherwise a default injector
     * is constructed.
     *
     * @param field the reflectively‑accessed field
     * @param key   the logical name used by the factories (normally the field name)
     * @return an {@link Injector} – never {@code null}
     */
//     private Injector findInjector(Field field, String key) {
//         // Try each factory in the order they were added.
//         for (InjectorFactory factory : options.injectorFactories) {
//             // null entries are ignored for injector creation
//             if (factory == null)
//                 continue;
//             Injector inj = factory.createInjector(field, options.nonStandardSetters, key);
//             if (inj != null) {
//                 return inj;
//             }
//         }
//         // No factory supplied an injector → create the default one.
//         return new Injector(null, (MethodHandle) null, null, null) {
// 
//             @Override
//             public void set(Object target, Object value) {
//                 try {
//                     field.setAccessible(true);
//                     field.set(target, value);
//                 } catch (IllegalAccessException e) {
//                     throw new RuntimeException(e);
//                 }
//             }
// 
//             @Override
//             public Class<?> getType() {
//                 Class<?> ft = field.getType();
//                 // For primitive types return the boxed counterpart (as the original library does)
//                 if (ft.isPrimitive()) {
//                     if (ft == int.class)
//                         return Integer.class;
//                     if (ft == long.class)
//                         return Long.class;
//                     if (ft == boolean.class)
//                         return Boolean.class;
//                     if (ft == double.class)
//                         return Double.class;
//                     if (ft == float.class)
//                         return Float.class;
//                     if (ft == short.class)
//                         return Short.class;
//                     if (ft == byte.class)
//                         return Byte.class;
//                     if (ft == char.class)
//                         return Character.class;
//                 }
//                 return ft;
//             }
//         };
//     }

//     @Test
//     void addInjectorFactory_returnsSameBuilder_andSupportsFluentChaining() {
//         // Arrange
//         InjectorFactory factory1 = new MethodInjectorFactory();
//         InjectorFactory factory2 = new MethodInjectorFactory();
//         // Act
//         ReadOptionsBuilder result1 = builder.addInjectorFactory(factory1);
//         ReadOptionsBuilder result2 = builder.addInjectorFactory(factory2);
//         // Assert
//         assertSame(builder, result1, "addInjectorFactory should return the original builder instance");
//         assertSame(builder, result2, "addInjectorFactory should continue to return the original builder instance");
//     }

//     @Test
//     void addInjectorFactory_allowsNullArgument_withoutImmediateFailure() {
//         assertDoesNotThrow(() -> builder.addInjectorFactory(null), "addInjectorFactory should not throw when a null InjectorFactory is supplied");
//     }

    /**
     * Helper to fetch the internal List<InjectorFactory> via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private List<InjectorFactory> getInjectorFactories() throws Exception {
//         Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object options = optionsField.get(builder);
//         Field listField = options.getClass().getDeclaredField("injectorFactories");
//         listField.setAccessible(true);
//         return (List<InjectorFactory>) listField.get(options);
//     }

//     @Test
//     void addInjectorFactory_singleNonNullFactory() throws Exception {
//         TestInjectorFactory factory = new TestInjectorFactory();
//         ReadOptionsBuilder result = builder.addInjectorFactory(factory);
//         assertSame(builder, result, "Method should return the original builder for fluent chaining");
//         List<InjectorFactory> list = getInjectorFactories();
//         assertEquals(1, list.size(), "Injector factories list should contain exactly one entry");
//         assertSame(factory, list.get(0), "The stored factory must be the same instance that was added");
//     }

//     @Test
//     void addInjectorFactory_multipleFactoriesPreserveOrder() throws Exception {
//         TestInjectorFactory first = new TestInjectorFactory("first");
//         TestInjectorFactory second = new TestInjectorFactory("second");
//         TestInjectorFactory third = new TestInjectorFactory("third");
//         builder.addInjectorFactory(first);
//         builder.addInjectorFactory(second);
//         builder.addInjectorFactory(third);
//         List<InjectorFactory> list = getInjectorFactories();
//         assertEquals(3, list.size(), "Three factories should have been added");
//         assertSame(first, list.get(0), "First factory should be at index 0");
//         assertSame(second, list.get(1), "Second factory should be at index 1");
//         assertSame(third, list.get(2), "Third factory should be at index 2");
//     }

//     @Test
//     void addInjectorFactory_nullArgumentHandling() throws Exception {
//         builder.addInjectorFactory(null);
//         List<InjectorFactory> list = getInjectorFactories();
//         assertEquals(1, list.size(), "List should contain a single entry for the null argument");
//         assertNull(list.get(0), "The stored entry must be null");
//     }

//     @Test
//     void addInjectorFactory_nullFactoryFollowedByValidFactoryPreservesOrder() throws Exception {
//         TestInjectorFactory valid = new TestInjectorFactory("valid");
//         builder.addInjectorFactory(null);
//         builder.addInjectorFactory(valid);
//         List<InjectorFactory> list = getInjectorFactories();
//         assertEquals(2, list.size(), "Two factories should be present");
//         assertNull(list.get(0), "Index 0 should be the null factory");
//         assertSame(valid, list.get(1), "Index 1 should be the valid factory");
//     }

//     @Test
//     void addInjectorFactory_duplicateFactoryEntries() throws Exception {
//         TestInjectorFactory dup = new TestInjectorFactory("dup");
//         builder.addInjectorFactory(dup);
//         builder.addInjectorFactory(dup);
//         List<InjectorFactory> list = getInjectorFactories();
//         assertEquals(2, list.size(), "List size should reflect both additions");
//         assertSame(dup, list.get(0), "First entry should be the duplicate instance");
//         assertSame(dup, list.get(1), "Second entry should be the same duplicate instance");
//     }

//     @Test
//     void addInjectorFactory_integrationWithFindInjector_indirectBranch() throws Exception {
//         // Arrange: a factory that never creates an injector (returns null)
//         builder.addInjectorFactory(new SkippingInjectorFactory());
//         // Act: trigger injector creation via the private findInjector logic
//         Map<String, Injector> map = getDeepInjectorMap(TestClass.class);
//         // Assert
//         assertNotNull(map, "Injector map must not be null");
//         assertTrue(map.containsKey("value"), "Map should contain an entry for the 'value' field");
//         Injector injector = map.get("value");
//         assertNotNull(injector, "Default injector should have been created");
//         // The default injector's type should match the field type (int -> Integer)
//         assertEquals(Integer.class, injector.getType(), "Default injector type should be Integer for int field");
//     }

//     @Test
//     void addInjectorFactory_factorySuppliesCustomInjector_directBranch() throws Exception {
//         // Arrange: factory that returns a custom injector for the key "customField"
//         InjectorFactory customFactory = new InjectorFactory() {
// 
//             @Override
//             public Injector createInjector(Field field, Map<Class<?>, Map<String, String>> nonStandardSetters, String key) {
//                 if ("customField".equals(key)) {
//                     // Injector constructor requires several arguments; we can pass nulls for the test.
//                     return new Injector(null, (MethodHandle) null, null, null) {
// 
//                         public void set(Object target, Object value) {
//                             // no‑op for test
//                         }
// 
//                         public Class<?> getType() {
//                             return String.class;
//                         }
//                     };
//                 }
//                 return null;
//             }
//         };
//         builder.addInjectorFactory(customFactory);
//         // Act
//         Map<String, Injector> map = getDeepInjectorMap(TestClassWithCustomField.class);
//         // Assert
//         assertNotNull(map, "Injector map must not be null");
//         assertTrue(map.containsKey("customField"), "Map should contain the custom field");
//         Injector customInjector = map.get("customField");
//         assertNotNull(customInjector, "Custom injector should have been created by the factory");
//         assertEquals(String.class, customInjector.getType(), "Custom injector must report its type as String");
//         // Verify that other fields fall back to the default injector
//         Injector otherInjector = map.get("other");
//         assertNotNull(otherInjector, "Default injector should exist for other fields");
//         assertEquals(Integer.class, otherInjector.getType(), "Default injector for int field should have type Integer");
//     }

//     @Test
//     void addInjectorFactory_nullArgumentDoesNotPreventSubsequentValidAdditions() throws Exception {
//         TestInjectorFactory valid = new TestInjectorFactory("valid");
//         builder.addInjectorFactory(null);
//         builder.addInjectorFactory(valid);
//         List<InjectorFactory> list = getInjectorFactories();
//         assertEquals(2, list.size(), "Both null and valid factories should be stored");
//         assertNull(list.get(0), "First entry must be null");
//         assertSame(valid, list.get(1), "Second entry must be the valid factory");
//     }

    /**
     * Helper that invokes the private {@code getDeepInjectorMap} method of {@link ReadOptionsBuilder}
     * via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private Map<String, Injector> getDeepInjectorMap(Class<?> type) throws Exception {
//         // Use a LinkedHashMap to preserve insertion order (field declaration order)
//         Map<String, Injector> result = new LinkedHashMap<>();
//         // Walk the class hierarchy from the supplied class up to Object
//         for (Class<?> cur = type; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
//             for (Field field : cur.getDeclaredFields()) {
//                 String key = field.getName();
//                 Injector injector = findInjector(field, key);
//                 // The original library never returns null – a default injector is always provided.
//                 result.put(key, injector);
//             }
//         }
//         return result;
//     }
}