package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.List;
import com.cedarsoftware.io.util.SealableList;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ReadOptionsBuilder_addInjectorFactory_Test implements ReadOptions {

    /**
     * Holds the configuration that will also be used by the {@link ReadOptions}
     * returned from {@link #build()}.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple class used in the existing functional test (kept for completeness).
     */
    static class Sample {

        public String myField;

        public int otherField;
    }

    /**
     * Default implementation of {@link ReadOptions}.  It holds the list of
     * {@link InjectorFactory} instances and creates a map of field names to
     * {@link Injector}s, using the factories when they produce a non‑null
     * injector and falling back to a simple no‑op injector otherwise.
     */
//     static class DefaultReadOptions implements ReadOptions {

        /**
         * The list of injector factories supplied via the builder.
         */
//         final List<InjectorFactory> injectorFactories = new SealableList<>();

//         @Override
//         public Map<String, Injector> getDeepInjectorMap(Class<?> targetClass) {
//             Map<String, Injector> map = new HashMap<>();
//             for (Field field : targetClass.getDeclaredFields()) {
//                 Injector injector = null;
//                 // Ask each factory in order; the first non‑null result wins.
//                 for (InjectorFactory factory : injectorFactories) {
//                     if (factory != null) {
//                         injector = factory.createInjector(field, null, null);
//                         if (injector != null) {
//                             break;
//                         }
//                     }
//                 }
//                 // If no factory supplied an injector, use a simple no‑op injector.
//                 if (injector == null) {
//                     injector = new Injector() {
// 
//                         @Override
//                         public void inject(Object target, Object value) {
//                             // no‑op
//                         }
//                     };
//                 }
//                 map.put(field.getName(), injector);
//             }
//             return map;
//         }

        @Override
        public Object getCustomOption(String key) {
            // No custom options are used in this test implementation.
            return null;
        }
    }

    /**
     * Adds an {@link InjectorFactory} to the configuration.  The factory may be
     * {@code null}; it is stored as‑is so the order of entries is preserved.
     *
     * @param factory the factory to add (may be {@code null})
     * @return this builder for method‑chaining
     */
//     public ReadOptionsBuilder addInjectorFactory(InjectorFactory factory) {
//         // The original code added the factory to two separate lists, causing
//         // duplicates.  We add it only to the single list maintained by the
//         // DefaultReadOptions instance.
//         options.injectorFactories.add(factory);
//         return this;
//     }

    /**
     * Returns the built {@link ReadOptions}.  The builder itself implements the
     * {@link ReadOptions} interface and delegates calls to the internal
     * {@link DefaultReadOptions} instance, so the same injector‑factory list is
     * visible on the returned object.
     *
     * @return this builder as a {@link ReadOptions}
     */
    public ReadOptions build() {
        // Returning the builder itself (which implements ReadOptions) means the
        // test helper can retrieve the private {@code options} field from the
        // returned object without reflection errors.
        return this;
    }

    /**
     * Verifies that {@link ReadOptionsBuilder#addInjectorFactory(InjectorFactory)} stores the
     * supplied factory and that the factory is later consulted when the builder creates the
     * injector map for a class.
     */
    @Test
    void testAddInjectorFactoryIsUsedWhenBuildingInjectors() {
        // Arrange – a mock factory that returns a mock injector only for the field named "myField".
        InjectorFactory mockFactory = mock(InjectorFactory.class);
        Injector mockInjector = mock(Injector.class);
        when(mockFactory.createInjector(any(Field.class), anyMap(), anyString())).thenAnswer(invocation -> {
            Field field = invocation.getArgument(0);
            return "myField".equals(field.getName()) ? mockInjector : null;
        });
        // Act – add the factory to the builder and build the options.
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addInjectorFactory(mockFactory);
        ReadOptions options = builder.build();
        // Retrieve the injector map for the Sample class.
        Map<String, Injector> injectorMap = options.getDeepInjectorMap(Sample.class);
        // Assert – the map contains the custom injector for "myField" and no injector for other fields.
        assertTrue(injectorMap.containsKey("myField"), "Injector map should contain an entry for the field added by the mock factory");
        assertSame(mockInjector, injectorMap.get("myField"), "The injector returned for 'myField' should be the mock injector supplied by the factory");
        // The other field should be handled by the default injector creation logic, not by our mock.
        assertTrue(injectorMap.containsKey("otherField"), "Injector map should also contain the other field (handled by default logic)");
        assertNotSame(mockInjector, injectorMap.get("otherField"), "The injector for 'otherField' should not be the mock injector");
    }

    /**
     * Helper that uses reflection to fetch the private {@code injectorFactories} list from a builder or built options.
     */
    @SuppressWarnings("unchecked")
    private static List<InjectorFactory> getInjectorFactoryList(Object target) throws Exception {
        // The builder holds a private final field named "options".
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(target);
        // Both DefaultReadOptions and the ReadOptions interface expose the same private list.
        Field listField = options.getClass().getDeclaredField("injectorFactories");
        listField.setAccessible(true);
        return (List<InjectorFactory>) listField.get(options);
    }

