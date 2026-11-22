package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.time.ZoneId;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addCustomReaderClass_Test {

    private ReadOptionsBuilder builder;

    /**
     * Mocked custom reader that will be registered with the builder.
     */
    @Mock
    private JsonReader.JsonClassReader mockReader;

    /**
     * A simple class used only for testing the custom‑reader registration.
     */
    private static final class TestBean {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

    /* --------------------------------------------------------------
     *  Helper methods to create dummy JsonClassReader implementations
     * -------------------------------------------------------------- */
//     private static JsonReader.JsonClassReader dummyReader(Object returnValue) {
//         JsonReader.JsonClassReader reader = mock(JsonReader.JsonClassReader.class);
//         // The concrete signature of JsonClassReader.read is:
//         // Object read(JsonReader reader, JsonObject json, Object root, String path)
//         // We stub it to return the supplied value regardless of arguments.
//         when(reader.read(any(JsonReader.class), any(), any(), anyString())).thenReturn(returnValue);
//         return reader;
//     }

    /* --------------------------------------------------------------
     *  Parameterized test data for simple registration scenarios
     * -------------------------------------------------------------- */
    private static Stream<Arguments> simpleRegistrationProvider() {
        return Stream.of(// normal addition
        Arguments.of(String.class, dummyReader(null), true, "String class with non‑null reader"), // primitive class key
        Arguments.of(int.class, dummyReader(0), true, "primitive int class"), // interface List class
        Arguments.of(List.class, dummyReader(Collections.emptyList()), true, "interface List class"), // null class key (allowed by LinkedHashMap)
        Arguments.of(null, dummyReader(null), true, "null class key"), // null customReader value
        Arguments.of(HashMap.class, null, true, "null customReader value"));
    }

    @Test
    void addCustomReaderClass_registersReaderAndReturnsBuilder() {
        // GIVEN – a builder, a target class and a mocked JsonClassReader (already injected by Mockito)
        // WHEN – we register the custom reader
        ReadOptionsBuilder returned = builder.addCustomReaderClass(TestBean.class, mockReader);
        // THEN – the builder should be returned (fluent API)
        assertSame(builder, returned, "addCustomReaderClass should return the same builder instance");
        // Build the immutable ReadOptions to inspect the internal state
        ReadOptions readOptions = builder.build();
        // The class should now be recognized as having a custom reader
        assertTrue(readOptions.isCustomReaderClass(TestBean.class), "The class should be marked as having a custom reader after registration");
        // The stored reader should be exactly the mock we supplied
        assertSame(mockReader, readOptions.getCustomReader(TestBean.class), "The custom reader retrieved from ReadOptions must be the one that was registered");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("simpleRegistrationProvider")
    void addCustomReaderClass_simpleScenarios(Class<?> clazz, JsonReader.JsonClassReader customReader, boolean expectCustomFlag, String description) {
        // WHEN
        ReadOptionsBuilder returned = builder.addCustomReaderClass(clazz, customReader);
        // THEN – fluent API
        assertSame(builder, returned, "Method must return the same builder instance");
        // Build immutable options and verify internal map via public API
        ReadOptions readOptions = builder.build();
        // The class should be reported as having a custom reader (even if key is null)
        assertEquals(expectCustomFlag, readOptions.isCustomReaderClass(clazz), "isCustomReaderClass should reflect registration for " + description);
        // The stored reader must be exactly what we supplied (null allowed)
        assertSame(customReader, readOptions.getCustomReader(clazz), "Stored custom reader must match the supplied one for " + description);
    }

    @Test
    void addCustomReaderClass_overwritesExistingEntry() {
        JsonReader.JsonClassReader firstReader = dummyReader("first");
        JsonReader.JsonClassReader secondReader = dummyReader("second");
        // First registration
        builder.addCustomReaderClass(ArrayList.class, firstReader);
        // Overwrite with a different reader
        builder.addCustomReaderClass(ArrayList.class, secondReader);
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isCustomReaderClass(ArrayList.class), "ArrayList should still be marked as having a custom reader after overwrite");
        assertSame(secondReader, readOptions.getCustomReader(ArrayList.class), "The second reader must replace the first one");
    }

    @Test
    void addCustomReaderClass_idempotentSameReader() {
        JsonReader.JsonClassReader sharedReader = dummyReader("shared");
        // First addition
        builder.addCustomReaderClass(Double.class, sharedReader);
        // Second addition with the same reader instance
        builder.addCustomReaderClass(Double.class, sharedReader);
        ReadOptions readOptions = builder.build();
        // Map size should be 1 for the Double key
        assertTrue(readOptions.isCustomReaderClass(Double.class));
        assertSame(sharedReader, readOptions.getCustomReader(Double.class));
        // No duplicate entries – we cannot directly inspect map size, but the presence of the key once is enough
    }

    @Test
    void addCustomReaderClass_methodChainingWithOtherBuilderCalls() {
        JsonReader.ClassFactory dummyFactory = mock(JsonReader.ClassFactory.class);
        // Chain addCustomReaderClass with addClassFactory
        ReadOptionsBuilder returned = builder.addCustomReaderClass(TestBean.class, mockReader).addClassFactory(TestBean.class, dummyFactory);
        assertSame(builder, returned, "Chained calls must return the original builder");
        // Verify that both configurations are present
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isCustomReaderClass(TestBean.class));
        assertSame(mockReader, readOptions.getCustomReader(TestBean.class));
        // The class factory is not exposed via ReadOptions, but we can verify the mock interaction
        verifyNoInteractions(dummyFactory);
    }

    @Test
    void addCustomReaderClass_accessibleViaBuiltReadOptions() {
        JsonReader.JsonClassReader zoneReader = dummyReader(ZoneId.systemDefault());
        builder.addCustomReaderClass(ZoneId.class, zoneReader);
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isCustomReaderClass(ZoneId.class), "ZoneId should be recognized as having a custom reader");
        assertSame(zoneReader, readOptions.getCustomReader(ZoneId.class), "The stored ZoneId reader must be the one we added");
    }

    @Test
    void addCustomReaderClass_nullKeyAndNullValue() {
        builder.addCustomReaderClass(null, null);
        ReadOptions readOptions = builder.build();
        // Both key and value are null – the map should contain the entry without throwing
        assertTrue(readOptions.isCustomReaderClass(null), "Null key should be reported as present after registration");
        assertNull(readOptions.getCustomReader(null), "Null key should map to a null reader");
    }

    @Test
    void addCustomReaderClass_interactionWithNotCustomReaderClass() {
        JsonReader.JsonClassReader bigDecimalReader = dummyReader("bigDecimal");
        // Mark class as not‑custom‑readable, then add a custom reader
        builder.addNotCustomReaderClass(BigDecimal.class);
        builder.addCustomReaderClass(BigDecimal.class, bigDecimalReader);
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isNotCustomReaderClass(BigDecimal.class), "BigDecimal must be present in the not‑custom‑read set");
        assertTrue(readOptions.isCustomReaderClass(BigDecimal.class), "BigDecimal must also be recognized as having a custom reader");
        assertSame(bigDecimalReader, readOptions.getCustomReader(BigDecimal.class), "The custom reader for BigDecimal must be the one we supplied");
    }
}