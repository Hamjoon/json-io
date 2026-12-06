package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a Resolver mock that calls real methods.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Act: obtain the ReadOptions from the resolver.
        JsonReader.ReadOptions optionsFirstCall = resolver.getReadOptions();

        // Assert: the returned object is not null and is the same on subsequent calls.
        assertNotNull("ReadOptions should never be null", optionsFirstCall);
        JsonReader.ReadOptions optionsSecondCall = resolver.getReadOptions();
        assertSame("Resolver should return the same ReadOptions instance each time",
                optionsFirstCall, optionsSecondCall);

        // By default the MissingFieldHandler should be null.
        assertNull("Default MissingFieldHandler should be null",
                optionsFirstCall.getMissingFieldHandler());

        // Create a mock MissingFieldHandler and assign it to the options.
        MissingFieldHandler mockHandler = Mockito.mock(MissingFieldHandler.class);
        optionsFirstCall.setMissingFieldHandler(mockHandler);

        // Verify that the resolver now returns the same handler via getReadOptions().
        assertThat("Resolver should expose the assigned MissingFieldHandler",
                resolver.getReadOptions().getMissingFieldHandler(),
                is(sameInstance(mockHandler)));
    }
}
