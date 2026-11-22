package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeBoth_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        builder = null;
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for sequences defined in the JSON spec
     * ------------------------------------------------------------- */
    private static Stream<Arguments> integerSequenceProvider() {
        return Stream.of(
                // sequence: integerTypeLong -> integerTypeBoth
                Arguments.of(
                        (Consumer<ReadOptionsBuilder>) b -> b.integerTypeLong().integerTypeBoth(),
                        (Consumer<ReadOptions>) ro -> {
                            assertTrue(ro.isIntegerTypeBoth());
                            assertFalse(ro.isIntegerTypeLong());
                            assertFalse(ro.isIntegerTypeBigInteger());
                        }
                ),
                // sequence: integerTypeBoth -> integerTypeBigInteger
                Arguments.of(
                        (Consumer<ReadOptionsBuilder>) b -> b.integerTypeBoth().integerTypeBigInteger(),
                        (Consumer<ReadOptions>) ro -> {
                            assertTrue(ro.isIntegerTypeBigInteger());
                            assertFalse(ro.isIntegerTypeBoth());
                            assertFalse(ro.isIntegerTypeLong());
                        }
                ),
                // sequence: integerTypeBoth -> integerTypeBoth (idempotent)
                Arguments.of(
                        (Consumer<ReadOptionsBuilder>) b -> b.integerTypeBoth().integerTypeBoth(),
                        (Consumer<ReadOptions>) ro -> {
                            assertTrue(ro.isIntegerTypeBoth());
                            assertFalse(ro.isIntegerTypeLong());
                            assertFalse(ro.isIntegerTypeBigInteger());
                        }
                )
        );
    }

    @Test
    void integerTypeBoth_setsIntegerTypeToBoth() {
        // given – builder is freshly created in @BeforeEach
        // when
        builder.integerTypeBoth();
        ReadOptions readOptions = builder.build();
        // then
        assertTrue(readOptions.isIntegerTypeBoth(),
                "integerTypeBoth() should configure the integer type to BOTH");
        // Verify that the other mutually‑exclusive integer type flags are false
        assertFalse(readOptions.isIntegerTypeLong(),
                "integer type LONG should not be set when BOTH is selected");
        assertFalse(readOptions.isIntegerTypeBigInteger(),
                "integer type BIG_INTEGER should not be set when BOTH is selected");
    }

    @Test
    void defaultIntegerType_isLong() {
        // given – a fresh builder (handled by @BeforeEach)
        // when
        ReadOptions readOptions = builder.build();
        // then – default is LONG, BOTH and BIG_INTEGER are false
        assertTrue(readOptions.isIntegerTypeLong(), "Default integer type should be LONG");
        assertFalse(readOptions.isIntegerTypeBoth(), "Default integer type should not be BOTH");
        assertFalse(readOptions.isIntegerTypeBigInteger(),
                "Default integer type should not be BIG_INTEGER");
    }

    @Test
    void integerTypeBoth_returnsSameBuilderInstance() {
        ReadOptionsBuilder returned = builder.integerTypeBoth();
        assertSame(builder, returned,
                "integerTypeBoth() must return the same builder instance for fluent API");
    }

    @Test
    void integerTypeBoth_survivesBuildStep() {
        builder.integerTypeBoth();
        ReadOptions ro = builder.build();
        assertTrue(ro.isIntegerTypeBoth(),
                "The BOTH setting must be observable on the built ReadOptions");
    }

    @Test
    void integerTypeLong_then_integerTypeBoth_overwritesToBoth() {
        builder.integerTypeLong().integerTypeBoth();
        ReadOptions ro = builder.build();
        assertTrue(ro.isIntegerTypeBoth(), "Both should win over a previously set LONG");
        assertFalse(ro.isIntegerTypeLong(), "LONG flag must be cleared after BOTH");
    }

    @Test
    void integerTypeBoth_then_integerTypeBigInteger_overwritesToBigInteger() {
        builder.integerTypeBoth().integerTypeBigInteger();
        ReadOptions ro = builder.build();
        assertTrue(ro.isIntegerTypeBigInteger(),
                "BIG_INTEGER should win over a previously set BOTH");
        assertFalse(ro.isIntegerTypeBoth(), "BOTH flag must be cleared after BIG_INTEGER");
    }

    @Test
    void integerTypeBoth_idempotent_whenCalledTwice() {
        // second call should be a no‑op
        builder.integerTypeBoth().integerTypeBoth();
        ReadOptions ro = builder.build();
        assertTrue(ro.isIntegerTypeBoth(),
                "BOTH must remain true after calling integerTypeBoth() twice");
        assertFalse(ro.isIntegerTypeLong(),
                "LONG must stay false after repeated BOTH calls");
        assertFalse(ro.isIntegerTypeBigInteger(),
                "BIG_INTEGER must stay false after repeated BOTH calls");
    }

    @Test
    void mixedSequence_longBothBigBoth_endsWithBoth() {
        // final call
        builder.integerTypeLong()
               .integerTypeBoth()
               .integerTypeBigInteger()
               .integerTypeBoth();
        ReadOptions ro = builder.build();
        assertTrue(ro.isIntegerTypeBoth(),
                "Final BOTH call should dominate the sequence");
        assertFalse(ro.isIntegerTypeLong(),
                "LONG must be cleared after final BOTH");
        assertFalse(ro.isIntegerTypeBigInteger(),
                "BIG_INTEGER must be cleared after final BOTH");
    }

    @Test
    void mixedSequence_bigBothLong_endsWithLong() {
        // final call
        builder.integerTypeBigInteger()
               .integerTypeBoth()
               .integerTypeLong();
        ReadOptions ro = builder.build();
        assertTrue(ro.isIntegerTypeLong(),
                "Final LONG call should dominate the sequence");
        assertFalse(ro.isIntegerTypeBoth(),
                "BOTH must be cleared after final LONG");
        assertFalse(ro.isIntegerTypeBigInteger(),
                "BIG_INTEGER must be cleared after final LONG");
    }

    @Test
    void integerTypeBoth_doesNotAffectOtherOptions() {
        builder.integerTypeBoth();
        ReadOptions ro = builder.build();
        assertFalse(ro.isAllowNanAndInfinity(),
                "allowNanAndInfinity should retain its default false value");
        assertEquals(1000, ro.getMaxDepth(),
                "maxDepth should retain its default value");
        assertEquals(1000, ro.getLruSize(),
                "lruSize should retain its default value");
        assertNull(ro.getCustomOption("anyKey"),
                "No custom options should be present by default");
    }

    @Test
    void fluentChaining_integerTypeBoth_allowNanAndInfinity_maxDepth() {
        // chain calls – each should return the same builder instance
        ReadOptionsBuilder afterBoth = builder.integerTypeBoth();
        ReadOptionsBuilder afterAllow = afterBoth.allowNanAndInfinity(true);
        ReadOptionsBuilder afterDepth = afterAllow.maxDepth(10);
        assertAll(
                () -> assertSame(builder, afterBoth, "integerTypeBoth should return same builder"),
                () -> assertSame(builder, afterAllow, "allowNanAndInfinity should return same builder"),
                () -> assertSame(builder, afterDepth, "maxDepth should return same builder")
        );
        ReadOptions ro = builder.build();
        assertAll(
                () -> assertTrue(ro.isIntegerTypeBoth(), "BOTH flag must be true after chain"),
                () -> assertTrue(ro.isAllowNanAndInfinity(), "allowNanAndInfinity must be true after chain"),
                () -> assertEquals(10, ro.getMaxDepth(), "maxDepth must be 10 after chain")
        );
    }

    @Test
    void integerTypeBoth_persistsAcrossMultipleBuilds() {
        builder.integerTypeBoth();
        ReadOptions ro1 = builder.build();
        // modify an unrelated option after first build
        builder.maxDepth(5);
        ReadOptions ro2 = builder.build();
        assertAll(
                () -> assertTrue(ro1.isIntegerTypeBoth(), "First built ReadOptions must have BOTH"),
                () -> assertTrue(ro2.isIntegerTypeBoth(), "Second built ReadOptions must still have BOTH")
        );
        // ensure the second build reflects the changed maxDepth while keeping BOTH
        assertEquals(5, ro2.getMaxDepth(),
                "Second build should reflect the updated maxDepth");
    }

    @ParameterizedTest(name = "[{index}] integer sequence")
    @MethodSource("integerSequenceProvider")
    void integerSequences_behaveAsExpected(Consumer<ReadOptionsBuilder> builderOps,
                                           Consumer<ReadOptions> assertions) {
        builderOps.accept(builder);
        ReadOptions ro = builder.build();
        assertions.accept(ro);
    }
}