package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 * This test verifies that a null RHS value is injected as {@code null}
 * when the field type is a non‑primitive (e.g., {@link String}).
 */
public class ObjectResolver_assignField_2_SBTest {

    @Test
    public void testAssignField() {
        // ----- Arrange -------------------------------------------------------
        // Target object that will receive the injected value.
        Object target = new Object();

        // JsonObject that wraps the target.
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);

        // Mock Injector – we only need getGenericType() and inject(...).
        Injector injector = mock(Injector.class);
        // The field we are assigning to is of type String (non‑primitive).
        Type fieldType = String.class;
        when(injector.getGenericType()).thenReturn(fieldType);
        // Name is not used in this branch but provide a dummy value to avoid NPE.
        when(injector.getName()).thenReturn("dummyField");

        // Mock the collaborators required by ObjectResolver's constructor.
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // ObjectResolver under test – use the mocked collaborators.
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // ----- Act -----------------------------------------------------------
        // RHS is null, which should cause the injector to receive a null value.
        resolver.assignField(jsonObj, injector, null);

        // ----- Assert --------------------------------------------------------
        // Verify that injector.inject was called exactly once with the target and null.
        verify(injector, times(1)).inject(target, null);
        // No other interactions should have occurred.
        verifyNoMoreInteractions(injector);
    }
}
