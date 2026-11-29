package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.ReadOptions;
import com.cedarsoftware.io.reflect.ReferenceTracker;
import com.cedarsoftware.io.reflect.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_STest {

    @Test
    public void testAssignField() {
        // Arrange – create a mock JsonObject that pretends to hold a field named "testField"
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getKey()).thenReturn("testField");
        when(jsonObj.getValue()).thenReturn("testValue");

        // Arrange – create a mock Injector that will receive the injection request
        Injector injector = mock(Injector.class);

        // Arrange – the target object that should receive the field value
        Object target = new Object();

        // Arrange – create the ObjectResolver with mocked collaborators
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // Act – invoke the method under test
        resolver.assignField(jsonObj, injector, target);

        // Assert – verify that the injector was asked to inject the correct field/value into the target
        verify(injector, times(1)).inject(eq(target), eq("testField"), eq("testValue"));
        // No other interactions should have occurred
        verifyNoMoreInteractions(injector);
    }
}
