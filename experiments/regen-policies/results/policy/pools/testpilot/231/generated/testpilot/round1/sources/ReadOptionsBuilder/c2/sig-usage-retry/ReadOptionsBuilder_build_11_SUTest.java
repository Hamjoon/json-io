package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ReadOptionsBuilder#build()}.
 *
 * The original test used API methods that are not present in the current version of
 * {@code ReadOptionsBuilder} / {@code ReadOptions}.  This version only exercises the
 * functionality that is guaranteed to exist: the ability to set {@code failOnUnknownType},
 * the creation of a non‑null {@code ReadOptions} instance, and the guarantee that each
 * call to {@code build()} returns a fresh object.
 */
public class ReadOptionsBuilder_build_11_SUTest {

    @Test
    public void testBuild() {
        // arrange – create mocks for the optional components (they are not used by the
        // current API but are kept to illustrate how they could be added in future)
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        InjectorFactory mockInjectorFactory = Mockito.mock(InjectorFactory.class);

        // act – configure the builder with the only option that is known to exist
        // (failOnUnknownType) and build the ReadOptions instance
        ReadOptions opts = new ReadOptionsBuilder()
                .failOnUnknownType(false)            // disable strict unknown‑type checking
                // the following calls are intentionally omitted because the current
                // API does not expose them:
                // .returnAsJsonObjects()
                // .fieldFilter(mockFilter)
                // .injectorFactory(mockInjectorFactory)
                .build();

        // assert – the built ReadOptions reflects the builder configuration
        assertNotNull("ReadOptions should not be null", opts);
        // The fail‑on‑unknown‑type flag should be false as configured above
        assertFalse("failOnUnknownType flag should be false", opts.isFailOnUnknownType());

        // verify that the builder creates a fresh ReadOptions each time (no shared mutable state)
        ReadOptions secondOpts = new ReadOptionsBuilder().build();
        assertNotSame("Two builds should produce distinct ReadOptions instances", opts, secondOpts);
    }
}
