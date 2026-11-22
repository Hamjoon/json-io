package com.cedarsoftware.io;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceCustomReaderClasses_Test {

    /* -------------------------------------------------------------
     *  Test fixtures – simple dummy reader implementations and
     *  target classes used only for identification in the tests.
     * ------------------------------------------------------------- */
    static class DummyClassA {
    }

    static class DummyClassB {
    }

    static class DummyReaderA implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new DummyClassA();
        }
    }

    static class DummyReaderB implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new DummyClassB();
        }
    }

    static class SampleClass {
    }

    static class OtherClass {
    }

    static class Animal {
    }

    static class Dog extends Animal {
    }

    static class SampleReader implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new SampleClass();
        }
    }

    static class OtherReader implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new OtherClass();
        }
    }

    static class AnimalReader implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new Animal();
        }
    }

    static class DogReader implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new Dog();
        }
    }

    /* -------------------------------------------------------------
     *  Helper method for parameterised tests (optional future use).
     * ------------------------------------------------------------- */
    static Object[][] nullValueProvider() {
        return new Object[][] { { null, NullPointerException.class }, { new HashMap<Class<?>, JsonReader.JsonClassReader>() {

            {
                put(null, new SampleReader());
            }
        }, IllegalArgumentException.class } };
    }

    /* -------------------------------------------------------------
     *  Test: replaceCustomReaderClasses should overwrite any existing
     *  custom readers with the supplied map.
     * ------------------------------------------------------------- */
    @Test
    void testReplaceCustomReaderClassesOverridesExisting() {
        // Arrange – builder with an initial custom reader.
        DummyReaderA readerA = new DummyReaderA();
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomReaderClass(DummyClassA.class, readerA);
        // Act – replace with a new map containing a different reader.
        DummyReaderB readerB = new DummyReaderB();
        Map<Class<?>, JsonReader.JsonClassReader> newMap = new HashMap<>();
        newMap.put(DummyClassB.class, readerB);
        builder.replaceCustomReaderClasses(newMap);
        ReadOptions options = builder.build();
        // Assert – the original entry is gone, the new one is present.
        assertFalse(options.isCustomReaderClass(DummyClassA.class), "Original custom reader should have been removed");
        assertTrue(options.isCustomReaderClass(DummyClassB.class), "New custom reader should be present");
        assertSame(readerB, options.getCustomReader(DummyClassB.class), "The stored reader must be the exact instance supplied");
    }

    /* -------------------------------------------------------------
     *  Test: passing an empty map clears all previously registered
     *  custom readers.
     * ------------------------------------------------------------- */
    @Test
    void testReplaceCustomReaderClassesWithEmptyMapClearsAll() {
        // Arrange – builder with two custom readers.
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomReaderClass(DummyClassA.class, new DummyReaderA()).addCustomReaderClass(DummyClassB.class, new DummyReaderB());
        // Act – replace with an empty map.
        builder.replaceCustomReaderClasses(new HashMap<>());
        ReadOptions options = builder.build();
        // Assert – no custom readers should remain.
        assertFalse(options.isCustomReaderClass(DummyClassA.class), "Custom reader for DummyClassA should have been cleared");
        assertFalse(options.isCustomReaderClass(DummyClassB.class), "Custom reader for DummyClassB should have been cleared");
    }

    @Test
    void testReplaceCustomReaderClassesNullArgument() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.replaceCustomReaderClasses(null), "Passing null should throw NullPointerException");
    }

    @Test
    void testReplaceCustomReaderClassesMapWithNullKey() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        // illegal key
        map.put(null, new SampleReader());
        // The underlying ClassValueMap throws IllegalArgumentException for null keys.
        assertThrows(RuntimeException.class, () -> builder.replaceCustomReaderClasses(map), "Map containing a null key should cause an exception");
    }

    @Test
    void testReplaceCustomReaderClassesMapWithNullValue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        // null value is allowed – stored as sentinel
        map.put(SampleClass.class, null);
        builder.replaceCustomReaderClasses(map);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(SampleClass.class), "Key should be present even if the value is null");
        assertNull(options.getCustomReader(SampleClass.class), "Retrieving the reader for a null value should return null");
    }

    @Test
    void testReplaceCustomReaderClassesMultipleEntries() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(SampleClass.class, new SampleReader());
        map.put(OtherClass.class, new OtherReader());
        builder.replaceCustomReaderClasses(map);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(SampleClass.class));
        assertTrue(options.isCustomReaderClass(OtherClass.class));
        assertSame(map.get(SampleClass.class), options.getCustomReader(SampleClass.class));
        assertSame(map.get(OtherClass.class), options.getCustomReader(OtherClass.class));
    }

    @Test
    void testReplaceCustomReaderClassesSourceMapIsCopied() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> source = new HashMap<>();
        source.put(SampleClass.class, new SampleReader());
        builder.replaceCustomReaderClasses(source);
        // Mutate source after the call
        source.put(OtherClass.class, new OtherReader());
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(SampleClass.class));
        assertFalse(options.isCustomReaderClass(OtherClass.class), "Mutation of the source map after the call must not affect the builder");
    }

    @Test
    void testReplaceCustomReaderClassesSubsequentCallsOverwritePrevious() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // first call
        Map<Class<?>, JsonReader.JsonClassReader> first = new HashMap<>();
        first.put(SampleClass.class, new SampleReader());
        builder.replaceCustomReaderClasses(first);
        // second call – different entry
        Map<Class<?>, JsonReader.JsonClassReader> second = new HashMap<>();
        second.put(OtherClass.class, new OtherReader());
        builder.replaceCustomReaderClasses(second);
        ReadOptions options = builder.build();
        assertFalse(options.isCustomReaderClass(SampleClass.class), "First entry should have been cleared by the second call");
        assertTrue(options.isCustomReaderClass(OtherClass.class));
    }

    @Test
    void testReplaceCustomReaderClassesWithUnmodifiableMap() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> mutable = new HashMap<>();
        mutable.put(SampleClass.class, new SampleReader());
        Map<Class<?>, JsonReader.JsonClassReader> unmodifiable = Collections.unmodifiableMap(mutable);
        builder.replaceCustomReaderClasses(unmodifiable);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(SampleClass.class));
        assertSame(mutable.get(SampleClass.class), options.getCustomReader(SampleClass.class));
    }

    @Test
    void testReplaceCustomReaderClassesPrimitiveWrapperKey() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(Integer.class, new SampleReader());
        builder.replaceCustomReaderClasses(map);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(Integer.class));
        assertSame(map.get(Integer.class), options.getCustomReader(Integer.class));
    }

    @Test
    void testReplaceCustomReaderClassesInterfaceKey() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(List.class, new SampleReader());
        builder.replaceCustomReaderClasses(map);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(List.class));
        assertSame(map.get(List.class), options.getCustomReader(List.class));
    }

    @Test
    void testReplaceCustomReaderClassesSubclassKeys() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(Animal.class, new AnimalReader());
        map.put(Dog.class, new DogReader());
        builder.replaceCustomReaderClasses(map);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(Animal.class));
        assertTrue(options.isCustomReaderClass(Dog.class));
        assertSame(map.get(Animal.class), options.getCustomReader(Animal.class));
        assertSame(map.get(Dog.class), options.getCustomReader(Dog.class));
    }

    @Test
    void testReplaceCustomReaderClassesNonClassKeyThrows() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Raw map to allow a non‑Class key
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap();
        rawMap.put("notAClass", new SampleReader());
        // The putAll call will attempt to cast the key to Class and fail.
        assertThrows(ClassCastException.class, () -> builder.replaceCustomReaderClasses(rawMap), "A map containing a non‑Class key should cause ClassCastException");
    }
}