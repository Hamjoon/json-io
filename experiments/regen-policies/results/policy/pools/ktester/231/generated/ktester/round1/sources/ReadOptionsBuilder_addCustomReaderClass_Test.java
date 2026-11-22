package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addCustomReaderClass_Test {

    private ReadOptionsBuilder builder;

    private DummyReader dummyReader;

    /**
     * Simple class used as a key for the custom reader map.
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
        // The underlying ClassValueMap does not accept null keys, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> builder.addCustomReaderClass(null, dummyReader), "Passing a null class should throw NullPointerException");
    }

    @Test
    void addCustomReaderClass_nullReader_isAllowedAndReturnedAsNull() {
        // given – register a null reader for a valid class
        builder.addCustomReaderClass(String.class, null);
        // when
        ReadOptions options = builder.build();
        // then – the map contains the key, isCustomReaderClass reports true,
        // and getCustomReader returns null (the placeholder is filtered out).
        assertTrue(options.isCustomReaderClass(String.class), "isCustomReaderClass should be true even when the stored reader is null");
        assertNull(options.getCustomReader(String.class), "getCustomReader should return null when the registered reader is null");
    }
}
