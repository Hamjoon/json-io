package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ReadOptionsBuilder_unknownTypeClass_Test {

    /**
     * Supplies a stream of classes to be used in the parameterized test above.
     */
    static Stream<Class<?>> unknownTypeClassProvider() {
        return Stream.of(String.class, java.util.ArrayList.class, java.util.HashMap.class);
    }

    @Test
    void unknownTypeClass_isSetCorrectly() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> expectedClass = java.util.HashMap.class;
        // Act
        builder.unknownTypeClass(expectedClass);
        ReadOptions options = builder.build();
        // Assert
        assertEquals(expectedClass, options.getUnknownTypeClass(), "The unknown type class should be the one supplied to the builder");
    }

    @Test
    void unknownTypeClass_returnsBuilderForChaining() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act
        ReadOptionsBuilder returned = builder.unknownTypeClass(String.class);
        // Assert
        assertSame(builder, returned, "unknownTypeClass should return the same builder instance to allow method chaining");
    }

    @Test
    void unknownTypeClass_defaultIsNull() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act
        ReadOptions options = builder.build();
        // Assert
        assertNull(options.getUnknownTypeClass(), "When not set, unknown type class should be null");
    }

    /**
     * Ensures that setting the unknown type class does not inadvertently modify any other default options.
     */
    @Test
    void unknownTypeClass_otherDefaultsRemainUnchanged() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.unknownTypeClass(java.util.HashMap.class);
        // Act
        ReadOptions options = builder.build();
        // Assert – verify a representative subset of default options
        assertTrue(options.isFailOnUnknownType(), "failOnUnknownType should remain true by default");
        assertTrue(options.isCloseStream(), "closeStream should remain true by default");
        assertEquals(1000, options.getMaxDepth(), "maxDepth should remain at its default value");
        assertEquals(1000, options.getLruSize(), "lruSize should remain at its default value");
        assertTrue(options.isReturningJavaObjects(), "return type should default to Java objects");
        assertTrue(options.isFloatingPointDouble(), "decimal type should default to DOUBLE");
        assertTrue(options.isIntegerTypeLong(), "integer type should default to LONG");
    }

    /**
     * Verifies that a second call to {@code unknownTypeClass} overwrites the previously set value.
     */
    @Test
    void unknownTypeClass_overwritesPreviousValue() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act – set two different classes sequentially
        builder.unknownTypeClass(Integer.class).unknownTypeClass(Double.class);
        ReadOptions options = builder.build();
        // Assert
        assertEquals(Double.class, options.getUnknownTypeClass(), "The second call to unknownTypeClass should overwrite the first value");
    }
}
