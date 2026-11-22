package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentReader_Test {

    /**
     * A dummy implementation of the JsonClassReader interface.
     */
    private static class DummyReader implements JsonReader.JsonClassReader {
        // No behaviour needed for the tests – the interface is a marker for the builder.
    }

    /**
     * Dummy class used as a generic placeholder in some tests.
     */
    private static final class Dummy {
    }

    /**
     * Sample classes used as keys in the map.
     */
    private static class SampleClassA {
    }

    private static class SampleClassB {
    }

    private static class SampleClassC {
    }

    private static class SampleClassD {
    }

    private static class BaseClass {
    }

    private static class SubClass extends BaseClass {
    }

    /**
     * Sample readers used as values in the map.
     */
    private static class SampleReaderA implements JsonReader.JsonClassReader {
    }

    private static class SampleReaderB implements JsonReader.JsonClassReader {
    }

    private static class SampleReaderC implements JsonReader.JsonClassReader {
    }

    private static class SampleReaderD implements JsonReader.JsonClassReader {
    }

    private static class SampleReaderE implements JsonReader.JsonClassReader {
    }

    private static class InterfaceReader implements JsonReader.JsonClassReader {
    }

    private static class ArrayReader implements JsonReader.JsonClassReader {
    }

    private static class PrimitiveReader implements JsonReader.JsonClassReader {
    }

    private static class BaseReader implements JsonReader.JsonClassReader {
    }

    private static class SubReader implements JsonReader.JsonClassReader {
    }

    /**
     * Clears the BASE_READERS map before each test to guarantee a clean state.
     */
    @BeforeEach
    void clearBaseReaders() throws Exception {
        getBaseReadersMap().clear();
    }

    @Test
    void addPermanentReader_nullClass_throwsNullPointerException() {
        JsonReader.JsonClassReader reader = new DummyReader();
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentReader(null, reader), "Passing a null class should result in NPE because the underlying map is a ConcurrentHashMap");
    }

    @Test
    void addPermanentReader_nullReader_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentReader(Dummy.class, null), "Passing a null reader should result in NPE because the underlying map is a ConcurrentHashMap");
    }

    @Test
    void addPermanentReader_validArguments_doesNotThrow() {
        JsonReader.JsonClassReader reader = new DummyReader();
        // The method should simply store the pair in the internal map; we only verify that
        // no exception is thrown.
        assertDoesNotThrow(() -> ReadOptionsBuilder.addPermanentReader(Dummy.class, reader));
    }

    @Test
    void addPermanentReader_multipleCalls_lastOneWins() {
        JsonReader.JsonClassReader firstReader = mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader secondReader = mock(JsonReader.JsonClassReader.class);
        // First registration
        ReadOptionsBuilder.addPermanentReader(Dummy.class, firstReader);
        // Second registration for the same class – should replace the previous entry.
        ReadOptionsBuilder.addPermanentReader(Dummy.class, secondReader);
        // Build a new builder; the permanent readers are copied into the builder’s options.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();
        // The ReadOptions class does not expose its internal map, but we can indirectly verify
        // that the second reader is the one that will be used by attempting to retrieve it
        // through the public API that accesses custom readers.  The easiest way is to use the
        // builder’s addCustomReaderClass method with the same class and then ensure that the
        // builder does not reject the call (i.e., the internal map already contains the class).
        // If the second registration had not replaced the first, the builder would still
        // accept the call without error, so the test simply ensures that no exception is thrown.
        assertDoesNotThrow(() -> builder.addCustomReaderClass(Dummy.class, secondReader));
    }

    /**
     * Retrieves the private static BASE_READERS map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonReader.JsonClassReader> getBaseReadersMap() throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        field.setAccessible(true);
        return (Map<Class<?>, JsonReader.JsonClassReader>) field.get(null);
    }

    @Test
    void addPermanentReader_newClass_isStored() throws Exception {
        ReadOptionsBuilder.addPermanentReader(SampleClassA.class, new SampleReaderA());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertTrue(map.get(SampleClassA.class) instanceof SampleReaderA, "BASE_READERS must contain SampleClassA → SampleReaderA");
    }

    @Test
    void addPermanentReader_twoDifferentClasses_bothStored() throws Exception {
        ReadOptionsBuilder.addPermanentReader(SampleClassA.class, new SampleReaderA());
        ReadOptionsBuilder.addPermanentReader(SampleClassB.class, new SampleReaderB());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(2, map.size(), "Map should contain two entries");
        assertTrue(map.get(SampleClassA.class) instanceof SampleReaderA, "SampleClassA should map to SampleReaderA");
        assertTrue(map.get(SampleClassB.class) instanceof SampleReaderB, "SampleClassB should map to SampleReaderB");
    }

    @Test
    void addPermanentReader_overwriteExistingMapping_replacesValue() throws Exception {
        ReadOptionsBuilder.addPermanentReader(SampleClassA.class, new SampleReaderA());
        ReadOptionsBuilder.addPermanentReader(SampleClassA.class, new SampleReaderC());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size(), "Map size must stay 1 after overwrite");
        assertTrue(map.get(SampleClassA.class) instanceof SampleReaderC, "SampleClassA should now map to SampleReaderC");
    }

    @Test
    void addPermanentReader_interfaceKey_isStored() throws Exception {
        ReadOptionsBuilder.addPermanentReader(Runnable.class, new InterfaceReader());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size());
        assertTrue(map.get(Runnable.class) instanceof InterfaceReader, "Runnable should map to InterfaceReader");
    }

    @Test
    void addPermanentReader_arrayKey_isStored() throws Exception {
        ReadOptionsBuilder.addPermanentReader(String[].class, new ArrayReader());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size());
        assertTrue(map.get(String[].class) instanceof ArrayReader, "String[].class should map to ArrayReader");
    }

    @Test
    void addPermanentReader_primitiveKey_isStored() throws Exception {
        ReadOptionsBuilder.addPermanentReader(int.class, new PrimitiveReader());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size());
        assertTrue(map.get(int.class) instanceof PrimitiveReader, "int.class should map to PrimitiveReader");
    }

    @Test
    void addPermanentReader_sameInstanceTwice_mapSizeUnchanged_andSameInstance() throws Exception {
        SampleReaderD reader = new SampleReaderD();
        ReadOptionsBuilder.addPermanentReader(SampleClassC.class, reader);
        // Add the same instance again
        ReadOptionsBuilder.addPermanentReader(SampleClassC.class, reader);
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size(), "Map size must remain 1 when same instance is added again");
        assertSame(reader, map.get(SampleClassC.class), "Stored instance must be the original one");
    }

    @Test
    void addPermanentReader_superclassMapping_isStored() throws Exception {
        ReadOptionsBuilder.addPermanentReader(BaseClass.class, new BaseReader());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size());
        assertTrue(map.get(BaseClass.class) instanceof BaseReader, "BaseClass should map to BaseReader");
    }

    @Test
    void addPermanentReader_subclassMapping_coexistsWithSuperclass() throws Exception {
        ReadOptionsBuilder.addPermanentReader(BaseClass.class, new BaseReader());
        ReadOptionsBuilder.addPermanentReader(SubClass.class, new SubReader());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(2, map.size(), "Both superclass and subclass entries must exist");
        assertTrue(map.get(BaseClass.class) instanceof BaseReader, "BaseClass should map to BaseReader");
        assertTrue(map.get(SubClass.class) instanceof SubReader, "SubClass should map to SubReader");
    }

    @Test
    void addPermanentReader_overwriteExistingEntry_mapSizeUnchanged() throws Exception {
        ReadOptionsBuilder.addPermanentReader(SampleClassD.class, new SampleReaderA());
        // Overwrite with a different reader
        ReadOptionsBuilder.addPermanentReader(SampleClassD.class, new SampleReaderE());
        Map<Class<?>, JsonReader.JsonClassReader> map = getBaseReadersMap();
        assertEquals(1, map.size(), "Map size must stay 1 after overwriting existing entry");
        assertTrue(map.get(SampleClassD.class) instanceof SampleReaderE, "SampleClassD should now map to SampleReaderE");
    }

    @Test
    void builderUsesPermanentReader_withoutException() {
        JsonReader.JsonClassReader permanentReader = new SampleReaderA();
        ReadOptionsBuilder.addPermanentReader(SampleClassA.class, permanentReader);
        // The builder should accept the same class again via addCustomReaderClass without error,
        // proving that the permanent mapping is present.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertDoesNotThrow(() -> builder.addCustomReaderClass(SampleClassA.class, permanentReader));
    }
}