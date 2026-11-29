package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentCoercedType(Class, Class)}.
 */
public class ReadOptionsBuilder_addPermanentCoercedType_3_STest {

    // Simple source and destination types used only for this test
    private static class Source {}
    private static class Destination {}

    @Test
    public void testAddPermanentCoercedType() {
        // Ensure a clean state before the test runs
        MetaUtils.getPermanentCoercedTypes().remove(Source.class);
        assertFalse("Pre‑condition: map must not contain the source class",
                MetaUtils.getPermanentCoercedTypes().containsKey(Source.class));

        // Exercise the method under test
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentCoercedType(Source.class, Destination.class);

        // Verify that the permanent coercion map now contains the expected entry
        assertThat("Permanent coercion map should contain the new mapping",
                MetaUtils.getPermanentCoercedTypes(),
                Matchers.hasEntry(Source.class, Destination.class));

        // Clean up to avoid side‑effects for other tests
        MetaUtils.getPermanentCoercedTypes().remove(Source.class);
    }
}
