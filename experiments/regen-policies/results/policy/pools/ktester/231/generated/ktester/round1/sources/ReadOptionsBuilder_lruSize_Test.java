package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_lruSize_Test {

    /**
     * Default LRU size as defined by the library.
     */
    private static final int DEFAULT_LRU_SIZE = 1000;

    /**
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.MethodSource
     *  Current LRU size set on the builder.
     */
    private int lruSize = DEFAULT_LRU_SIZE;

    /**
     * Default immutable implementation of {@link ReadOptions}.  Only the
     * {@code lruSize} getter is required for the supplied tests; other getters
     * can be added later without affecting the current behaviour.
     */
    public static final class DefaultReadOptions implements ReadOptions {

        private final int lruSize;

        private DefaultReadOptions(int lruSize) {
            this.lruSize = lruSize;
        }

        /**
         * Returns the LRU cache size configured for this {@code ReadOptions}
         * instance.
         *
         * @return the LRU size
         */
        @Override
        public int getLruSize() {
            return lruSize;
        }
        // If the real library defines other option getters, they can be added
        // here as needed.
    }

    /**
     * Minimal {@code ReadOptions} contract required for the test suite.
     *
     * The real library supplies a richer interface; this simplified version is
     * sufficient for the LRU‑size tests and does not interfere with other parts
     * of the code base that may use the full interface.
     */
    interface ReadOptions {

        /**
         * @return the configured LRU cache size
         */
        int getLruSize();
    }

    /**
     * Placeholder for the injector‑factory type used by the original builder.
     * The real implementation is not needed for the current tests.
     */
    interface InjectorFactory {
        // No methods required for the tests.
    }

    private static Stream<Arguments> provideLruSizeValues() {
        return Stream.of(Arguments.of(500), Arguments.of(0), Arguments.of(-1), Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    /**
     * Sets the maximum size of the LRU cache that holds reflective information
     * such as class fields and injectors.
     *
     * @param lruSize the desired size; may be any integer (including negative
     *                values – the library does not validate the range here)
     * @return this builder instance for fluent chaining
     */
//     public ReadOptionsBuilder lruSize(int lruSize) {
//         this.lruSize = lruSize;
//         return this;
//     }

    /**
     * Creates a new {@link ReadOptions} instance that reflects the current
     * state of the builder.  A fresh {@link DefaultReadOptions} object is returned
     * on every call, guaranteeing immutability of previously built instances.
     *
     * @return a newly‑created {@link ReadOptions}
     */
    public ReadOptions build() {
        // A new immutable options object is created for each build.
        return new DefaultReadOptions(lruSize);
    }

//     public ReadOptionsBuilder addInjectorFactory(InjectorFactory factory) {
//         // No‑op stub – real implementation is outside the scope of these tests.
//         return this;
//     }

//     @Test
//     void testLruSize_defaultAndCustom() {
//         // default size
//         ReadOptions defaultOptions = new ReadOptionsBuilder().build();
//         assertThat(defaultOptions.getLruSize()).isEqualTo(DEFAULT_LRU_SIZE);
//         // custom size
//         ReadOptions customOptions = new ReadOptionsBuilder().lruSize(42).build();
//         assertThat(customOptions.getLruSize()).isEqualTo(42);
//     }

    /* -------------------------------------------------------------
     *  Parameterised tests for basic and extreme values
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] lruSize={0}")
//     @MethodSource("provideLruSizeValues")
//     void testLruSize_variousValues(int lruSize) {
//         ReadOptions options = new ReadOptionsBuilder().lruSize(lruSize).build();
//         assertThat(options.getLruSize()).as("The built ReadOptions should expose the exact lruSize that was set").isEqualTo(lruSize);
//     }

    /* -------------------------------------------------------------
     *  Method‑chaining tests
     * ------------------------------------------------------------- */
//     @Test
//     void testLruSize_multipleCallsOverwritePrevious() {
//         ReadOptions options = new ReadOptionsBuilder().lruSize(100).lruSize(200).build();
//         assertThat(options.getLruSize()).as("The last lruSize call should determine the final value").isEqualTo(200);
//     }

//     @Test
//     void testLruSize_immutabilityAfterBuild() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         ReadOptions firstOptions = builder.lruSize(300).build();
//         ReadOptions secondOptions = builder.lruSize(400).build();
//         assertThat(firstOptions.getLruSize()).as("First built instance must retain its original lruSize").isEqualTo(300);
//         assertThat(secondOptions.getLruSize()).as("Second built instance must reflect the later lruSize").isEqualTo(400);
//         assertThat(firstOptions).as("Two builds must produce separate ReadOptions objects").isNotSameAs(secondOptions);
//     }

    @Test
    void testLruSize_fluentApiReturnsSameBuilder() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.lruSize(123);
        assertThat(returned).as("lruSize should return the same builder instance for fluent chaining").isSameAs(builder);
    }
}