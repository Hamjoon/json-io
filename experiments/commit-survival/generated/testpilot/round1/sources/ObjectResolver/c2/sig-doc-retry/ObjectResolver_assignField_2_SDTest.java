package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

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
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock a JsonObject that will return a specific field name.
        JsonObject jsonObj = mock(JsonObject.class);
        // The actual JsonObject implementation in json‑io exposes the field name via getKey()
        // (there is no getName() method).  Adjust the stub accordingly.
        when(jsonObj.getKey()).thenReturn("testField");

        // Mock the Injector that will receive the setField call.
        Injector injector = mock(Injector.class);

        // The value that should be assigned to the field.
        String rhs = "expectedValue";

        // Mock the collaborators required by the ObjectResolver constructor.
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Create the ObjectResolver instance under test.
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        resolver.assignField(jsonObj, injector, rhs);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Capture the arguments passed to Injector#setField to verify correctness.
        ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<String> nameCaptor   = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor  = ArgumentCaptor.forClass(Object.class);

        verify(injector, times(1)).setField(targetCaptor.capture(),
                                            nameCaptor.capture(),
                                            valueCaptor.capture());

        // The field name must match the one supplied by the JsonObject.
        assertEquals("testField", nameCaptor.getValue());

        // The value passed to the injector must be the rhs argument.
        assertEquals(rhs, valueCaptor.getValue());

        // No other interactions should have occurred on the injector.
        verifyNoMoreInteractions(injector);
    }
}
