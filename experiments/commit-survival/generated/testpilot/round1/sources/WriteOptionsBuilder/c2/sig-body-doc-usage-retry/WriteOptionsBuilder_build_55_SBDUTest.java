package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.FieldFilter;
import com.cedarsoftware.io.MethodFilter;
import com.cedarsoftware.io.AccessorFactory;
import com.cedarsoftware.io.EnumFieldFilter;
import com.cedarsoftware.io.DefaultMethodFilter;
import com.cedarsoftware.io.GetMethodAccessorFactory;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBDUTest {

    @Test
    public void testBuild() {
        // Build a WriteOptions instance using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // The returned object must not be null
        assertNotNull("WriteOptions should not be null", options);

        // Helper to assert that a collection is unmodifiable
        // (attempting to modify it must throw UnsupportedOperationException)
        Consumer<Runnable> assertUnmodifiable = (action) -> {
            try {
                action.run();
                fail("Expected UnsupportedOperationException");
            } catch (UnsupportedOperationException ignored) {
                // expected – collection is unmodifiable
            }
        };

        // ---- Verify all maps are unmodifiable ----
        assertUnmodifiable.accept(() -> ((Map<String, Set<String>>) options.getIncludedFieldNames())
                .put("dummy", Collections.emptySet()));
        assertUnmodifiable.accept(() -> ((Map<String, Set<String>>) options.getNonStandardGetters())
                .put("dummy", Collections.emptySet()));
        assertUnmodifiable.accept(() -> ((Map<String, String>) options.getAliasTypeNames())
                .put("dummy", "alias"));
        assertUnmodifiable.accept(() -> ((Map<String, Set<String>>) options.getExcludedFieldNames())
                .put("dummy", Collections.emptySet()));
        assertUnmodifiable.accept(() -> ((Map<String, FieldFilter>) options.getFieldFilters())
                .put("dummy", new EnumFieldFilter()));
        assertUnmodifiable.accept(() -> ((Map<String, MethodFilter>) options.getMethodFilters())
                .put("dummy", new DefaultMethodFilter()));
        assertUnmodifiable.accept(() -> ((Map<String, AccessorFactory>) options.getAccessorFactories())
                .put("dummy", new GetMethodAccessorFactory()));
        assertUnmodifiable.accept(() -> ((Map<String, Object>) options.getCustomWrittenClasses())
                .put("dummy", new Object()));
        assertUnmodifiable.accept(() -> ((Map<String, Object>) options.getCustomOptions())
                .put("dummy", new Object()));

        // ---- Verify all sets are unmodifiable ----
        assertUnmodifiable.accept(() -> ((Set<String>) options.getNotCustomWrittenClasses()).add("dummy"));
        assertUnmodifiable.accept(() -> ((Set<String>) options.getNonRefClasses()).add("dummy"));
    }
}
