package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.ReadOptions;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() {
        // Create a fresh Resolver – it should provide a non‑null default ReadOptions instance.
        Resolver resolver = new Resolver();
        ReadOptions defaultOptions = resolver.getReadOptions();
        assertNotNull("Default ReadOptions should not be null", defaultOptions);

        // Build a custom ReadOptions with a custom MissingFieldHandler.
        MissingFieldHandler customHandler = (obj, fieldName) -> {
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
                Matchers.sameInstance(customHandler));
    }
}
