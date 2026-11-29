package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReadOptionsBuilder#unknownTypeClass(Class)}.
 */
public class ReadOptionsBuilder_unknownTypeClass_31_SBTest {

    @Test
    public void testUnknownTypeClass() {
        // a dummy class to use as the unknown‑type placeholder
        class Dummy {}

        // Build the options, setting the unknown type class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.unknownTypeClass(Dummy.class);
        ReadOptions options = builder.build();

        // Verify that the builder correctly stored the class
        assertNotNull("ReadOptions should not be null", options);
        assertThat("unknownTypeClass should be the class we set",
                options.unknownTypeClass(), Matchers.sameInstance(Dummy.class));
    }
}
