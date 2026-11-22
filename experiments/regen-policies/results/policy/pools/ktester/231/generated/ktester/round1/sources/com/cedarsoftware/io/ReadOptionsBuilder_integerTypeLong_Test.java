package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ReadOptionsBuilder_integerTypeLong_Test {

    private static class SomeClass {
    }

    private static Stream<ReadOptionsBuilder> providePreviousIntegerTypeBuilders() {
        return Stream.of(new ReadOptionsBuilder().integerTypeBigInteger(),
                         new ReadOptionsBuilder().integerTypeBoth());
    }

    @Test
    void testIntegerTypeLong_isSetCorrectly() {
        // Build options with the integerTypeLong() configuration
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeLong()
                .build();
        // Verify that the integer type is LONG and the other types are false
        assertTrue(options.isIntegerTypeLong(), "integerTypeLong() should set integer type to LONG");
        assertFalse(options.isIntegerTypeBigInteger(), "integer type should not be BIG_INTEGER after integerTypeLong()");
        assertFalse(options.isIntegerTypeBoth(), "integer type should not be BOTH after integerTypeLong()");
    }

    @Test
    void testIntegerTypeLong_overwritesPreviousSetting() {
        // First set a different integer type, then override with integerTypeLong()
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBigInteger() // set to BIG_INTEGER
                .integerTypeLong()      // override to LONG
                .build();
        // The final state must be LONG
        assertTrue(options.isIntegerTypeLong(), "The last call to integerTypeLong() should override previous integer type");
        assertFalse(options.isIntegerTypeBigInteger(), "Previous integer type BIG_INTEGER should be cleared");
        assertFalse(options.isIntegerTypeBoth(), "Previous integer type BOTH should be cleared");
    }

    @Test
    void testIntegerTypeLong_isSetCorrectly_andReturnsSameBuilder() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.integerTypeLong();
        // The method should return the same builder instance for chaining
        assertSame(builder, returned, "integerTypeLong() must return the same builder instance");
        ReadOptions options = builder.build();
        // Verify that the integer type is LONG and the other types are false
        assertTrue(options.isIntegerTypeLong(), "integerTypeLong() should set integer type to LONG");
        assertFalse(options.isIntegerTypeBigInteger(), "integer type should not be BIG_INTEGER after integerTypeLong()");
        assertFalse(options.isIntegerTypeBoth(), "integer type should not be BOTH after integerTypeLong()");
    }

    @Test
    void testIntegerTypeLong_idempotentWhenCalledMultipleTimes() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .integerTypeLong() // first call
                .integerTypeLong(); // second call should have no effect
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeLong(), "Calling integerTypeLong() multiple times must keep integer type LONG");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must remain false after repeated integerTypeLong()");
        assertFalse(options.isIntegerTypeBoth(), "BOTH must remain false after repeated integerTypeLong()");
    }

    @Test
    void testIntegerTypeLong_overwritesPreviousBigIntegerSetting() {
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBigInteger() // set to BIG_INTEGER first
                .integerTypeLong()        // then override to LONG
                .build();
        assertTrue(options.isIntegerTypeLong(), "The last call to integerTypeLong() should override previous integer type");
        assertFalse(options.isIntegerTypeBigInteger(), "Previous integer type BIG_INTEGER should be cleared");
        assertFalse(options.isIntegerTypeBoth(), "Previous integer type BOTH should be cleared");
    }

    @Test
    void testIntegerTypeLong_overwritesPreviousBothSetting() {
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBoth() // set to BOTH first
                .integerTypeLong() // then override to LONG
                .build();
        assertTrue(options.isIntegerTypeLong(), "integerTypeLong() must override a previous BOTH setting");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false after overriding with LONG");
        assertFalse(options.isIntegerTypeBoth(), "BOTH must be false after overriding with LONG");
    }

    @Test
    void testIntegerTypeLong_doesNotAffectOtherOptions() {
        ReadOptions options = new ReadOptionsBuilder()
                .maxDepth(10)
                .lruSize(20)
                .integerTypeLong()
                .build();
        assertEquals(10, options.getMaxDepth(), "maxDepth should retain the value set before integerTypeLong()");
        assertEquals(20, options.getLruSize(), "lruSize should retain the value set before integerTypeLong()");
        assertTrue(options.isIntegerTypeLong(), "integer type must be LONG");
    }

    @Test
    void testIntegerTypeLong_preservesCustomOption() {
        ReadOptions options = new ReadOptionsBuilder()
                .addCustomOption("myKey", "myValue")
                .integerTypeLong()
                .build();
        assertEquals("myValue", options.getCustomOption("myKey"), "Custom option added before integerTypeLong() must be preserved");
        assertTrue(options.isIntegerTypeLong(), "integer type must be LONG after adding custom option");
    }

    @Test
    void testIntegerTypeLong_preservesUnknownTypeClass() {
        ReadOptions options = new ReadOptionsBuilder()
                .unknownTypeClass(SomeClass.class)
                .integerTypeLong()
                .build();
        assertEquals(SomeClass.class, options.getUnknownTypeClass(), "unknown type class set before integerTypeLong() must be retained");
        assertTrue(options.isIntegerTypeLong(), "integer type must be LONG");
    }

    @Test
    void testIntegerTypeLong_builderMutableAfterBuild() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .integerTypeBigInteger(); // first configuration
        // First build – should reflect BIG_INTEGER
        ReadOptions first = builder.build();
        assertTrue(first.isIntegerTypeBigInteger(), "First built options must reflect BIG_INTEGER");
        // Change configuration and build again
        ReadOptions second = builder.integerTypeLong().build();
        assertTrue(second.isIntegerTypeLong(), "Second built options must reflect LONG after overriding");
        assertFalse(second.isIntegerTypeBigInteger(), "Second built options must not be BIG_INTEGER after overriding");
        // Ensure the first instance is unchanged
        assertTrue(first.isIntegerTypeBigInteger(), "First built options must remain BIG_INTEGER after builder is mutated");
    }

    @Test
    void testIntegerTypeLong_preservesReturnAsJavaObjectsSetting() {
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJavaObjects() // set return type to Java objects
                .integerTypeLong()
                .build();
        assertTrue(options.isReturningJavaObjects(), "Return type should stay as Java objects after integerTypeLong()");
        assertTrue(options.isIntegerTypeLong(), "integer type must be LONG");
    }

    @ParameterizedTest(name = "{index}: previous={0}")
    @MethodSource("providePreviousIntegerTypeBuilders")
    void testIntegerTypeLong_overwritesVariousPreviousSettings(ReadOptionsBuilder previousBuilder) {
        // Apply integerTypeLong() after a previous integer type configuration
        ReadOptions options = previousBuilder
                .integerTypeLong()
                .build();
        assertTrue(options.isIntegerTypeLong(), "integerTypeLong() must set integer type to LONG regardless of prior setting");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false after overriding with LONG");
        assertFalse(options.isIntegerTypeBoth(), "BOTH must be false after overriding with LONG");
    }
}