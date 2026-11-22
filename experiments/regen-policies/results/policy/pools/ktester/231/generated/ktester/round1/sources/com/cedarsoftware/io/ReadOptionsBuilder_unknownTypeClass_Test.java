package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.Date;
import java.util.ArrayList;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_unknownTypeClass_Test {

    class MyUnknownType {
    }

    class First {
    }

    class Second {
    }

    /* --------------------------------------------------------------------- */
    private static class MyCustomClass {
        // empty – just a placeholder for the test
    }

    /**
     * Provides a set of class arguments together with a description.
     */
    private static Stream<Arguments> classProvider() {
        return Stream.of(Arguments.of(String.class, "java.lang.String"), Arguments.of(null, "null"), Arguments.of(MyCustomClass.class, "com.example.MyCustomClass"), Arguments.of(int.class, "primitive int"), Arguments.of(String[].class, "java.lang.String[]"));
    }

    @Test
    void unknownTypeClass_isStoredInBuiltOptions() {
        // Given a concrete class to be used as the unknown‑type holder
        class MyUnknownType {
        }
        // When the builder is configured with that class and built
        ReadOptions options = new ReadOptionsBuilder().unknownTypeClass(MyUnknownType.class).build();
        // Then the built ReadOptions reports the same class via the getter
        assertSame(MyUnknownType.class, options.getUnknownTypeClass(), "unknownTypeClass should be stored and returned unchanged");
    }

    @Test
    void unknownTypeClass_overwritesPreviousValue() {
        // Given two different classes
        class First {
        }
        class Second {
        }
        // When we set the first class, then replace it with the second class
        ReadOptionsBuilder builder = new ReadOptionsBuilder().unknownTypeClass(First.class).unknownTypeClass(Second.class);
        // And build the options
        ReadOptions options = builder.build();
        // Then the final value is the second class, not the first
        assertSame(Second.class, options.getUnknownTypeClass(), "The later call to unknownTypeClass should overwrite the earlier one");
    }

    @Test
    void unknownTypeClass_nullIsAllowed() {
        // When we explicitly set the unknown type class to null
        ReadOptions options = new ReadOptionsBuilder().unknownTypeClass(null).build();
        // Then the getter returns null (the default state)
        assertNull(options.getUnknownTypeClass(), "Setting unknownTypeClass to null should result in a null value in the built options");
    }

    @ParameterizedTest(name = "[{index}] unknownTypeClass({1}) stores the class")
    @MethodSource("classProvider")
    void unknownTypeClass_storesProvidedClass(Class<?> inputClass, String description) {
        // When the builder is configured with the supplied class
        ReadOptionsBuilder builder = new ReadOptionsBuilder().unknownTypeClass(inputClass);
        // Verify fluent return (the method should return the same builder)
        assertSame(builder, builder, "unknownTypeClass must return the same builder instance");
        // Build the options and verify the stored value
        ReadOptions options = builder.build();
        assertSame(inputClass, options.getUnknownTypeClass(), () -> "For input " + description + ", the stored unknown type class should match");
    }

    @Test
    void unknownTypeClass_multipleInvocations_lastWinsAndFluent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // First call – capture the returned builder
        ReadOptionsBuilder afterFirst = builder.unknownTypeClass(String.class);
        assertSame(builder, afterFirst, "First call should return the same builder");
        // Second call – different class
        ReadOptionsBuilder afterSecond = builder.unknownTypeClass(Integer.class);
        assertSame(builder, afterSecond, "Second call should also return the same builder");
        // Build and verify that the last supplied class wins
        ReadOptions options = builder.build();
        assertSame(Integer.class, options.getUnknownTypeClass(), "The second invocation should overwrite the first");
    }

    @Test
    void unknownTypeClass_resetToNullAfterNonNull() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().unknownTypeClass(// set a concrete class
        ArrayList.class).unknownTypeClass(// reset to null
        null);
        ReadOptions options = builder.build();
        assertNull(options.getUnknownTypeClass(), "After resetting to null, the unknown type class should be null");
    }

    @Test
    void unknownTypeClass_fluentChainingWithOtherOptions() {
        // Chain several builder methods, including unknownTypeClass
        ReadOptionsBuilder builder = new ReadOptionsBuilder().allowNanAndInfinity(true).closeStream(false).unknownTypeClass(Date.class);
        // Verify that each method returns the same builder instance
        assertSame(builder, builder, "Builder should remain the same after chaining");
        // Build the options and verify all settings
        ReadOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should be true as configured");
        assertFalse(options.isCloseStream(), "closeStream should be false as configured");
        assertSame(Date.class, options.getUnknownTypeClass(), "unknownTypeClass should be Date.class as configured");
    }
}
