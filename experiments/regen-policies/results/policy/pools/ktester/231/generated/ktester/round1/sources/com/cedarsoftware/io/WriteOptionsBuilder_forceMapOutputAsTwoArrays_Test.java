package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_forceMapOutputAsTwoArrays_Test {

    /**
     * Supplies the two boolean values that need to be tested.
     *
     * @return a stream of arguments containing {@code true} and {@code false}
     */
    private static Stream<Arguments> provideForceMapValues() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    /**
     * Verify that the default value for {@code forceMapOutputAsTwoArrays}
     * is {@code false}.
     */
    @Test
    void defaultForceMapOutputAsTwoArrays_isFalse() {
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertFalse(opts.isForceMapOutputAsTwoArrays(), "By default the option should be false");
    }

    /**
     * Verify that calling {@code forceMapOutputAsTwoArrays(true)} on the builder
     * results in a {@link WriteOptions} where {@code isForceMapOutputAsTwoArrays()}
     * returns {@code true}.
     */
    @Test
    void forceMapOutputAsTwoArrays_true_isApplied() {
        WriteOptions opts = new WriteOptionsBuilder().forceMapOutputAsTwoArrays(true).build();
        assertTrue(opts.isForceMapOutputAsTwoArrays(), "The option should be true after invoking forceMapOutputAsTwoArrays(true)");
    }

    /**
     * Verify that calling {@code forceMapOutputAsTwoArrays(false)} explicitly
     * leaves the option false (same as the default) and that the builder
     * returns itself for method‑chaining.
     */
    @Test
    void forceMapOutputAsTwoArrays_false_isAppliedAndChainingWorks() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(false);
        // Ensure method‑chaining works
        assertSame(builder, returned, "Builder should return itself for chaining");
        WriteOptions opts = builder.build();
        assertFalse(opts.isForceMapOutputAsTwoArrays(), "The option should be false after invoking forceMapOutputAsTwoArrays(false)");
    }

    /**
     * Parameterized test that checks both {@code true} and {@code false}
     * values for {@code forceMapOutputAsTwoArrays}. For each value we assert:
     * <ul>
     *   <li>The builder returns itself (fluent API)</li>
     *   <li>The built {@link WriteOptions} reflects the supplied flag</li>
     * </ul>
     *
     * @param flag the value passed to {@code forceMapOutputAsTwoArrays}
     */
    @ParameterizedTest(name = "forceMapOutputAsTwoArrays({0}) should be applied")
    @MethodSource("provideForceMapValues")
    void forceMapOutputAsTwoArrays_flag_isApplied(boolean flag) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // invoke the method and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(flag);
        // chaining: the same instance must be returned
        assertSame(builder, returned, "forceMapOutputAsTwoArrays should return the same builder for fluent chaining");
        // build the options and verify the flag is stored correctly
        WriteOptions opts = builder.build();
        assertEquals(flag, opts.isForceMapOutputAsTwoArrays(), "Built WriteOptions should reflect the flag passed to forceMapOutputAsTwoArrays");
    }
}
