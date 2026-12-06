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

        // Assert: the factory should report that the object is final.
        // According to json‑io's design, ThrowableFactory treats Throwable objects as final.
        assertTrue("ThrowableFactory.isObjectFinal() should return true", result);
    }
}
