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

    // Simple enum used for the test
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testNewInstance() {
        // Arrange ------------------------------------------------------------
        // Create a spy of EnumClassFactory so we can stub the protected getEnumName method
        EnumClassFactory factory = Mockito.spy(new EnumClassFactory());

        // Force getEnumName to return a non‑null name, causing the first branch to be taken
        Mockito.doReturn("ONE").when(factory).getEnumName(Mockito.any(JsonObject.class));

        // Mock JsonObject – we only need setFinishedTarget; it should simply return the
        // object that the factory passes to it.
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObject.setFinishedTarget(Mockito.any(), Mockito.eq(false)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act ----------------------------------------------------------------
        Object result = factory.newInstance(SampleEnum.class, jsonObject, Mockito.mock(Resolver.class));

        // Assert -------------------------------------------------------------
        // The result should be the enum constant SampleEnum.ONE
        assertEquals(SampleEnum.ONE, result);

        // Verify that setFinishedTarget was called exactly once with the correct flag
        Mockito.verify(jsonObject, Mockito.times(1))
               .setFinishedTarget(SampleEnum.ONE, false);
    }
}