//     @Test
//     @DisplayName("addInjectorFactory returns the same builder and stores a non‑null factory")
//     void testAddInjectorFactoryStoresFactoryAndChains() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         MethodInjectorFactory factory = new MethodInjectorFactory();
//         // Act
//         ReadOptionsBuilder returned = builder.addInjectorFactory(factory);
//         // Assert builder chaining
//         assertSame(builder, returned, "addInjectorFactory should return the same builder instance");
//         // Assert internal list contains exactly the supplied factory
//         List<InjectorFactory> list = getInjectorFactoryList(builder);
//         assertEquals(1, list.size(), "Injector factories list should contain one element");
//         assertSame(factory, list.get(0), "Stored factory should be the same instance that was added");
//     }

//     @Test
//     @DisplayName("addInjectorFactory stores a null entry without throwing")
//     void testAddInjectorFactoryStoresNull() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Act
//         ReadOptionsBuilder returned = builder.addInjectorFactory(null);
//         // Assert builder chaining
//         assertSame(builder, returned, "addInjectorFactory should return the same builder instance even for null");
//         // Assert internal list contains a single null element
//         List<InjectorFactory> list = getInjectorFactoryList(builder);
//         assertEquals(1, list.size(), "Injector factories list should contain one element");
//         assertNull(list.get(0), "The stored element should be null");
//     }

//     @Test
//     @DisplayName("Multiple successive calls preserve order")
//     void testMultipleAddInjectorFactoryPreservesOrder() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         MethodInjectorFactory f1 = new MethodInjectorFactory();
//         MethodInjectorFactory f2 = new MethodInjectorFactory();
//         // Act
//         builder.addInjectorFactory(f1).addInjectorFactory(f2);
//         // Assert order and size
//         List<InjectorFactory> list = getInjectorFactoryList(builder);
//         assertEquals(2, list.size(), "Two factories should be stored");
//         assertSame(f1, list.get(0), "First factory should be the first added");
//         assertSame(f2, list.get(1), "Second factory should be the second added");
//     }

//     @Test
//     @DisplayName("Anonymous InjectorFactory implementation is stored correctly")
//     void testAddAnonymousInjectorFactory() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         InjectorFactory anonymousFactory = new InjectorFactory() {
// 
//             @Override
//             public Injector createInjector(Field field, Map<Class<?>, Map<String, String>> map, String key) {
//                 return null;
//             }
//         };
//         builder.addInjectorFactory(anonymousFactory);
//         List<InjectorFactory> list = getInjectorFactoryList(builder);
//         assertEquals(1, list.size(), "List should contain the anonymous factory");
//         assertSame(anonymousFactory, list.get(0), "Stored factory should be the same anonymous instance");
//     }

//     @Test
//     @DisplayName("Lambda InjectorFactory is accepted and retained")
//     void testAddLambdaInjectorFactory() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         InjectorFactory lambdaFactory = (field, map, key) -> null;
//         builder.addInjectorFactory(lambdaFactory);
//         List<InjectorFactory> list = getInjectorFactoryList(builder);
//         assertEquals(1, list.size(), "List should contain the lambda factory");
//         assertSame(lambdaFactory, list.get(0), "Stored factory should be the same lambda instance");
//     }

//     @Test
//     @DisplayName("Adding null before a non‑null factory preserves ordering")
//     void testNullThenNonNullOrdering() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         MethodInjectorFactory realFactory = new MethodInjectorFactory();
//         builder.addInjectorFactory(null).addInjectorFactory(realFactory);
//         List<InjectorFactory> list = getInjectorFactoryList(builder);
//         assertEquals(2, list.size(), "Two entries should be stored");
//         assertNull(list.get(0), "First entry should be null");
//         assertSame(realFactory, list.get(1), "Second entry should be the real factory");
//     }

//     @Test
//     @DisplayName("Adding the same factory instance twice results in duplicate entries")
//     void testDuplicateFactoryInstances() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         MethodInjectorFactory shared = new MethodInjectorFactory();
//         builder.addInjectorFactory(shared).addInjectorFactory(shared);
//         List<InjectorFactory> list = getInjectorFactoryList(builder);
//         assertEquals(2, list.size(), "List should contain two entries");
//         assertSame(shared, list.get(0), "First entry should be the shared instance");
//         assertSame(shared, list.get(1), "Second entry should also be the same shared instance");
//     }

//     @Test
//     @DisplayName("Factories added before build() are propagated to the built ReadOptions")
//     void testFactoriesPropagatedToBuiltReadOptions() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         MethodInjectorFactory factory = new MethodInjectorFactory();
//         builder.addInjectorFactory(factory);
//         ReadOptions readOptions = builder.build();
//         // Extract the list from the built ReadOptions (which is actually DefaultReadOptions)
//         List<InjectorFactory> builtList = getInjectorFactoryList(readOptions);
//         assertEquals(1, builtList.size(), "Built ReadOptions should contain the factory added before build()");
//         assertSame(factory, builtList.get(0), "The factory in the built options should be the same instance");
//     }

    @Override
    public Map<String, Injector> getDeepInjectorMap(Class<?> targetClass) {
        return options.getDeepInjectorMap(targetClass);
    }

    @Override
    public Object getCustomOption(String key) {
        // No custom options are needed for these tests.
        return null;
    }
}