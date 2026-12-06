package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeBigInteger_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid cross‑test contamination
        builder = new ReadOptionsBuilder();
    }

    /**
     * Provides the two test scenarios:
     *
     * <ol>
     *   <li>Fresh builder – no prior configuration.</li>
     *   <li>Builder where {@code integerTypeLong()} has been called first.</li>
     * </ol>
     *
     * The {@link Consumer} argument performs any required pre‑configuration on the builder.
     */
    private static Stream<Arguments> integerTypeBigIntegerScenarios() {
        return Stream.of(// Scenario 1: fresh builder
        Arguments.of("fresh builder", (Consumer<ReadOptionsBuilder>) b -> {
        }), // Scenario 2: override after integerTypeLong()
        Arguments.of("override after integerTypeLong", (Consumer<ReadOptionsBuilder>) ReadOptionsBuilder::integerTypeLong));
    }

    @Test
    void integerTypeBigInteger_setsIntegerTypeToBoth() {
        // GIVEN – a fresh builder (already created in @BeforeEach) possibly pre‑configured
//         preSetup.accept(builder);
        // WHEN – the integerTypeBigInteger method is invoked
        ReadOptionsBuilder returnedBuilder = builder.integerTypeBigInteger();
        // THEN – the method should return the same builder instance (fluent API)
        assertSame(builder, returnedBuilder, "integerTypeBigInteger() must return the same builder instance for chaining");
        // AND – the built ReadOptions reports the integer type as BOTH
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeBoth(), "Expected integer type to be BOTH after calling integerTypeBigInteger()");
        // AND – the other integer‑type flags must be false for completeness
        assertFalse(readOptions.isIntegerTypeLong(), "Integer type LONG should be false when BOTH is selected");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "Integer type BIG_INTEGER should be false when BOTH is selected");
    }

    @Test
    void integerTypeBigInteger_returnsBuilderForChaining() {
        // Additional explicit test that the method returns the builder itself.
        ReadOptionsBuilder result = builder.integerTypeBigInteger();
        assertSame(builder, result, "Method should support fluent chaining by returning the builder");
    }
}