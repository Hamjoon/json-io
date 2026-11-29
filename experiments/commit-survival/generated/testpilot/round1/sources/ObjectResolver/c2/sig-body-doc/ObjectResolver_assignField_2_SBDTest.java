package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 * This test verifies the handling of a {@code null} RHS value when the target
 * field type is a primitive. In that case the {@link Injector#inject(Object, Object)}
 * method must be called with the default primitive value supplied by the
 * {@link ObjectResolver#getConverter()} implementation.
 */
public class ObjectResolver_assignField_2_SBDTest {

    @Test
    public void testAssignField() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a dummy target object that will receive the injected value.
        Object dummyTarget = new Object();

        // Mock JsonObject to return the dummy target.
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(dummyTarget);

        // Mock Injector to describe a primitive int field.
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn(int.class);          // primitive field type
        when(injector.getName()).thenReturn("someIntField");    // name is irrelevant for this test

        // Create a dummy converter that returns the default int value (0) for a null source.
        class DummyConverter {
            public Object convert(Object src, Class<?> type) {
                // In the real library this would return the default value for the primitive.
                return 0;
            }
        }
        DummyConverter dummyConverter = new DummyConverter();

        // Spy the ObjectResolver so we can stub getConverter().
        ObjectResolver resolver = Mockito.spy(new ObjectResolver());
        // Stub getConverter() to return our dummy converter.
        doReturn(dummyConverter).when(resolver).getConverter();

        // ----- Act -----------------------------------------------------------
        // Call assignField with a null RHS value.
        resolver.assignField(jsonObj, injector, null);

        // ----- Assert --------------------------------------------------------
        // Verify that injector.inject was called with the target object and the
        // default primitive value (0) produced by the dummy converter.
        verify(injector, times(1)).inject(dummyTarget, 0);
    }
}
