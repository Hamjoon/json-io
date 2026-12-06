package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentReader_Test {

    /**
     * Simple class used as a key for the permanent‑reader map.
     */
    static class PermanentReadClass {
    }

    /**
     * First dummy implementation of {@link JsonReader.JsonClassReader}.
     */
    static class DummyReader1 implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new PermanentReadClass();
        }
    }

    /**
     * Second dummy implementation – used to verify replacement behaviour.
     */
    static class DummyReader2 implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new PermanentReadClass();
        }
    }

    /**
     * Clears the static map before each test to avoid cross‑test contamination.
     */
    @BeforeEach
    void clearBaseReaders() throws Exception {
        getBaseReadersMap().clear();
    }

    /* --------------------------------------------------------------
     *  Normal insertion tests
     * -------------------------------------------------------------- */
    private static Stream<Arguments> normalInsertionProvider() {
        JsonClassReader stringReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return "test";
            }
        };
        JsonClassReader dateReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return new Date(0L);
            }
        };
        return Stream.of(Arguments.of(String.class, stringReader, "String reader should be stored"), Arguments.of(Date.class, dateReader, "Date reader should be stored"));
    }

    @Test
    void addPermanentReader_registersReaderAndCanBeRetrieved() {
        // GIVEN – a fresh reader instance
        JsonReader.JsonClassReader reader = new DummyReader1();
        // WHEN – the permanent reader is added
        ReadOptionsBuilder.addPermanentReader(PermanentReadClass.class, reader);
        ReadOptions options = new ReadOptionsBuilder().build();
        // THEN – the options report the custom reader correctly
        assertTrue(options.isCustomReaderClass(PermanentReadClass.class), "The class should be recognised as having a custom reader");
        assertSame(reader, options.getCustomReader(PermanentReadClass.class), "The stored reader instance should be the one that was added");
    }

    @Test
    void addPermanentReader_whenCalledTwice_replacesPreviousReader() {
        // GIVEN – two distinct reader implementations
        JsonReader.JsonClassReader firstReader = new DummyReader1();
        JsonReader.JsonClassReader secondReader = new DummyReader2();
        // WHEN – first reader is registered, then a second one for the same class
        ReadOptionsBuilder.addPermanentReader(PermanentReadClass.class, firstReader);
        ReadOptionsBuilder.addPermanentReader(PermanentReadClass.class, secondReader);
        ReadOptions options = new ReadOptionsBuilder().build();
        // THEN – the second reader should have replaced the first
        assertTrue(options.isCustomReaderClass(PermanentReadClass.class), "The class should still be recognised as having a custom reader");
        assertSame(secondReader, options.getCustomReader(PermanentReadClass.class), "The second reader should replace the first one");
    }

    /**
     * Utility to obtain the private static {@code BASE_READERS} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonClassReader> getBaseReadersMap() throws Exception {
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        f.setAccessible(true);
        return (Map<Class<?>, JsonClassReader>) f.get(null);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalInsertionProvider")
    void addPermanentReader_normalInsertion(Class<?> clazz, JsonClassReader reader, String description) throws Exception {
        // WHEN
        ReadOptionsBuilder.addPermanentReader(clazz, reader);
        ReadOptions options = new ReadOptionsBuilder().build();
        // THEN – verify via ReadOptions (public API)
        assertTrue(options.isCustomReaderClass(clazz), "Class should be recognised as having a custom reader");
        assertSame(reader, options.getCustomReader(clazz), "Stored reader must be the exact instance that was added");
        // AND – verify internal map size via reflection
        Map<Class<?>, JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size(), "BASE_READERS should contain exactly one entry");
        assertSame(reader, map.get(clazz), "Internal map must hold the same reader instance");
    }

    /* --------------------------------------------------------------
     *  Null handling tests
     * -------------------------------------------------------------- */
    @Test
    void addPermanentReader_nullClass_throwsNPE() {
        JsonClassReader dummy = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return null;
            }
        };
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentReader(null, dummy), "Passing a null class should raise NPE");
    }

    @Test
    void addPermanentReader_nullReader_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentReader(Integer.class, null), "Passing a null reader should raise NPE");
    }

    /* --------------------------------------------------------------
     *  Override existing mapping tests
     * -------------------------------------------------------------- */
    @Test
    void addPermanentReader_overrideExistingMapping() throws Exception {
        JsonClassReader first = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return "first";
            }
        };
        JsonClassReader second = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return "second";
            }
        };
        // first insertion
        ReadOptionsBuilder.addPermanentReader(String.class, first);
        // second insertion – should replace
        ReadOptionsBuilder.addPermanentReader(String.class, second);
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isCustomReaderClass(String.class));
        assertSame(second, options.getCustomReader(String.class), "Second reader must replace the first one");
        // internal map verification
        Map<Class<?>, JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size());
        assertSame(second, map.get(String.class));
    }

    /* --------------------------------------------------------------
     *  Idempotent insertion tests
     * -------------------------------------------------------------- */
    @Test
    void addPermanentReader_idempotentInsertion_sameInstance() throws Exception {
        JsonClassReader reader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return Boolean.TRUE;
            }
        };
        // first insertion
        ReadOptionsBuilder.addPermanentReader(Boolean.class, reader);
        // second insertion with the *same* instance
        ReadOptionsBuilder.addPermanentReader(Boolean.class, reader);
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isCustomReaderClass(Boolean.class));
        assertSame(reader, options.getCustomReader(Boolean.class));
        Map<Class<?>, JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size(), "Map should still contain a single entry");
        assertSame(reader, map.get(Boolean.class));
    }

    /* --------------------------------------------------------------
     *  Multiple distinct insertions tests
     * -------------------------------------------------------------- */
    @Test
    void addPermanentReader_multipleDistinctInsertions() throws Exception {
        JsonClassReader shortReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return (short) 1;
            }
        };
        JsonClassReader bigDecimalReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return java.math.BigDecimal.TEN;
            }
        };
        JsonClassReader localDateReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return java.time.LocalDate.of(2000, 1, 1);
            }
        };
        ReadOptionsBuilder.addPermanentReader(Short.class, shortReader);
        ReadOptionsBuilder.addPermanentReader(java.math.BigDecimal.class, bigDecimalReader);
        ReadOptionsBuilder.addPermanentReader(java.time.LocalDate.class, localDateReader);
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isCustomReaderClass(Short.class));
        assertTrue(options.isCustomReaderClass(java.math.BigDecimal.class));
        assertTrue(options.isCustomReaderClass(java.time.LocalDate.class));
        assertSame(shortReader, options.getCustomReader(Short.class));
        assertSame(bigDecimalReader, options.getCustomReader(java.math.BigDecimal.class));
        assertSame(localDateReader, options.getCustomReader(java.time.LocalDate.class));
        Map<Class<?>, JsonClassReader> map = getBaseReadersMap();
        assertEquals(3, map.size(), "Map should contain exactly three distinct entries");
    }

    /* --------------------------------------------------------------
     *  Primitive and array types tests
     * -------------------------------------------------------------- */
    @Test
    void addPermanentReader_primitiveAndArrayTypes() throws Exception {
        JsonClassReader intReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                // autoboxed to Integer
                return 42;
            }
        };
        JsonClassReader stringArrayReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return new String[] { "a", "b" };
            }
        };
        ReadOptionsBuilder.addPermanentReader(int.class, intReader);
        ReadOptionsBuilder.addPermanentReader(String[].class, stringArrayReader);
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isCustomReaderClass(int.class));
        assertTrue(options.isCustomReaderClass(String[].class));
        assertSame(intReader, options.getCustomReader(int.class));
        assertSame(stringArrayReader, options.getCustomReader(String[].class));
        Map<Class<?>, JsonClassReader> map = getBaseReadersMap();
        assertEquals(2, map.size(), "Map should contain both primitive and array entries");
    }

    /* --------------------------------------------------------------
     *  Concurrent insertion tests
     * -------------------------------------------------------------- */
    @Test
    void addPermanentReader_concurrentInsertions() throws Exception {
        JsonClassReader charReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return 'x';
            }
        };
        JsonClassReader floatReader = new JsonClassReader() {

            @Override
            public Object read(Object json, Resolver resolver) {
                return 3.14f;
            }
        };
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        exec.submit(() -> {
            try {
                startLatch.await();
                ReadOptionsBuilder.addPermanentReader(Character.class, charReader);
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        });
        exec.submit(() -> {
            try {
                startLatch.await();
                ReadOptionsBuilder.addPermanentReader(Float.class, floatReader);
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        });
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Both threads should finish in time");
        exec.shutdownNow();
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isCustomReaderClass(Character.class));
        assertTrue(options.isCustomReaderClass(Float.class));
        assertSame(charReader, options.getCustomReader(Character.class));
        assertSame(floatReader, options.getCustomReader(Float.class));
        Map<Class<?>, JsonClassReader> map = getBaseReadersMap();
        assertEquals(2, map.size(), "Both concurrent insertions must be present");
    }
}
