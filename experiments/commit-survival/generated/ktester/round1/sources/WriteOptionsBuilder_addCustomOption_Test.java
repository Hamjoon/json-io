package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class WriteOptionsBuilder_addCustomOption_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    private static Stream<Arguments> provideNormalAddCases() {
        return Stream.of(// simple numeric value
        Arguments.of("opt1", 123, 123), // empty string key (valid)
        Arguments.of("optEmpty", "emptyKeyTest", "emptyKeyTest"), // complex object – a List
        Arguments.of("complexOption", Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3)), // Boolean value
        Arguments.of("boolOption", Boolean.TRUE, Boolean.TRUE));
    }

    @Test
    void addCustomOption_NullKey_ThrowsException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> builder.addCustomOption(null, "someValue"));
        assertEquals("Custom option key must not be null.", ex.getMessage());
    }

    @Test
    void addCustomOption_NullValue_RemovesExistingOption() {
        // Add an entry first
        builder.addCustomOption("myKey", "initialValue");
        // Now remove it by passing null as the value
        builder.addCustomOption("myKey", null);
        WriteOptions options = builder.build();
        assertNull(options.getCustomOption("myKey"), "Custom option should be removed when a null value is supplied");
    }

    @Test
    void addCustomOption_NonNullValue_AddsOption() {
        builder.addCustomOption("alpha", 12345);
        WriteOptions options = builder.build();
        assertEquals(12345, options.getCustomOption("alpha"));
    }

    @Test
    void addCustomOption_OverwriteValue_UpdatesOption() {
        builder.addCustomOption("beta", "first");
        builder.addCustomOption("beta", "second");
        WriteOptions options = builder.build();
        assertEquals("second", options.getCustomOption("beta"), "The second call should overwrite the previous value.");
    }

    /* --------------------------------------------------------------------- *
     *  2.  Normal add behavior – parameterized for several value types
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: key=''{0}'', value=''{1}''")
    @MethodSource("provideNormalAddCases")
    void addCustomOption_NormalAddBehavior(String key, Object value, Object expected) {
        // Act
        builder.addCustomOption(key, value);
        WriteOptions options = builder.build();
        // Assert
        assertEquals(expected, options.getCustomOption(key), () -> "Custom option for key '" + key + "' should be stored correctly.");
    }

    /* --------------------------------------------------------------------- *
     *  5.  Fluent return – method returns the same builder instance
     * --------------------------------------------------------------------- */
    @Test
    void addCustomOption_FluentReturn_ReturnsSameBuilder() {
        WriteOptionsBuilder returned = builder.addCustomOption("fluentTest", true);
        assertSame(builder, returned, "addCustomOption should return the same WriteOptionsBuilder instance for chaining.");
    }
}
