package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests that {@link ReadOptionsBuilder#integerTypeBigInteger()} correctly configures the
 * {@link ReadOptions} to use {@link ReadOptions.Integers#BOTH} for integer handling.
 */
public class ReadOptionsBuilder_integerTypeBigInteger_27_SBDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable big‑integer handling and build the options
        ReadOptions options = builder.integerTypeBigInteger().build();

        // Assert: the integer type should be BOTH (i.e., long or BigInteger)
        assertThat(
                "Integer type should be BOTH after calling integerTypeBigInteger()",
                options.getIntegers(),
                is(ReadOptions.Integers.BOTH)
        );
    }
}
