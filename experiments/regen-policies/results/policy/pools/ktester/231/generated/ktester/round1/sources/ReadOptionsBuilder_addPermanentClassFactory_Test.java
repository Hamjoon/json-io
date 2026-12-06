package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentClassFactory_Test {

    /**
     * Simple class used as the key for the permanent factory registration.
     */
    static class TestClass {
    }

    /**
     * Dummy {@link JsonReader.ClassFactory} implementation that creates a {@link TestClass} instance.
     */
    static class DummyFactory implements JsonReader.ClassFactory {

        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return new TestClass();
        }
    }

    /**
     * Implementation of {@link JsonReader.ClassFactory} that carries a {@code name}
     * useful for assertions.
     */
    static class NamedFactory implements JsonReader.ClassFactory {

        private final String name;

        NamedFactory(String name) {
            this.name = name;
        }

        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            // For the purpose of these tests the actual instance is irrelevant.
            return null;
        }

        String getName() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the static map is empty before each test to avoid cross‑test contamination.
        clearBaseClassFactories();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the static map after each test.
        clearBaseClassFactories();
    }

    /**
     * Utility method that clears the private static {@code BASE_CLASS_FACTORIES} map
     * inside {@link ReadOptionsBuilder}. This is done via reflection because the field
     * is not part of the public API.
     */
    private static void clearBaseClassFactories() {
        try {
            Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, JsonReader.ClassFactory> map = (Map<Class<?>, JsonReader.ClassFactory>) field.get(null);
            map.clear();
        } catch (Exception e) {
            throw new RuntimeException("Failed to clear BASE_CLASS_FACTORIES", e);
        }
    }

    /**
     * Retrieves the factory stored for {@code key} from the private static map.
     */
    private static JsonReader.ClassFactory getFactoryFromMap(Class<?> key) {
        try {
            Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, JsonReader.ClassFactory> map = (Map<Class<?>, JsonReader.ClassFactory>) field.get(null);
            return map.get(key);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read BASE_CLASS_FACTORIES", e);
        }
    }

    /**
     * Data for the {@code AddNewFactory} group.
     */
    static Stream<Arguments> addNewFactoryProvider() {
        return Stream.of(Arguments.of(String.class, new NamedFactory("StringFactory")), Arguments.of(Integer.class, new NamedFactory("IntegerFactory")));
    }

    /**
     * Data for the {@code OverwriteExistingFactory} group.
     */
    static Stream<Arguments> overwriteFactoryProvider() {
        NamedFactory first = new NamedFactory("FirstLongFactory");
        NamedFactory second = new NamedFactory("SecondLongFactory");
        return Stream.of(Arguments.of(Long.class, first, second));
    }

    /**
     * Helper to obtain the current size of the static map.
     */
    private static int getMapSize() {
        try {
            Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, JsonReader.ClassFactory> map = (Map<Class<?>, JsonReader.ClassFactory>) field.get(null);
            return map.size();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that a permanent class factory added via the static method is visible
     * in subsequently built {@link ReadOptions} instances and that it does not affect
     * {@link ReadOptions} objects built before the registration.
     */
    @Test
    void testAddPermanentClassFactoryIsSeenInNewReadOptions() {
        // Build a ReadOptions before any registration – it must not contain the factory.
        ReadOptions optionsBefore = new ReadOptionsBuilder().build();
        assertNull(optionsBefore.getClassFactory(TestClass.class), "Factory should not be present before registration");
        // Register the permanent factory.
        JsonReader.ClassFactory factory = new DummyFactory();
        ReadOptionsBuilder.addPermanentClassFactory(TestClass.class, factory);
        // Build a new ReadOptions – it should now contain the factory.
        ReadOptions optionsAfter = new ReadOptionsBuilder().build();
        assertSame(factory, optionsAfter.getClassFactory(TestClass.class), "Factory registered permanently should be returned by new ReadOptions");
    }

    /**
     * Ensures that calling {@code addPermanentClassFactory} a second time for the same
     * source class overwrites the previously registered factory.
     */
    @Test
    void testAddPermanentClassFactoryOverridesPrevious() {
        JsonReader.ClassFactory firstFactory = new DummyFactory();
        // anonymous class implementation (lambda not allowed because ClassFactory is not functional)
        JsonReader.ClassFactory secondFactory = new JsonReader.ClassFactory() {

            @Override
            public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
                return new TestClass();
            }
        };
        // Register first factory.
        ReadOptionsBuilder.addPermanentClassFactory(TestClass.class, firstFactory);
        ReadOptions optionsAfterFirst = new ReadOptionsBuilder().build();
        assertSame(firstFactory, optionsAfterFirst.getClassFactory(TestClass.class));
        // Register second factory – it should replace the first one.
        ReadOptionsBuilder.addPermanentClassFactory(TestClass.class, secondFactory);
        ReadOptions optionsAfterSecond = new ReadOptionsBuilder().build();
        assertSame(secondFactory, optionsAfterSecond.getClassFactory(TestClass.class));
    }

    /**
     * Checks that a previously built {@link ReadOptions} instance does not magically
     * gain the newly added permanent factory (i.e., the factory list is captured at build time).
     */
    @Test
    void testExistingReadOptionsUnchangedAfterRegistration() {
        ReadOptions preBuilt = new ReadOptionsBuilder().build();
        // Register a new permanent factory.
        NamedFactory factory = new NamedFactory("TestFactory");
        ReadOptionsBuilder.addPermanentClassFactory(TestClass.class, factory);
        // The earlier built options must still not contain the factory.
        assertNull(preBuilt.getClassFactory(TestClass.class), "ReadOptions built before registration must remain unchanged");
    }

    /**
     * Verifies that a newly added permanent factory is stored in the static map.
     * This test is parameterised to cover several class‑factory pairs.
     */
    @ParameterizedTest(name = "[{index}] addPermanentClassFactory({0}, {1}.name)")
    @MethodSource("addNewFactoryProvider")
    void testAddNewFactory(Class<?> sourceClass, NamedFactory factory) {
        // Act
        ReadOptionsBuilder.addPermanentClassFactory(sourceClass, factory);
        // Assert
        JsonReader.ClassFactory stored = getFactoryFromMap(sourceClass);
        assertNotNull(stored, "Factory should be present in the map after registration");
        assertSame(factory, stored, "Stored factory must be the exact instance that was added");
        assertEquals(factory.getName(), ((NamedFactory) stored).getName(), "Factory name should match the one supplied");
    }

    /**
     * After adding a second, unrelated factory, both entries must exist.
     */
    @Test
    void testAddSecondUnrelatedFactoryKeepsFirst() {
        NamedFactory stringFactory = new NamedFactory("StringFactory");
        NamedFactory integerFactory = new NamedFactory("IntegerFactory");
        // Register first factory.
        ReadOptionsBuilder.addPermanentClassFactory(String.class, stringFactory);
        // Register second, unrelated factory.
        ReadOptionsBuilder.addPermanentClassFactory(Integer.class, integerFactory);
        // Verify both are present.
        assertSame(stringFactory, getFactoryFromMap(String.class));
        assertSame(integerFactory, getFactoryFromMap(Integer.class));
    }

    /**
     * Ensures that passing {@code null} as the source class results in a
     * {@link NullPointerException}. {@link ConcurrentHashMap} does not allow null keys.
     */
    @Test
    void testAddPermanentClassFactory_NullSourceClass() {
        NamedFactory dummy = new NamedFactory("NullFactory");
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentClassFactory(null, dummy), "Null sourceClass should cause NullPointerException");
    }

    /**
     * Ensures that passing {@code null} as the factory results in a
     * {@link NullPointerException}. {@link ConcurrentHashMap} does not allow null values.
     */
    @Test
    void testAddPermanentClassFactory_NullFactory() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentClassFactory(Boolean.class, null), "Null factory should cause NullPointerException");
    }

    /**
     * Verifies that registering a factory for a class that already has a factory
     * overwrites the previous entry without changing the map size.
     */
    @ParameterizedTest(name = "[{index}] overwrite factory for {0}")
    @MethodSource("overwriteFactoryProvider")
    void testOverwriteExistingFactory(Class<?> sourceClass, NamedFactory firstFactory, NamedFactory secondFactory) {
        // Register the first factory.
        ReadOptionsBuilder.addPermanentClassFactory(sourceClass, firstFactory);
        int sizeAfterFirst = getMapSize();
        // Register the second factory (should replace the first).
        ReadOptionsBuilder.addPermanentClassFactory(sourceClass, secondFactory);
        int sizeAfterSecond = getMapSize();
        // Assertions
        assertSame(secondFactory, getFactoryFromMap(sourceClass), "The second factory must replace the first one");
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Map size must stay the same after overwriting an existing entry");
    }

    /**
     * Checks that an array class (e.g., {@code String[]}) can be used as a key.
     */
    @Test
    void testArrayClassFactory() {
        NamedFactory arrayFactory = new NamedFactory("StringArrayFactory");
        ReadOptionsBuilder.addPermanentClassFactory(String[].class, arrayFactory);
        assertSame(arrayFactory, getFactoryFromMap(String[].class));
    }

    /**
     * Checks that an interface type (e.g., {@code List}) can be registered.
     */
    @Test
    void testInterfaceClassFactory() {
        NamedFactory listFactory = new NamedFactory("ListFactory");
        ReadOptionsBuilder.addPermanentClassFactory(List.class, listFactory);
        assertSame(listFactory, getFactoryFromMap(List.class));
    }

    /**
     * Checks that a primitive type (e.g., {@code int}) can be used as a key.
     */
    @Test
    void testPrimitiveClassFactory() {
        NamedFactory intFactory = new NamedFactory("IntPrimitiveFactory");
        ReadOptionsBuilder.addPermanentClassFactory(int.class, intFactory);
        assertSame(intFactory, getFactoryFromMap(int.class));
    }

    /**
     * Demonstrates that concurrent registrations are safe. Two threads add factories
     * for different classes at the same time; after both complete the map must contain
     * both entries.
     */
    @Test
    void testConcurrentAdditions() throws Exception {
        NamedFactory threadFactory = new NamedFactory("ThreadFactory");
        NamedFactory doubleFactory = new NamedFactory("DoubleFactory");
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable addThreadFactory = () -> {
            try {
                // wait for the go‑signal
                startLatch.await();
                ReadOptionsBuilder.addPermanentClassFactory(Thread.class, threadFactory);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable addDoubleFactory = () -> {
            try {
                startLatch.await();
                ReadOptionsBuilder.addPermanentClassFactory(Double.class, doubleFactory);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        exec.submit(addThreadFactory);
        exec.submit(addDoubleFactory);
        // Release both threads simultaneously.
        startLatch.countDown();
        // Wait for both to finish.
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Both threads should finish quickly");
        exec.shutdownNow();
        // Verify both factories are present.
        assertSame(threadFactory, getFactoryFromMap(Thread.class));
        assertSame(doubleFactory, getFactoryFromMap(Double.class));
    }

    /**
     * Verifies that a {@link ReadOptions} built *after* registration sees the factory.
     */
    @Test
    void testReadOptionsSeesFactoryAddedAfterBuild() {
        // Register factory first.
        NamedFactory factory = new NamedFactory("TestFactory");
        ReadOptionsBuilder.addPermanentClassFactory(TestClass.class, factory);
        // Build options after registration.
        ReadOptions options = new ReadOptionsBuilder().build();
        assertSame(factory, options.getClassFactory(TestClass.class), "Factory registered permanently should be returned by new ReadOptions");
    }
}
