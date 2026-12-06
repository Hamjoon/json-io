package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.MissingFieldHandler;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_STest {

    /**
     * Minimal concrete {@link Resolver} implementation required for the test.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String className) {
            // Simple implementation that just tries to load the class.
            try {
                return Class.forName(className);
            } catch (ClassNotFoundException e) {
                return null;
            }
        }

        @Override
        public Object resolveObject(Object obj) {
            // No special handling – return the object unchanged.
            return obj;
        }
    }

    @Test
    public void testGetReadOptions() {
        // Create a fresh Resolver – it should provide a non‑null default ReadOptions instance.
        Resolver resolver = new TestResolver();
        ReadOptions defaultOptions = resolver.getReadOptions();
        assertNotNull("Default ReadOptions should not be null", defaultOptions);

        // Build a custom ReadOptions with a custom MissingFieldHandler.
        // The handler signature in the current library version includes the ReadOptions argument.
        MissingFieldHandler customHandler = (obj, fieldName, opts) -> {
            // custom handling – for test we simply ignore.
        };
        ReadOptions customOptions = new ReadOptions();
        customOptions.setMissingFieldHandler(customHandler);

        // Apply the custom options to the resolver.
        resolver.setReadOptions(customOptions);

        // Verify that getReadOptions returns the exact instance we set.
        ReadOptions retrieved = resolver.getReadOptions();
        assertSame("Resolver should return the custom ReadOptions instance", customOptions, retrieved);
        assertThat("MissingFieldHandler should be the custom one",
                retrieved.getMissingFieldHandler(),
                sameInstance(customHandler));
    }
}
