package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link ArrayFactory#isObjectFinal()}.
 */
public class ArrayFactory_isObjectFinal_3_SBDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test.
        // ArrayFactory is generic and requires the component type's Class object.
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act: invoke the method under test.
        boolean result = factory.isObjectFinal();

        // Assert: the method should always return true.
        assertTrue("ArrayFactory.isObjectFinal() should return true", result);
        // Additionally verify using Hamcrest for demonstration.
        assertThat("Hamcrest check for true", result, Matchers.is(true));
    }
}
