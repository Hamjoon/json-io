package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a ReadOptions instance and a Resolver that uses it
        ReadOptions expected = new JsonReader.ReadOptions();
        Resolver resolver = new Resolver(expected);

        // Act: retrieve the ReadOptions from the resolver
        ReadOptions actual = resolver.getReadOptions();

        // Assert: the returned instance should be the same one supplied to the constructor
        assertSame("Resolver should return the same ReadOptions instance it was constructed with",
                expected, actual);
    }
}
