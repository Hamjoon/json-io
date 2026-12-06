package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addCustomWrittenClasses_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh builder instance
        builder = new WriteOptionsBuilder();
    }

    @Test
    void addCustomWrittenClasses_populatesBuilderAndReturnsItself() {
        // GIVEN – a map with two custom writers
        JsonWriter.JsonClassWriter stringWriter = mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter integerWriter = mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, stringWriter);
        customMap.put(Integer.class, integerWriter);
        // WHEN – the method under test is invoked
        WriteOptionsBuilder returned = builder.addCustomWrittenClasses(customMap);
        // THEN – the builder should be returned (fluent API)
        assertSame(builder, returned, "Method should return the same builder instance");
        // Build the options to inspect the internal state (public API only)
        WriteOptions options = builder.build();
        // Verify that the custom classes are now recognized
        assertTrue(options.isCustomWrittenClass(String.class), "String class should be registered as custom written");
        assertTrue(options.isCustomWrittenClass(Integer.class), "Integer class should be registered as custom written");
        // Verify that the exact writer instances are returned
        assertSame(stringWriter, options.getCustomWriter(String.class), "Returned writer for String should be the one supplied");
        assertSame(integerWriter, options.getCustomWriter(Integer.class), "Returned writer for Integer should be the one supplied");
    }

    @Test
    void addCustomWrittenClasses_withEmptyMapLeavesBuilderUnchanged() {
        // GIVEN – an empty map
        Map<Class<?>, JsonWriter.JsonClassWriter> emptyMap = new HashMap<>();
        // WHEN – adding the empty map
        builder.addCustomWrittenClasses(emptyMap);
        WriteOptions options = builder.build();
        // THEN – no class should be reported as custom written
        assertFalse(options.isCustomWrittenClass(String.class), "String should not be registered as custom written after adding empty map");
        assertFalse(options.isCustomWrittenClass(Integer.class), "Integer should not be registered as custom written after adding empty map");
    }

    /**
     * Passing {@code null} as the argument must result in a {@link NullPointerException}
     * because {@code Map.putAll(null)} is invoked internally.
     */
    @Test
    void addCustomWrittenClasses_nullMap_throwsNullPointerException() {
        // GIVEN – a null map reference
        Map<Class<?>, JsonWriter.JsonClassWriter> nullMap = null;
        // WHEN / THEN – the builder should throw NPE
        assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClasses(nullMap), "addCustomWrittenClasses(null) should throw NullPointerException");
    }

    /**
     * Adding multiple maps sequentially must merge entries rather than replace them.
     */
    @Test
    void addCustomWrittenClasses_multipleCalls_mergeEntries() {
        // FIRST call – one entry
        JsonWriter.JsonClassWriter firstWriter = mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, firstWriter);
        builder.addCustomWrittenClasses(firstMap);
        // SECOND call – another entry
        JsonWriter.JsonClassWriter secondWriter = mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, secondWriter);
        builder.addCustomWrittenClasses(secondMap);
        // Build options and verify both entries are present
        WriteOptions options = builder.build();
        assertTrue(options.isCustomWrittenClass(String.class), "String should still be registered after second call");
        assertTrue(options.isCustomWrittenClass(Integer.class), "Integer should be registered after second call");
        assertSame(firstWriter, options.getCustomWriter(String.class), "String writer should be the first writer supplied");
        assertSame(secondWriter, options.getCustomWriter(Integer.class), "Integer writer should be the second writer supplied");
    }
}
