package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#allowNanAndInfinity(boolean)}.
 */
public class WriteOptionsBuilder_allowNanAndInfinity_29_SDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // When the flag is set to true, the built WriteOptions must reflect that.
        WriteOptions optionsTrue = WriteOptionsBuilder.newBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertThat("allowNanAndInfinity should be true when set to true",
                optionsTrue.isAllowNanAndInfinity(), is(true));

        // When the flag is set to false, the built WriteOptions must reflect that.
        WriteOptions optionsFalse = WriteOptionsBuilder.newBuilder()
                .allowNanAndInfinity(false)
                .build();
        assertThat("allowNanAndInfinity should be false when set to false",
                optionsFalse.isAllowNanAndInfinity(), is(false));
    }
}
