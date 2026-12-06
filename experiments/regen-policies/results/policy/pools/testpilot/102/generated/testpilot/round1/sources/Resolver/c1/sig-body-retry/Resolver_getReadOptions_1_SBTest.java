package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertSame;

/**
 * Fixed test for {@link Resolver#getReadOptions()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code ReadOptions} is abstract – it must be obtained via its builder.</li>
 *   <li>{@code JsonReader} expects an {@code InputStream}, not a {@code String}.</li>
 *   <li>{@code Resolver} is abstract – we create a minimal concrete subclass for the test.</li>
 * </ul>
 */
public class Resolver_getReadOptions_1_SBTest {

    /**
     * Simple concrete Resolver used only for the purpose of this test.
     */
    private static class TestResolver extends Resolver {
        TestResolver(JsonReader reader) {
            super(reader);
        }

        @Override
        public Object resolveReference(Object reference) {
            // No‑op implementation – the test only cares about getReadOptions().
            return reference;
        }
    }

    @Test
    public void testGetReadOptions() {
        // Arrange: build a ReadOptions instance with a non‑default setting
        ReadOptions customOptions = ReadOptions.builder()
                                               .allowNan(true)   // any non‑default option
                                               .build();

        // Create a JsonReader that uses the custom ReadOptions
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)),
                customOptions);

        // Act: construct a concrete Resolver using the JsonReader
        Resolver resolver = new TestResolver(reader);

        // Assert: the Resolver should return the exact ReadOptions instance supplied to JsonReader
        assertSame("Resolver should return the exact ReadOptions instance supplied to JsonReader",
                customOptions, resolver.getReadOptions());
    }
}
