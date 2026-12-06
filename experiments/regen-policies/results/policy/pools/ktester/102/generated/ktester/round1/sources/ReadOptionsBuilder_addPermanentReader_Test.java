package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.*;
// <-- added import for Mockito
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentReader_Test {

    /**
     * Holds a reference to the private static {@code BASE_READERS} map.
     */
    private static Map<Class<?>, JsonReader.JsonClassReader> baseReadersMap;

    /* -------------------------------------------------------------
     *  Helper placeholder class for simple key usage.
     * ------------------------------------------------------------- */
    private static class SampleClass {
        // No content needed – the class identity is sufficient for the test.
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test suite.
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        f.setAccessible(true);
        // The field is static, so the instance argument is {@code null}.
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> map = (Map<Class<?>, JsonReader.JsonClassReader>) f.get(null);
        baseReadersMap = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseReadersMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseReadersMap.clear();
    }

    @Test
    void addPermanentReader_ShouldStoreReaderInBaseReaders(@Mock JsonReader.JsonClassReader mockReader) {
        // GIVEN
        Class<?> targetClass = SampleClass.class;
        // WHEN
        ReadOptionsBuilder.addPermanentReader(targetClass, mockReader);
        // THEN
        assertTrue(baseReadersMap.containsKey(targetClass), "BASE_READERS should contain the class after addPermanentReader");
        assertSame(mockReader, baseReadersMap.get(targetClass), "The stored reader must be the same instance that was supplied");
    }

    @Test
    void addPermanentReader_WhenCalledTwiceForSameClass_ShouldReplacePreviousReader(@Mock JsonReader.JsonClassReader firstReader, @Mock JsonReader.JsonClassReader secondReader) {
        // GIVEN
        Class<?> targetClass = SampleClass.class;
        ReadOptionsBuilder.addPermanentReader(targetClass, firstReader);
        assertSame(firstReader, baseReadersMap.get(targetClass), "First call must store the first reader");
        // WHEN
        ReadOptionsBuilder.addPermanentReader(targetClass, secondReader);
        // THEN
        assertEquals(1, baseReadersMap.size(), "Map size should remain 1 after replacement");
        assertSame(secondReader, baseReadersMap.get(targetClass), "Second call must replace the previous reader");
    }

    @Test
    void addPermanentReader_AddsDistinctClasses_CanCoexist() {
        // GIVEN
        JsonReader.JsonClassReader reader1 = Mockito.mock(JsonReader.JsonClassReader.class, "DummyReader1");
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class, "DummyReader2");
        // WHEN
        ReadOptionsBuilder.addPermanentReader(String.class, reader1);
        ReadOptionsBuilder.addPermanentReader(Integer.class, reader2);
        // THEN
        assertEquals(2, baseReadersMap.size(), "Map should contain two distinct entries");
        assertSame(reader1, baseReadersMap.get(String.class), "String should map to DummyReader1");
        assertSame(reader2, baseReadersMap.get(Integer.class), "Integer should map to DummyReader2");
    }

    @Test
    void addPermanentReader_ReplaceExistingEntry_WithThirdReader() {
        // GIVEN
        JsonReader.JsonClassReader first = Mockito.mock(JsonReader.JsonClassReader.class, "DummyReader1");
        JsonReader.JsonClassReader third = Mockito.mock(JsonReader.JsonClassReader.class, "DummyReader3");
        ReadOptionsBuilder.addPermanentReader(String.class, first);
        assertSame(first, baseReadersMap.get(String.class));
        // WHEN
        ReadOptionsBuilder.addPermanentReader(String.class, third);
        // THEN
        assertEquals(1, baseReadersMap.size(), "Map size stays 1 after replacement");
        assertSame(third, baseReadersMap.get(String.class), "String should now map to DummyReader3");
    }

    @Test
    void addPermanentReader_NullClass_ThrowsNPE() {
        JsonReader.JsonClassReader dummy = Mockito.mock(JsonReader.JsonClassReader.class, "DummyReader4");
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentReader(null, dummy), "Passing null as class should throw NullPointerException");
    }

    @Test
    void addPermanentReader_NullReader_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentReader(Boolean.class, null), "Passing null as reader should throw NullPointerException");
    }

    @Test
    void addPermanentReader_PrimitiveClassKey_IsAccepted() {
        JsonReader.JsonClassReader primitiveReader = Mockito.mock(JsonReader.JsonClassReader.class, "PrimitiveReader");
        ReadOptionsBuilder.addPermanentReader(int.class, primitiveReader);
        assertSame(primitiveReader, baseReadersMap.get(int.class), "Primitive int.class should be accepted as a key");
    }

    @Test
    void addPermanentReader_ArrayClassKey_IsAccepted() {
        JsonReader.JsonClassReader arrayReader = Mockito.mock(JsonReader.JsonClassReader.class, "ArrayReader");
        ReadOptionsBuilder.addPermanentReader(String[].class, arrayReader);
        assertSame(arrayReader, baseReadersMap.get(String[].class), "Array class (String[].class) should be accepted as a key");
    }

    @Test
    void addPermanentReader_InterfaceClassKey_IsAccepted() {
        JsonReader.JsonClassReader interfaceReader = Mockito.mock(JsonReader.JsonClassReader.class, "InterfaceReader");
        ReadOptionsBuilder.addPermanentReader(java.util.List.class, interfaceReader);
        assertSame(interfaceReader, baseReadersMap.get(java.util.List.class), "Interface class (java.util.List) should be accepted as a key");
    }

    @Test
    void addPermanentReader_AbstractClassKey_IsAccepted() {
        JsonReader.JsonClassReader abstractReader = Mockito.mock(JsonReader.JsonClassReader.class, "AbstractClassReader");
        ReadOptionsBuilder.addPermanentReader(java.util.AbstractList.class, abstractReader);
        assertSame(abstractReader, baseReadersMap.get(java.util.AbstractList.class), "Abstract class should be accepted as a key");
    }

    @Test
    void addPermanentReader_SameInstance_NoSizeChange() {
        JsonReader.JsonClassReader sameReader = Mockito.mock(JsonReader.JsonClassReader.class, "SameReaderInstance");
        // First insertion
        ReadOptionsBuilder.addPermanentReader(Long.class, sameReader);
        assertEquals(1, baseReadersMap.size());
        // Second insertion with the *same* instance
        ReadOptionsBuilder.addPermanentReader(Long.class, sameReader);
        assertEquals(1, baseReadersMap.size(), "Adding the same reader instance again must not increase map size");
        assertSame(sameReader, baseReadersMap.get(Long.class), "Mapping must still point to the original reader instance");
    }

    @Test
    void addPermanentReader_ConcurrentCalls_ThreadSafety() throws Exception {
        // Two distinct readers for the same class
        JsonReader.JsonClassReader readerA = Mockito.mock(JsonReader.JsonClassReader.class, "ConcurrentReader1");
        JsonReader.JsonClassReader readerB = Mockito.mock(JsonReader.JsonClassReader.class, "ConcurrentReader2");
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable taskA = () -> {
            try {
                // wait for both threads to be ready
                startLatch.await();
                ReadOptionsBuilder.addPermanentReader(Double.class, readerA);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable taskB = () -> {
            try {
                startLatch.await();
                ReadOptionsBuilder.addPermanentReader(Double.class, readerB);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        exec.submit(taskA);
        exec.submit(taskB);
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        doneLatch.await(2, TimeUnit.SECONDS);
        exec.shutdownNow();
        // Verify that exactly one entry exists and its value is one of the two readers
        assertEquals(1, baseReadersMap.size(), "After concurrent adds, map must contain exactly one entry for Double.class");
        JsonReader.JsonClassReader stored = baseReadersMap.get(Double.class);
        assertTrue(stored == readerA || stored == readerB, "Stored reader must be either ConcurrentReader1 or ConcurrentReader2");
    }
}
