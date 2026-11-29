package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link EnumClassFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EnumClassFactory_newInstance_1_SBTest {

    // Simple enum used for the test
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testNewInstance() {
        // Arrange – common objects
        EnumClassFactory realFactory = new EnumClassFactory();
        EnumClassFactory factory = Mockito.spy(realFactory);
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        Resolver resolver = Mockito.mock(Resolver.class);

        // -----------------------------------------------------------------
        // Scenario 1: getEnumName() returns a non‑null name ("ONE")
        // -----------------------------------------------------------------
        Mockito.doReturn("ONE").when(factory).getEnumName(jsonObject);
        // setFinishedTarget should simply return the enum instance it receives
        Mockito.when(jsonObject.setFinishedTarget(Mockito.any(), Mockito.eq(false)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        Object result1 = factory.newInstance(SampleEnum.class, jsonObject, resolver);
        assertEquals(SampleEnum.ONE, result1);

        // -----------------------------------------------------------------
        // Scenario 2: getEnumName() returns null, value is a String ("TWO")
        // -----------------------------------------------------------------
        Mockito.doReturn(null).when(factory).getEnumName(jsonObject);
        Mockito.when(jsonObject.getValue()).thenReturn("TWO");
        Mockito.when(jsonObject.setFinishedTarget(Mockito.any(), Mockito.eq(true)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        Object result2 = factory.newInstance(SampleEnum.class, jsonObject, resolver);
        assertEquals(SampleEnum.TWO, result2);
    }
}
