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
        Mockito.when(mockField.getType()).thenReturn(String.class);

        // Act – construct the Injector with the mocked Field.
        // The real Injector constructor expects a Field and two additional arguments
        // (target instance and value to inject).  For this test they can be null.
        Injector injector = new Injector(mockField, null, null);

        // Assert – getType() should return the same Class object that the mock Field reports.
        assertEquals("Injector#getType() should return the field's declared type",
                     String.class, injector.getType());
    }
}
