package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ThrowableFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThrowableFactory_isObjectFinal_2_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: create an instance of the factory under test
        ThrowableFactory factory = new ThrowableFactory();

        // Act: invoke the method under test
        boolean result = factory.isObjectFinal();

        // Assert: the factory should report that the object is NOT final.
        // In json‑io, Throwable objects are not considered final, so the method returns false.
        assertFalse("ThrowableFactory.isObjectFinal() should return false", result);
    }
}
