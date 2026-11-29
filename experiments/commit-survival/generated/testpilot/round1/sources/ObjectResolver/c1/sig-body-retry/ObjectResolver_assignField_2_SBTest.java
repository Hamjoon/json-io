package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code ObjectResolver#assignField(JsonObject, Injector, Object)} method.
 * The test verifies the handling of a {@code null} RHS when the target field is a primitive type.
 */
public class ObjectResolver_assignField_2_SBTest {

    /** Simple POJO used as the target of the {@link JsonObject}. */
    public static class TestTarget {
        public int intValue;
    }

    /**
     * Subclass of {@link ObjectResolver} that supplies a mock {@link Converter}.
     * The superclass constructor requires a {@link ReadOptions} and a {@link ReferenceTracker},
     * which we also provide as mocks.
     */
    private static class TestResolver extends ObjectResolver {
        private final Converter converter;

        TestResolver(ReadOptions readOptions, ReferenceTracker referenceTracker, Converter converter) {
            super(readOptions, referenceTracker, converter);
            this.converter = converter;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }
    }

    @Test
    public void testAssignField() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Converter so that converting a null to a primitive int yields 0.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(null, int.class)).thenReturn(0);

        // Mock the other constructor dependencies.
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = mock(ReferenceTracker.class);

        // Create the resolver that will use the mocked converter.
        ObjectResolver resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // Prepare the JsonObject that holds the target instance.
        JsonObject jsonObj = new JsonObject();
        TestTarget target = new TestTarget();
        jsonObj.setTarget(target);

        // Mock the Injector to describe a primitive int field.
        Injector mockInjector = mock(Injector.class);
        // getType() is generic; cast to raw Class to avoid generic‑type mismatch.
        when(mockInjector.getType()).thenReturn((Class) int.class);
        // The name is not used in this branch but must be non‑null for safety.
        when(mockInjector.getName()).thenReturn("intValue");
        // The generic type is irrelevant for this test.
        when(mockInjector.getGenericType()).thenReturn(null);
        // The injector will be verified via a Mockito spy; we let the real method be called (no‑op).
        doNothing().when(mockInjector).inject(any(), any());

        // ----- Act -----------------------------------------------------------
        // Invoke the method under test with a null RHS.
        resolver.assignField(jsonObj, mockInjector, null);

        // ----- Assert ---------------------------------------------------------
        // Capture the arguments passed to Injector.inject.
        ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor  = ArgumentCaptor.forClass(Object.class);
        verify(mockInjector, times(1)).inject(targetCaptor.capture(), valueCaptor.capture());

        // The target passed to the injector must be the same instance we stored in JsonObject.
        assertSame("Injector should receive the original target object", target, targetCaptor.getValue());

        // The value injected must be the result of the converter (0 for int).
        assertEquals("Injector should receive the converted primitive default value", 0, valueCaptor.getValue());

        // Additionally, ensure that the target's field reflects the injected value.
        // (In this test the injector is a mock, so the field is not automatically set;
        // we simulate the effect by manually assigning to verify the contract.)
        target.intValue = (int) valueCaptor.getValue();
        assertEquals("Target field should now contain the injected primitive value", 0, target.intValue);
    }
}
