package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setTrueCharacter_43_STest {

    @Test
    public void testSetTrueCharacter() {
        // Arrange: create a builder and define a custom true character
        Character expected = 'Y';
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the true character and build the ReadOptions instance
        ReadOptions options = builder.setTrueCharacter(expected).build();

        // Assert: the true‑character exposed by the public API matches the value we set.
        // ReadOptions provides a getter for the true character; using it avoids
        // reliance on internal field names that may change between library versions.
        Character actual = options.getTrueCharacter();

        assertEquals("The true character should be the one set via the builder", expected, actual);
    }
}
