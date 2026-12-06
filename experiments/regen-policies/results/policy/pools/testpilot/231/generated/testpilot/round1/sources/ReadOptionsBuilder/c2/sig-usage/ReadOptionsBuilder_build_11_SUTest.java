package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#build()}.
 */
public class ReadOptionsBuilder_build_11_SUTest {

    @Test
    public void testBuild() {
        // arrange – create a mock field filter and a mock injector factory
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        InjectorFactory mockInjectorFactory = Mockito.mock(InjectorFactory.class);

        // act – configure the builder with a few options and build the ReadOptions instance
        ReadOptions opts = new ReadOptionsBuilder()
                .returnAsJsonObjects()               // enable JSON‑object return mode
                .failOnUnknownType(false)            // disable strict unknown‑type checking
                .fieldFilter(mockFilter)             // add our mock field filter
                .injectorFactory(mockInjectorFactory) // use our mock injector factory
                .build();

        // assert – the built ReadOptions reflects the builder configuration
        assertNotNull("ReadOptions should not be null", opts);
        assertTrue("returnAsJsonObjects flag should be true", opts.isReturnAsJsonObjects());
        assertFalse("failOnUnknownType flag should be false", opts.isFailOnUnknownType());

        // the field filter list should contain the mock filter we supplied
        assertThat("fieldFilters should contain the supplied filter",
                opts.getFieldFilters(), hasItem(mockFilter));

        // the injector factory should be exactly the mock we supplied
        assertSame("injectorFactory should be the supplied mock instance",
                mockInjectorFactory, opts.getInjectorFactory());

        // verify that the builder creates a fresh ReadOptions each time (no shared mutable state)
        ReadOptions secondOpts = new ReadOptionsBuilder().build();
        assertNotSame("Two builds should produce distinct ReadOptions instances", opts, secondOpts);
    }
}
