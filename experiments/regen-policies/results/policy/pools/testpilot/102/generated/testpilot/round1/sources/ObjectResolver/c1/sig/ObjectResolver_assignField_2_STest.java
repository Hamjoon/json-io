package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_STest {

    @Test
    public void testAssignField() {
        // Arrange – create a mock JsonObject that pretends to hold a field named "testField"
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getName()).thenReturn("testField");
        when(jsonObj.getValue()).thenReturn("testValue");

        // Arrange – create a mock Injector that will receive the injection request
        Injector injector = mock(Injector.class);

        // Arrange – the target object that should receive the field value
        Object target = new Object();

        // Act – invoke the method under test
        ObjectResolver resolver = new ObjectResolver();
        resolver.assignField(jsonObj, injector, target);

        // Assert – verify that the injector was asked to inject the correct field/value into the target
        verify(injector, times(1)).injectField(target, "testField", "testValue");
        // No other interactions should have occurred
        verifyNoMoreInteractions(injector);
    }
}
