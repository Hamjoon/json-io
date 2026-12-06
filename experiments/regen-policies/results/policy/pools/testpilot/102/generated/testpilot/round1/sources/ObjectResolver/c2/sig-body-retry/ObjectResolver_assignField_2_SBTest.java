package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_SBTest {

    // Simple bean used as the target of the JsonObject.
    public static class MyBean {
        public String objectField;
        public int primitiveField;
    }

    @Test
    public void testAssignField() {
        // Arrange ------------------------------------------------------------
        MyBean bean = new MyBean();
        bean.objectField = "initial";

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);               // jsonObj.getTarget() will return bean

        // Mock an Injector that pretends to inject into the "objectField" of MyBean.
        Injector injector = mock(Injector.class);
        // The generic type of the field we are assigning is String (non‑primitive).
        when(injector.getGenericType()).thenReturn((Type) String.class);
        // The name is not used by the method under test, but we provide a value anyway.
        when(injector.getName()).thenReturn("objectField");

        // Mock the collaborators required by ObjectResolver's constructor.
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class); // default behavior returns null

        // Act ----------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);
        resolver.assignField(jsonObj, injector, null);   // rhs is null

        // Assert -------------------------------------------------------------
        // Capture the arguments passed to injector.inject(...)
        ArgumentCaptor<Object> targetCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor  = ArgumentCaptor.forClass(Object.class);
        verify(injector, times(1)).inject(targetCaptor.capture(), valueCaptor.capture());

        // The injector should have been called with the original bean as target
        assertSame("Injector should receive the original target object", bean, targetCaptor.getValue());
        // Because the field type is non‑primitive, a null RHS should be injected as null.
        assertNull("Injector should receive null for a null RHS on a non‑primitive field", valueCaptor.getValue());

        // No other interactions with the injector should have occurred.
        verifyNoMoreInteractions(injector);
    }
}
