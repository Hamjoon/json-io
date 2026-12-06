package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.Options;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create an Options instance and a Resolver that uses it
        Options expected = new JsonReader.Options();
        // Resolver is abstract, so we create an anonymous concrete subclass for testing
        Resolver resolver = new Resolver(expected) { };

        // Act: retrieve the Options from the resolver
        Options actual = resolver.getReadOptions();

        // Assert: the returned instance should be the same one supplied to the constructor
        assertSame("Resolver should return the same Options instance it was constructed with",
                expected, actual);
    }
}
