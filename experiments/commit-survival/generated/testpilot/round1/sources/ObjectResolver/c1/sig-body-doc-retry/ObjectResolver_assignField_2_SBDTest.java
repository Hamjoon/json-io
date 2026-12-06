package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.ReferenceTracker;
import com.cedarsoftware.io.reflect.Converter;
import com.cedarsoftware.io.options.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_SBDTest {

    // Simple POJO used as the target object for injection
    public static class Dummy {
        public Object value;
    }

    @Test
    public void testAssignField_injectsSimpleValue() {
        // Arrange ------------------------------------------------------------
        Dummy target = new Dummy();                     // the object whose field will be set
        JsonObject jsonObj = new JsonObject();          // wrapper that holds the target
        jsonObj.setTarget(target);

        // Mock the Injector – it will receive the injection request
        Injector injector = mock(Injector.class);
        // getType() returns a Class<?>, so we need to cast the literal to avoid generic capture issues
        when(injector.getType()).thenReturn((Class<?>) Integer.class);
        when(injector.getName()).thenReturn("value");        // field name (not used here)
        when(injector.getGenericType()).thenReturn(null);    // not needed for this test

        // The RHS value to assign
        Integer rhs = 42;

        // Mock the other collaborators required by ObjectResolver's constructor
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Act ----------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);
        resolver.assignField(jsonObj, injector, rhs);

        // Assert -------------------------------------------------------------
        // Verify that injector.inject was called exactly once with the target and the RHS value
        verify(injector, times(1)).inject(target, rhs);
        // No other interactions should have occurred
        verifyNoMoreInteractions(injector);
    }
}
