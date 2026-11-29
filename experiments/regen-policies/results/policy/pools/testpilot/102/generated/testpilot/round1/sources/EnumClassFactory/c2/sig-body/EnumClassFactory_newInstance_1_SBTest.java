package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class EnumClassFactory_newInstance_1_SBTest {

    // Simple enum used for testing
    private enum TestEnum {
        RED, BLUE
    }

    @Test
    public void testNewInstance() {
        // Arrange
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        // The JsonObject will supply a String value that matches an enum constant name
        Mockito.when(jsonObject.getValue()).thenReturn("RED");
        // setFinishedTarget should simply return the supplied target object
        Mockito.when(jsonObject.setFinishedTarget(Mockito.any(), Mockito.anyBoolean()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        Resolver resolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(TestEnum.class, jsonObject, resolver);

        // Assert
        assertTrue("Result should be an instance of TestEnum", result instanceof TestEnum);
        assertEquals("Enum constant should be RED", TestEnum.RED, result);
    }
}
