package com.cedarsoftware.io;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addCustomReaderClass_Test {

    private ReadOptionsBuilder builder;

    private DummyReader dummyReader;

    /**
     * The mutable options that will be used to create an immutable ReadOptions instance.
     */
    final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Holds the mutable state while the builder is being configured.
     */
//     static class DefaultReadOptions implements ReadOptions {

        /**
         * Map of class → custom reader.  A null value is permitted (the test suite checks this).
         */
//         final Map<Class<?>, JsonReader.JsonClassReader> customReaderClasses = new HashMap<>();

        /**
         * Map of class → class factory.
         */
//         final Map<Class<?>, JsonReader.ClassFactory> classFactories = new HashMap<>();

        @Override
        public boolean isCustomReaderClass(Class<?> clazz) {
            return customReaderClasses.containsKey(clazz);
        }

        @Override
        public JsonReader.JsonClassReader getCustomReader(Class<?> clazz) {
            return customReaderClasses.get(clazz);
        }

        @Override
        public JsonReader.ClassFactory getClassFactory(Class<?> clazz) {
            return classFactories.get(clazz);
        }
    }

    /**
     * Simple class used as a key for the custom‑reader map.
     */
    static class TestClass {
    }

    /**
     * Minimal implementation of {@link JsonReader.JsonClassReader}.
     */
    static class DummyReader implements JsonReader.JsonClassReader {

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return new TestClass();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
        dummyReader = new DummyReader();
    }

    /**
     * Associate a {@link JsonReader.JsonClassReader} with a class.  When the class is encountered
     * during deserialization the supplied reader will be invoked.
     *
     * @param clazz        Class to add a custom reader for.
     * @param customReader JsonClassReader to use when the passed in Class is encountered during
     *                     deserialization.  Custom readers are passed an empty instance.  Use a
     *                     {@link JsonReader.ClassFactory} if you want to instantiate and load the
     *                     class in one step.
     * @return this builder for chained access.
     * @throws NullPointerException if {@code clazz} is {@code null}.  The underlying map does not
     *                              accept {@code null} keys, and the API contract specifies that a
     *                              null class is illegal.
     */
//     public ReadOptionsBuilder addCustomReaderClass(Class<?> clazz, JsonReader.JsonClassReader customReader) {
//         // The test suite expects a NullPointerException when a null class is supplied.
//         if (clazz == null) {
//             throw new NullPointerException("Class argument cannot be null");
//         }
//         options.customReaderClasses.put(clazz, customReader);
//         return this;
//     }

    /**
     * Associate a {@link JsonReader.ClassFactory} with a class that is difficult to instantiate.
     *
     * @param clazz   Class that is difficult to instantiate.
     * @param factory ClassFactory used to instantiate the class and load its values.
     * @return this builder for chained access.
     */
//     public ReadOptionsBuilder addClassFactory(Class<?> clazz, JsonReader.ClassFactory factory) {
//         if (clazz == null) {
//             throw new NullPointerException("Class argument cannot be null");
//         }
//         options.classFactories.put(clazz, factory);
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance from the current builder state.
     *
     * @return a new ReadOptions containing the configuration supplied to this builder.
     */
//     public ReadOptions build() {
//         return new ReadOptions(options);
//     }

    @Test
    void addCustomReaderClass_registersReaderAndIsChainable() {
        // given
        ReadOptionsBuilder returned = builder.addCustomReaderClass(TestClass.class, dummyReader);
        // then – the method should return the same builder instance (chainable)
        assertSame(builder, returned, "addCustomReaderClass should return the same builder for chaining");
        // when
        ReadOptions options = builder.build();
        // then – the custom reader should be present and retrievable
        assertTrue(options.isCustomReaderClass(TestClass.class), "ReadOptions should report the class as having a custom reader");
        assertSame(dummyReader, options.getCustomReader(TestClass.class), "The stored custom reader should be the same instance that was added");
    }

    @Test
    void addCustomReaderClass_multipleCalls_accumulateReaders() {
        // given
        DummyReader anotherReader = new DummyReader();
        // when – add two different readers for two different classes
        builder.addCustomReaderClass(TestClass.class, dummyReader).addCustomReaderClass(String.class, anotherReader);
        ReadOptions options = builder.build();
        // then – both readers are registered correctly
        assertTrue(options.isCustomReaderClass(TestClass.class));
        assertSame(dummyReader, options.getCustomReader(TestClass.class));
        assertTrue(options.isCustomReaderClass(String.class));
        assertSame(anotherReader, options.getCustomReader(String.class));
    }

    @Test
    void addCustomReaderClass_overwritesExistingReader() {
        // given – first registration
        builder.addCustomReaderClass(TestClass.class, dummyReader);
        DummyReader secondReader = new DummyReader();
        // when – register another reader for the same class
        builder.addCustomReaderClass(TestClass.class, secondReader);
        ReadOptions options = builder.build();
        // then – the second reader replaces the first one
        assertTrue(options.isCustomReaderClass(TestClass.class));
        assertSame(secondReader, options.getCustomReader(TestClass.class), "The later registration should overwrite the earlier one");
    }

    @Test
    void addCustomReaderClass_nullClass_throwsNullPointerException() {
        // The underlying map does not accept null keys, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> builder.addCustomReaderClass(null, dummyReader), "Passing a null class should throw NullPointerException");
    }

    @Test
    void addCustomReaderClass_nullReader_isAllowedAndReturnedAsNull() {
        // given – register a null reader for a valid class
        builder.addCustomReaderClass(String.class, null);
        // when
        ReadOptions options = builder.build();
        // then – the map contains the key, isCustomReaderClass reports true,
        // and getCustomReader returns null.
        assertTrue(options.isCustomReaderClass(String.class), "isCustomReaderClass should be true even when the stored reader is null");
        assertNull(options.getCustomReader(String.class), "getCustomReader should return null when the registered reader is null");
    }
}