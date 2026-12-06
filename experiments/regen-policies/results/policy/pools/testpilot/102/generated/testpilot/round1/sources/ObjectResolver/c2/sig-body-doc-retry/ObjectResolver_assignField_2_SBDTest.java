package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 * The test verifies that when the RHS is a {@link JsonObject} that already
 * contains a concrete target object (and has no reference id), the resolver
 * injects that target into the parent object via the provided {@link Injector}.
 */
public class ObjectResolver_assignField_2_SBDTest {

    // Simple POJOs used as dummy target objects.
    public static class Parent {
        public Object field;
    }

    public static class Child {
        public String name = "child";
    }

    @Test
    public void testAssignField() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Parent object that will receive the injected value.
        Parent parent = new Parent();

        // JsonObject representing the parent (the object currently being read).
        JsonObject parentJson = new JsonObject();
        parentJson.setTarget(parent);

        // Child object that should be injected into the parent.
        Child child = new Child();

        // JsonObject representing the RHS value (a nested object already materialised).
        JsonObject rhsJson = new JsonObject();
        rhsJson.setTarget(child);          // the concrete object to assign
        // No reference id – we are testing the direct‑assignment path.

        // Mock Injector – we only need getGenericType() for the resolver logic.
        @SuppressWarnings("unchecked")
        Injector injector = mock(Injector.class);
        when(injector.getGenericType()).thenReturn(Child.class);
        // The name is not used in this branch but stub it for completeness.
        when(injector.getName()).thenReturn("field");

        // ----- Mock collaborators required by ObjectResolver's constructor -----
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // ----- Spy the ObjectResolver so we can stub out auxiliary methods -----
        ObjectResolver resolver = spy(new ObjectResolver(readOptions, referenceTracker, converter));

        // readWithFactoryIfExists must return null to force the normal path.
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());

        // getReadOptions().isNonReferenceableClass(...) must return true
        // to avoid a call to push() (the push() method is also stubbed).
        when(readOptions.isNonReferenceableClass(any())).thenReturn(true);
        // (No need to stub getReadOptions() because the resolver already holds the mock.)

        // Stub push() to a no‑op (it should not be called because the class is
        // considered non‑referenceable in this test).
        doNothing().when(resolver).push(any());

        // ----- Act -----------------------------------------------------------
        resolver.assignField(parentJson, injector, rhsJson);

        // ----- Assert --------------------------------------------------------
        // Capture the arguments passed to injector.inject().
        ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor  = ArgumentCaptor.forClass(Object.class);
        verify(injector, times(1)).inject(targetCaptor.capture(), valueCaptor.capture());

        // The injector should have been called with the parent object as the target
        // and the child object as the value to inject.
        assertSame("Injector should receive the original parent as target", parent, targetCaptor.getValue());
        assertSame("Injector should receive the child as the value to inject", child, valueCaptor.getValue());

        // Ensure no unexpected interactions.
        verifyNoMoreInteractions(injector);
        verify(resolver, never()).push(any()); // push should not be invoked
    }
}
