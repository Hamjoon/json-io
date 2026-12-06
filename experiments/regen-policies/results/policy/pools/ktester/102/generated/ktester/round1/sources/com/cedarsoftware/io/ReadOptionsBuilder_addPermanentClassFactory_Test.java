import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentClassFactory_Test {

    /**
     * Holds a reference to the private static field {@code BASE_CLASS_FACTORIES}.
     */
    private static Field baseClassFactoriesField;

    /**
     * The map instance behind {@code BASE_CLASS_FACTORIES}.
     */
    @SuppressWarnings("unchecked")
//     private static Map<Class<?>, JsonReader.ClassFactory> baseClassFactories;

    class DummyClass {
    }

    /**
     * Simple stub implementation of {@link JsonReader.ClassFactory}.
     * The {@code create} method is never used by the tests; it merely
     * allows us to instantiate a concrete factory object.
     */
//     static class DummyFactory implements JsonReader.ClassFactory {

        private final String name;

        DummyFactory(String name) {
            this.name = name;
        }

        /**
         * The signature of this method matches the current definition of
         * {@link JsonReader.ClassFactory}.  The body is irrelevant for the
         * tests – it simply returns {@code null}.
         */
//         @Override
//         public Object create(Class<?> c, Map<String, Object> map, JsonReader jsonReader) {
//             // No actual instantiation needed for the tests.
//             return null;
//         }

        @Override
        public String toString() {
            return ("DummyFactory(" + name) + ")";
        }
    }

//     class DummyClass {
    }

    /* empty */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field via reflection once for the whole test class.
//         baseClassFactoriesField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        baseClassFactoriesField.setAccessible(true);
        // The field is static, so pass null as the target object.
//         baseClassFactories = (Map<Class<?>, JsonReader.ClassFactory>) (baseClassFactoriesField.get(null));
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the static map is empty for the next test.
        baseClassFactories.clear();
    }

//     private static Stream<Arguments> basicFunctionalityProvider() {
//         DummyFactory stringFactory1 = new DummyFactory("StringFactory");
//         DummyFactory stringFactory2 = new DummyFactory("StringFactory2");
//         DummyFactory integerFactory = new DummyFactory("IntegerFactory");
//         return Stream.of(arguments(String.class, stringFactory1, 1, stringFactory1, "Add a new class‑factory pair (String) and verify storage"), arguments(Integer.class, integerFactory, 2, null, "Add a second, different class‑factory pair (Integer) and verify both exist"), arguments(String.class, stringFactory2, 2, stringFactory2, "Replace the factory for an already‑registered class (String) and verify overwrite"));
//     }

//     private static Stream<Arguments> nullHandlingProvider() {
//         DummyFactory dummy = new DummyFactory("NullClassFactory");
//         return Stream.of(arguments(null, dummy, "null sourceClass should trigger NPE"), arguments(Double.class, null, "null factory should trigger NPE"));
//     }

//     private static Stream<Arguments> primitiveAndArrayProvider() {
//         return Stream.of(arguments(int.class, new DummyFactory("IntFactory"), "Add a factory for a primitive type (int)"), arguments(String[].class, new DummyFactory("StringArrayFactory"), "Add a factory for an array type (String[])"));
//     }

    /**
     * Verifies that {@code addPermanentClassFactory} stores the factory in the
     * internal map and that a fresh {@link ReadOptionsBuilder} instance can retrieve it.
     */
//     @Test
//     void addPermanentClassFactory_registersFactorySuccessfully(@Mock JsonReader.ClassFactory mockFactory) {
//         // GIVEN – a dummy class and a mocked factory
//         class DummyClass {
//         }
//         ReadOptionsBuilder.addPermanentClassFactory(DummyClass.class, mockFactory);
//         // THEN – the internal map must contain the entry
//         assertTrue(baseClassFactories.containsKey(DummyClass.class), "BASE_CLASS_FACTORIES should contain the DummyClass key after registration");
//         assertSame(mockFactory, baseClassFactories.get(DummyClass.class), "The stored factory must be the same instance that was supplied");
//         // Additionally, a newly created builder should expose the same mapping
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // The builder copies the static map into its private 'options.classFactoryMap'.
//         // Access that map via reflection.
//         try {
//             Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
//             optionsField.setAccessible(true);
//             Object optionsObj = optionsField.get(builder);
//             Field classFactoryMapField = optionsObj.getClass().getDeclaredField("classFactoryMap");
//             classFactoryMapField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Map<Class<?>, JsonReader.ClassFactory> instanceMap = (Map<Class<?>, JsonReader.ClassFactory>) classFactoryMapField.get(optionsObj);
//             assertTrue(instanceMap.containsKey(DummyClass.class), "Builder's classFactoryMap should contain the DummyClass after registration");
//             assertSame(mockFactory, instanceMap.get(DummyClass.class), "Builder's classFactoryMap should hold the same factory instance");
//         } catch (ReflectiveOperationException e) {
//             fail("Reflection failed while verifying builder's internal state: " + e);
//         }
//     }

    /**
     * Verifies that factories are stored, that a second distinct entry is added,
     * and that adding a factory for an already‑registered class overwrites the
     * previous one.
     */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("basicFunctionalityProvider")
