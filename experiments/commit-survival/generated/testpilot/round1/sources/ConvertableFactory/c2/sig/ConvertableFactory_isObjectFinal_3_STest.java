package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ConvertableFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConvertableFactory_isObjectFinal_3_STest {

    @Test
    public void testIsObjectFinal() {
        // Arrange
        ConvertableFactory factory = new ConvertableFactory();

        // Act
        boolean isFinal = factory.isObjectFinal();

        // Assert
        // ConvertableFactory does not consider the objects it creates to be final.
        assertFalse("ConvertableFactory.isObjectFinal() should return false", isFinal);
    }
}
