package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Injector#getType()}.
 */
public class Injector_getType_4_SBTest {

    @Test
    public void testGetType() throws JsonIoException {
        // Arrange – create a mock Field that pretends to be of type String
        Field mockField = Mockito.mock(Field.class);
        // getType() returns a raw Class, so we need to help the compiler with a cast
        Mockito.when(mockField.getType()).thenReturn((Class<?>) String.class);

        // Act – construct the Injector with the mocked Field.
        // The available constructor that fits our needs is:
        //   Injector(Field field, Object target, String name, String value)
        // We can pass null for the non‑essential arguments.
        Injector injector = new Injector(mockField, null, null, null);

        // Assert – getType() should return the same Class object that the mock Field reports.
        assertEquals("Injector#getType() should return the field's declared type",
                     String.class, injector.getType());
    }
}
