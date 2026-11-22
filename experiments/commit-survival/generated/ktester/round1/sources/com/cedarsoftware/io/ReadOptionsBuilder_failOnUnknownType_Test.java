package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_failOnUnknownType_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    private static Stream<Boolean> basicFlagProvider() {
        return Stream.of(true, false);
    }

    @Test
    void defaultFailOnUnknownType_isTrue() {
        // By default the builder should create options that fail on unknown type
        ReadOptions options = builder.build();
        assertTrue(options.isFailOnUnknownType(), "Default ReadOptions should have failOnUnknownType = true");
    }

    @Test
    void failOnUnknownType_canBeDisabled() {
        // Explicitly disable the feature and verify the built options reflect the change
        builder.failOnUnknownType(false);
        ReadOptions options = builder.build();
        assertFalse(options.isFailOnUnknownType(), "ReadOptions should have failOnUnknownType = false after calling failOnUnknownType(false)");
    }

    @Test
    void failOnUnknownType_returnsSameBuilder_forFluentChaining() {
        // The method should return the same builder instance to allow method chaining
        ReadOptionsBuilder returned = builder.failOnUnknownType(true);
        assertSame(builder, returned, "failOnUnknownType should return the same builder instance for chaining");
    }

    @ParameterizedTest(name = "failOnUnknownType({0}) should result in isFailOnUnknownType() == {0}")
    @MethodSource("basicFlagProvider")
    void basicFunctionality(boolean flag) {
        builder.failOnUnknownType(flag);
        ReadOptions options = builder.build();
        assertEquals(flag, options.isFailOnUnknownType(), "ReadOptions.isFailOnUnknownType() must reflect the value passed to failOnUnknownType()");
    }

    @Test
    void overridePreviousValue_lastCallWins() {
        // First set to true, then to false – final value must be false
        builder.failOnUnknownType(true).failOnUnknownType(false);
        ReadOptions options = builder.build();
        assertFalse(options.isFailOnUnknownType(), "The last call to failOnUnknownType should override any previous setting");
    }

    @Test
    void changingFailOnUnknownType_doesNotAffectCloseStream() {
        // Verify that only the targeted flag changes; closeStream stays at its default (true)
        builder.failOnUnknownType(false);
        ReadOptions options = builder.build();
        assertFalse(options.isFailOnUnknownType(), "failOnUnknownType should be false as set");
        assertTrue(options.isCloseStream(), "Changing failOnUnknownType must not modify the default closeStream value (true)");
    }

    @Test
    void chainedWithCloseStream_reflectsBothFlags() {
        // Chain failOnUnknownType(true) with closeStream(false) and verify both are applied
        ReadOptions options = builder.failOnUnknownType(true).closeStream(false).build();
        assertTrue(options.isFailOnUnknownType(), "failOnUnknownType should be true after chaining");
        assertFalse(options.isCloseStream(), "closeStream should be false after chaining");
    }

    @Test
    void defaultValue_withoutCallingMethod_isTrue() {
        // When the builder is used without invoking failOnUnknownType, the default is true
        ReadOptions options = builder.build();
        assertTrue(options.isFailOnUnknownType(), "Default behavior without calling failOnUnknownType should be true");
    }
}