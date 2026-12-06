package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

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
        java.util.function.Consumer<Runnable> assertUnmodifiable = (action) -> {
            try {
                action.run();
                fail("Expected UnsupportedOperationException");
            } catch (UnsupportedOperationException ignored) {
                // expected – collection is unmodifiable
            }
        };

        // ---- Verify all maps are unmodifiable ----
        assertUnmodifiable.accept(() -> ((Map<String, Set<String>>) options.includedFieldNames)
                .put("dummy", Collections.emptySet()));
        assertUnmodifiable.accept(() -> ((Map<String, Set<String>>) options.nonStandardGetters)
                .put("dummy", Collections.emptySet()));
        assertUnmodifiable.accept(() -> ((Map<String, String>) options.aliasTypeNames)
                .put("dummy", "alias"));
        assertUnmodifiable.accept(() -> ((Map<String, Set<String>>) options.excludedFieldNames)
                .put("dummy", Collections.emptySet()));
        assertUnmodifiable.accept(() -> ((Map<String, FieldFilter>) options.fieldFilters)
                .put("dummy", new EnumFieldFilter()));
        assertUnmodifiable.accept(() -> ((Map<String, MethodFilter>) options.methodFilters)
                .put("dummy", new DefaultMethodFilter()));
        assertUnmodifiable.accept(() -> ((Map<String, AccessorFactory>) options.accessorFactories)
                .put("dummy", new GetMethodAccessorFactory()));
        assertUnmodifiable.accept(() -> ((Map<String, Object>) options.customWrittenClasses)
                .put("dummy", new Object()));
        assertUnmodifiable.accept(() -> ((Map<String, Object>) options.customOptions)
                .put("dummy", new Object()));

        // ---- Verify all sets are unmodifiable ----
        assertUnmodifiable.accept(() -> ((Set<String>) options.notCustomWrittenClasses).add("dummy"));
        assertUnmodifiable.accept(() -> ((Set<String>) options.nonRefClasses).add("dummy"));
    }
}