//     void addPermanentClassFactory_basicFunctionality(Class<?> sourceClass, JsonReader.ClassFactory factory, int expectedMapSize, JsonReader.ClassFactory expectedFactoryForString, String description) {
//         // WHEN
//         ReadOptionsBuilder.addPermanentClassFactory(sourceClass, factory);
//         // THEN – map size
//         assertEquals(expectedMapSize, baseClassFactories.size(), "Map size should match expected after registration");
//         // THEN – specific key/value checks
//         assertTrue(baseClassFactories.containsKey(sourceClass), "Map must contain the supplied source class");
//         if (sourceClass == String.class) {
//             assertSame(expectedFactoryForString, baseClassFactories.get(String.class), "String.class entry should be the expected factory instance");
//         } else {
//             assertSame(factory, baseClassFactories.get(sourceClass), "Factory stored for the key must be the exact instance supplied");
//         }
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("nullHandlingProvider")
//     void addPermanentClassFactory_nullArguments(Class<?> sourceClass, JsonReader.ClassFactory factory, String description) {
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentClassFactory(sourceClass, factory), "Expected NullPointerException for null arguments");
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("primitiveAndArrayProvider")
//     void addPermanentClassFactory_primitiveAndArrayTypes(Class<?> sourceClass, JsonReader.ClassFactory factory, String description) {
//         // WHEN
//         ReadOptionsBuilder.addPermanentClassFactory(sourceClass, factory);
//         // THEN
//         assertTrue(baseClassFactories.containsKey(sourceClass), "Map must contain the primitive/array class key");
//         assertSame(factory, baseClassFactories.get(sourceClass), "Stored factory must be the exact instance passed");
//     }

    /**
     * Spawns multiple threads that concurrently invoke {@code addPermanentClassFactory}
     * with the same key but different factories. After all threads complete the map
     * must contain exactly one entry for the class and the stored factory must be
     * one of the factories that were written (the last write wins, but the exact
     * instance is nondeterministic).
     */
//     @Test
//     void addPermanentClassFactory_concurrentUpdates() throws InterruptedException {
//         final int threadCount = 10;
//         final Class<?> targetClass = Long.class;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threadCount);
//         // Keep references to all factories so we can verify the final value belongs to this set.
//         DummyFactory[] factories = new DummyFactory[threadCount];
//         for (int i = 0; i < threadCount; i++) {
//             factories[i] = new DummyFactory("ConcurrentFactory" + i);
//             final DummyFactory factory = factories[i];
//             executor.submit(() -> {
//                 try {
//                     // ensure all threads start at the same time
//                     startLatch.await();
//                     ReadOptionsBuilder.addPermanentClassFactory(targetClass, factory);
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         // Release all threads
//         startLatch.countDown();
//         // Wait for completion
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads should finish within timeout");
//         executor.shutdownNow();
//         // Verify map consistency
//         assertEquals(1, baseClassFactories.size(), "After concurrent writes the map must contain exactly one entry for the class");
//         assertTrue(baseClassFactories.containsKey(targetClass), "Map must still contain the target class key");
//         JsonReader.ClassFactory storedFactory = baseClassFactories.get(targetClass);
//         boolean found = false;
//         for (DummyFactory f : factories) {
//             if (f == storedFactory) {
//                 found = true;
//                 break;
//             }
//         }
//         assertTrue(found, "Stored factory should be one of the factories written by the threads");
//     }
}