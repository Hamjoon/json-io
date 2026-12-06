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
 * Test class for {@link ArrayFactory#isObjectFinal()}.
 */
public class ArrayFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Arrange
        ArrayFactory factory = new ArrayFactory();

        // Act
        boolean result = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory should report the object as final (arrays are final in Java)", result);
    }
}
