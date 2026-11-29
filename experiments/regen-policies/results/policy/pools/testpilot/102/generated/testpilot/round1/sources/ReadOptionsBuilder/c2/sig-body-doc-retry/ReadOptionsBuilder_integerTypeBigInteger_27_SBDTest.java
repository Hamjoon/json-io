package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link ReadOptionsBuilder#integerTypeBigInteger()}.
 */
public class ReadOptionsBuilder_integerTypeBigInteger_27_SBDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values
        builder.integerTypeBigInteger();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the integer type option should be set to BOTH (i.e., BigInteger and Long)
        assertThat("integerType should be set to BOTH after calling integerTypeBigInteger()",
                options.getIntegerType(), is(ReadOptions.Integers.BOTH));
    }
}
