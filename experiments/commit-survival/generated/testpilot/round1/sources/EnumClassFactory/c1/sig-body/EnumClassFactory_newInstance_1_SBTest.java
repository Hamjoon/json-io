package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Optional;

/**
 * Tests for {@link EnumClassFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EnumClassFactory_newInstance_1_SBTest {

    // Simple enum used for the tests
    private enum TestEnum { RED, BLUE }

    @Test
    public void testNewInstance() {
        EnumClassFactory factory = new EnumClassFactory();

        // -------------------------------------------------
        // 1) Successful creation from a String value in the JsonObject
        // -------------------------------------------------
        JsonObject valueObj = Mockito.mock(JsonObject.class);
        // Simulate a JsonObject that holds the enum name as its value
        Mockito.when(valueObj.getValue()).thenReturn("RED");
        // setFinishedTarget should simply return the enum instance that is passed to it
        Mockito.when(valueObj.setFinishedTarget(Mockito.any(), Mockito.anyBoolean()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        Object result = factory.newInstance(TestEnum.class, valueObj, Mockito.mock(Resolver.class));
        assertTrue("Result should be an instance of TestEnum", result instanceof TestEnum);
        assertEquals("Enum value should be RED", TestEnum.RED, result);

        // -------------------------------------------------
        // 2) Failure when the target class is not an enum
        // -------------------------------------------------
        JsonObject dummyObj = Mockito.mock(JsonObject.class);
        // The JsonObject content does not matter because the factory will reject the class before using it
        try {
            factory.newInstance(String.class, dummyObj, Mockito.mock(Resolver.class));
            fail("Expected JsonIoException because String.class is not an enum");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to load enum"));
        }

        // -------------------------------------------------
        // 3) Failure when the JsonObject does not contain a usable enum name or value
        // -------------------------------------------------
        JsonObject emptyObj = Mockito.mock(JsonObject.class);
        // getValue returns null, simulating missing data
        Mockito.when(emptyObj.getValue()).thenReturn(null);
        // setFinishedTarget should never be called in this path, but we stub it just in case
        Mockito.when(emptyObj.setFinishedTarget(Mockito.any(), Mockito.anyBoolean()))
               .thenReturn(null);

        try {
            factory.newInstance(TestEnum.class, emptyObj, Mockito.mock(Resolver.class));
            fail("Expected JsonIoException because no enum name/value is present");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to instantiate enum"));
        }
    }
}
