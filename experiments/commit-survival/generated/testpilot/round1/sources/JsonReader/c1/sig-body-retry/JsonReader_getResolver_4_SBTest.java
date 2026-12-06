package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for JsonReader#getResolver().
 *
 * The original test used a constructor that accepted a {@code Reader} and called
 * {@code setResolver()}, but the current JsonReader API expects a {@code ReadOptions}
 * instance that contains the resolver. This version creates a {@code ReadOptions}
 * with the mock resolver and passes it to the {@code JsonReader} constructor.
 */
public class JsonReader_getResolver_4_SBTest {

    @Test
    public void testGetResolver() {
        // Arrange – create a mock Resolver and a JsonReader instance with ReadOptions
        Resolver mockResolver = Mockito.mock(Resolver.class);
        ReadOptions options = new ReadOptions().resolver(mockResolver);
        JsonReader reader = new JsonReader(options);

        // Act – (nothing else to do, the resolver is already set via ReadOptions)

        // Assert – getResolver should return the same instance that was set
        assertThat(reader.getResolver(), Matchers.sameInstance(mockResolver));
    }
}
