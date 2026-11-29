package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ArrayFactory#isObjectFinal()}.
 */
public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange
        ArrayFactory factory = new ArrayFactory();

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory.isObjectFinal() should return true because array classes are final", result);
        // Alternatively, using Hamcrest:
        // assertThat(result, Matchers.is(true));
    }
}
