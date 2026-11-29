package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDUTest {

    @Test
    public void testBuild() {
        // -----------------------------------------------------------------
        // Arrange – create a builder (no special configuration needed for this
        // test; we only verify that the collections exposed by the built
        // ReadOptions instance are immutable).
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // Act – build the immutable ReadOptions instance.
        // -----------------------------------------------------------------
        ReadOptions opts = builder.build();

        // -----------------------------------------------------------------
        // Assert – each collection exposed by ReadOptions must be
        // unmodifiable. Any attempt to mutate them should throw
        // UnsupportedOperationException.
        // -----------------------------------------------------------------
        assertUnsupported(() -> opts.aliasTypeNames.put("newAlias", Integer.class));
        assertUnsupported(() -> opts.coercedTypes.put(Number.class, Integer.class));
        assertUnsupported(() -> opts.notCustomReadClasses.add(Integer.class));
        assertUnsupported(() -> opts.customReaderClasses.put(Integer.class, null));
        assertUnsupported(() -> opts.classFactoryMap.put(Integer.class, null));
        assertUnsupported(() -> opts.nonRefClasses.add(Integer.class));
        assertUnsupported(() -> opts.converterOptions.converterOverrides.put(Integer.class, null));
        assertUnsupported(() -> opts.converterOptions.customOptions.put("newKey", "newVal"));
        assertUnsupported(() -> opts.excludedFieldNames.put(String.class, Collections.singleton("field")));
        assertUnsupported(() -> opts.fieldsNotImported.put(String.class, Collections.singleton("field")));
        assertUnsupported(() -> opts.fieldFilters.add(new EnumFieldFilter()));
        assertUnsupported(() -> opts.injectorFactories.add(null));
        assertUnsupported(() -> opts.customOptions.put("anotherKey", "anotherVal"));
    }

    /**
     * Helper that asserts the supplied runnable throws
     * {@link UnsupportedOperationException}. If no exception is thrown the test fails.
     */
    private void assertUnsupported(Runnable r) {
        try {
            r.run();
            fail("Expected UnsupportedOperationException but none was thrown");
        } catch (UnsupportedOperationException ignored) {
            // expected – collection is immutable
        }
    }
}
