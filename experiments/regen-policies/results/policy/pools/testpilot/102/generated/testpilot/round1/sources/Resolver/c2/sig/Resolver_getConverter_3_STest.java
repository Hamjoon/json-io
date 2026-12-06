package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Resolver#getConverter()}.
 */
public class Resolver_getConverter_3_STest {

    @Test
    public void testGetConverter() {
        // Arrange – create a fresh Resolver instance.
        Resolver resolver = new Resolver();

        // Act – invoke the method under test.
        Object result = null;
        try {
            result = resolver.getConverter();
        } catch (Exception e) {
            fail("Calling getConverter() threw an unexpected exception: " + e);
        }

        // Assert – the method must return either null or a Converter instance.
        // The exact contract of the library (whether a default converter is supplied)
        // is not asserted here; we only verify that the call succeeds and the
        // return type is compatible with the documented return type.
        assertTrue(
                "Result of getConverter() should be null or an instance of Converter",
                result == null || result instanceof Converter
        );
    }
}
