package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_getType_2_SBTest {

    @Test
    public void testGetType() {
        // Arrange: create an ArrayFactory for a known array type
        Class<?> expected = int[].class;
        ArrayFactory factory = new ArrayFactory(expected);

        // Act: retrieve the type via getType()
        Class<?> actual = factory.getType();

        // Assert: the returned type must be exactly the one supplied to the constructor
        assertSame("ArrayFactory#getType() should return the type supplied at construction",
                expected, actual);
    }
}
