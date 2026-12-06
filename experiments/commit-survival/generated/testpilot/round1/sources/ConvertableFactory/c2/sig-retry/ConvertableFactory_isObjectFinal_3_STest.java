package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConvertableFactory_isObjectFinal_3_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange: ConvertableFactory requires a Class argument for the type it will create.
        // Using Object.class is safe because the test only checks the isObjectFinal() behavior.
        ConvertableFactory<Object> factory = new ConvertableFactory<>(Object.class);

        // Act
        boolean isFinal = factory.isObjectFinal();

        // Assert
        // ConvertableFactory does not consider the objects it creates to be final.
        assertFalse("ConvertableFactory.isObjectFinal() should return false", isFinal);
    }
}
