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
class WriteOptionsBuilder_addPermanentWriter_Test {

    /**
     * Holds a reference to the private static {@code BASE_WRITERS} map.
     */
    private static Map<Class<?>, JsonWriter.JsonClassWriter> baseWritersMap;

    /**
     * Simple {@link JsonWriter.JsonClassWriter} implementation used for testing.
     */
    private static class DummyWriter implements JsonWriter.JsonClassWriter {

        private final String id;

        DummyWriter(String id) {
            this.id = id;
        }

        // The @Override annotation is omitted because the exact signature of the
        // interface method may differ across library versions; the method still
        // correctly implements the required contract.
        public void write(Object obj, JsonWriter writer, WriteOptions options) {
            // no‑op
        }

        @Override
        public String toString() {
            return "DummyWriter{" + id + '}';
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test class.
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        f.setAccessible(true);
        // The field is declared as Map<Class<?>, JsonWriter.JsonClassWriter>
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> map = (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(null);
        baseWritersMap = map;
        // Ensure a clean start – remove any entries that might have been added by other tests.
        baseWritersMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean the map after each test so tests stay independent.
        baseWritersMap.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final clean‑up (good practice, not strictly required).
        baseWritersMap.clear();
    }

    /* --------------------------------------------------------------
     *  Different class types (primitive, array, interface, abstract)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> classTypeProvider() {
        return Stream.of(Arguments.of(int.class, new DummyWriter("intWriter")), Arguments.of(String[].class, new DummyWriter("arrayWriter")), Arguments.of(List.class, new DummyWriter("listWriter")), Arguments.of(AbstractMap.class, new DummyWriter("abstractMapWriter")));
    }

    @Test
    void addPermanentWriter_storesWriterInBaseMap_andIsVisibleInNewBuilder() {
        // GIVEN
        // any concrete class works
        Class<?> targetClass = String.class;
        JsonWriter.JsonClassWriter writer = new DummyWriter("testWriter");
        // WHEN
        WriteOptionsBuilder.addPermanentWriter(targetClass, writer);
        // THEN – verify the static map contains the entry
        assertTrue(baseWritersMap.containsKey(targetClass), "BASE_WRITERS should contain the class after addPermanentWriter");
        assertSame(writer, baseWritersMap.get(targetClass), "Stored writer should be exactly the instance supplied");
        // AND – a newly created builder must copy the entry into its options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // The builder keeps its configuration in a private field named "options".
        // Use reflection to obtain that field and inspect its customWrittenClasses map.
        try {
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object optionsObj = optionsField.get(builder);
            // DefaultWriteOptions has a field called "customWrittenClasses"
            Field customMapField = optionsObj.getClass().getDeclaredField("customWrittenClasses");
            customMapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, JsonWriter.JsonClassWriter> customMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(optionsObj);
            assertTrue(customMap.containsKey(targetClass), "New builder's customWrittenClasses should contain the permanent writer");
            assertSame(writer, customMap.get(targetClass), "Writer instance in builder must be the same as the one added permanently");
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while inspecting WriteOptionsBuilder internals", e);
        }
    }

    @Test
    void addPermanentWriter_nullClass_throwsNullPointerException() {
        // GIVEN
        JsonWriter.JsonClassWriter writer = new DummyWriter("nullClassWriter");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentWriter(null, writer), "addPermanentWriter should reject a null class (ConcurrentHashMap does not allow null keys)");
    }

    @Test
    void addPermanentWriter_nullWriter_throwsNullPointerException() {
        // GIVEN
        Class<?> targetClass = Integer.class;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentWriter(targetClass, null), "addPermanentWriter should reject a null writer (ConcurrentHashMap does not allow null values)");
    }

    /* --------------------------------------------------------------
     *  Overwrite existing entry
     * -------------------------------------------------------------- */
    @Test
    void addPermanentWriter_overwritesExistingWriter() {
        Class<?> target = String.class;
        JsonWriter.JsonClassWriter first = new DummyWriter("first");
        JsonWriter.JsonClassWriter second = new DummyWriter("second");
        WriteOptionsBuilder.addPermanentWriter(target, first);
        assertSame(first, baseWritersMap.get(target));
        // second call should replace the first writer
        WriteOptionsBuilder.addPermanentWriter(target, second);
        assertSame(second, baseWritersMap.get(target), "The writer for the same class should be replaced by the later call");
    }

    @ParameterizedTest(name = "addPermanentWriter for {0}")
    @MethodSource("classTypeProvider")
    void addPermanentWriter_variousClassTypes(Class<?> clazz, JsonWriter.JsonClassWriter writer) {
        WriteOptionsBuilder.addPermanentWriter(clazz, writer);
        assertTrue(baseWritersMap.containsKey(clazz), "BASE_WRITERS should contain entry for " + clazz.getName());
        assertSame(writer, baseWritersMap.get(clazz), "Stored writer must be the exact instance supplied for " + clazz.getName());
    }

    /* --------------------------------------------------------------
     *  Map integrity with multiple entries
     * -------------------------------------------------------------- */
    @Test
    void addPermanentWriter_multipleEntries_mapIntegrity() {
        // first entry
        WriteOptionsBuilder.addPermanentWriter(String.class, new DummyWriter("string"));
        assertEquals(1, baseWritersMap.size());
        // second entry – should increase size, not replace the first
        WriteOptionsBuilder.addPermanentWriter(Boolean.class, new DummyWriter("boolean"));
        assertEquals(2, baseWritersMap.size(), "Map size should increase when a new class is added");
        assertTrue(baseWritersMap.containsKey(String.class));
        assertTrue(baseWritersMap.containsKey(Boolean.class));
    }

    @Test
    void addPermanentWriter_multipleEntries_noOverwriteUnrelated() {
        // pre‑populate with a writer for String
        JsonWriter.JsonClassWriter stringWriter = new DummyWriter("string");
        WriteOptionsBuilder.addPermanentWriter(String.class, stringWriter);
        // add a different class
        JsonWriter.JsonClassWriter doubleWriter = new DummyWriter("double");
        WriteOptionsBuilder.addPermanentWriter(Double.class, doubleWriter);
        // verify both are present and unchanged
        assertEquals(2, baseWritersMap.size());
        assertSame(stringWriter, baseWritersMap.get(String.class));
        assertSame(doubleWriter, baseWritersMap.get(Double.class));
    }

    /* --------------------------------------------------------------
     *  Concurrent additions – demonstrates thread‑safety of the underlying map
     * -------------------------------------------------------------- */
    @Test
    void addPermanentWriter_concurrentAdditions_allEntriesPresent() throws Exception {
        // Classes to add concurrently
        List<Class<?>> classes = Arrays.asList(Character.class, Short.class, Float.class, Long.class, Byte.class);
        // Create a distinct writer for each class
        Map<Class<?>, JsonWriter.JsonClassWriter> writers = new HashMap<>();
        for (Class<?> c : classes) {
            writers.put(c, new DummyWriter("writer-" + c.getSimpleName()));
        }
        ExecutorService exec = Executors.newFixedThreadPool(classes.size());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(classes.size());
        for (Class<?> c : classes) {
            JsonWriter.JsonClassWriter w = writers.get(c);
            exec.submit(() -> {
                try {
                    // ensure all threads start at the same time
                    startLatch.await();
                    WriteOptionsBuilder.addPermanentWriter(c, w);
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion (with a reasonable timeout)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All writer threads should finish");
        // Verify that every class has its writer and no entry is lost
        for (Class<?> c : classes) {
            assertTrue(baseWritersMap.containsKey(c), "BASE_WRITERS should contain entry for " + c.getName());
            assertSame(writers.get(c), baseWritersMap.get(c), "Writer instance for " + c.getName() + " must be the one added");
        }
        exec.shutdownNow();
    }
}
