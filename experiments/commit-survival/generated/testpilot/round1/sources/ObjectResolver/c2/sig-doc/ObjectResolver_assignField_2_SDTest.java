package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 *
 * The test verifies that the {@code Injector} is asked to set the field whose name is
 * supplied by the {@code JsonObject} with the value supplied as the {@code rhs} argument.
 */
public class ObjectResolver_assignField_2_SDTest {

    @Test
    public void testAssignField() {
        // Arrange ------------------------------------------------------------
        // Mock a JsonObject that will return a specific field name.
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getName()).thenReturn("testField");

        // Mock an Injector that will receive the setField call.
        Injector injector = mock(Injector.class);

        // The value that should be assigned to the field.
        String rhs = "expectedValue";

        // Create the ObjectResolver instance under test.
        ObjectResolver resolver = new ObjectResolver();

        // Act ----------------------------------------------------------------
        resolver.assignField(jsonObj, injector, rhs);

        // Assert -------------------------------------------------------------
        // Verify that the injector was asked to set the correct field with the correct value.
        verify(injector, times(1)).setField("testField", rhs);
        // No other interactions should have occurred.
        verifyNoMoreInteractions(injector);
    }
}
