package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 */
public class ObjectResolver_assignField_2_SBDTest {

    @Test
    public void testAssignField() {
        // -----------------------------------------------------------------
        // Scenario 1: simple non‑null value (String) – should be injected as‑is.
        // -----------------------------------------------------------------
        Object target1 = new Object();                     // dummy target object
        JsonObject jsonObj1 = new JsonObject();            // JSON wrapper for the target
        jsonObj1.setTarget(target1);

        Injector injector1 = mock(Injector.class);
        when(injector1.getGenericType()).thenReturn(String.class); // field type = String
        when(injector1.getName()).thenReturn("someStringField");

        // Create the dependencies required by ObjectResolver's constructor
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Spy the resolver and neutralise the helper methods that are not exercised
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(readOptions, referenceTracker, converter));
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());
        doNothing().when(resolver).push(any());

        // Execute the method under test
        resolver.assignField(jsonObj1, injector1, "hello world");

        // Verify that the injector was asked to inject the exact value
        verify(injector1, times(1)).inject(target1, "hello world");

        // -----------------------------------------------------------------
        // Scenario 2: empty String for a non‑String field (Integer) – should inject null.
        // -----------------------------------------------------------------
        Object target2 = new Object();
        JsonObject jsonObj2 = new JsonObject();
        jsonObj2.setTarget(target2);

        Injector injector2 = mock(Injector.class);
        when(injector2.getGenericType()).thenReturn(Integer.class); // field type = Integer
        when(injector2.getName()).thenReturn("someIntField");

        // Re‑use the same spied resolver (its helper stubs are already in place)
        resolver.assignField(jsonObj2, injector2, "   "); // empty/blank string

        // Verify that a null value was injected because the field type is not String
        verify(injector2, times(1)).inject(target2, null);
    }
}
