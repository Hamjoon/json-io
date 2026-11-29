package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EnumClassFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EnumClassFactory_newInstance_1_SBTest {

    private enum Color { RED, GREEN, BLUE }

    @Test
    public void testNewInstance() {
        // Arrange
        EnumClassFactory factory = Mockito.spy(new EnumClassFactory());

        // Force the protected getEnumName(...) to return a non‑null name.
        Mockito.doReturn("RED").when(factory).getEnumName(Mockito.any(JsonObject.class));

        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        // setFinishedTarget should simply return the target it receives.
        Mockito.when(jsonObject.setFinishedTarget(Mockito.any(), Mockito.eq(false)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Object result = factory.newInstance(Color.class, jsonObject, Mockito.mock(Resolver.class));

        // Assert
        assertTrue("Result should be an instance of Color", result instanceof Color);
        assertEquals("Enum constant should be RED", Color.RED, result);
        // Verify that setFinishedTarget was called with the correct flag (false for name branch)
        Mockito.verify(jsonObject, Mockito.times(1))
               .setFinishedTarget(Mockito.eq(Color.RED), Mockito.eq(false));
    }
}
