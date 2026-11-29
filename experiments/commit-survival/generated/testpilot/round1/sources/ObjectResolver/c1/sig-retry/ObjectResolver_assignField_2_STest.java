package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_STest {

    @Test
    public void testAssignField() {
        // Arrange
        // Mock the dependencies required by the ObjectResolver constructor
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = mock(ReferenceTracker.class);
        Converter mockConverter = mock(Converter.class);

        // Create the resolver with the mocked dependencies
        ObjectResolver resolver = new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // Mock JsonObject to return a known value when getValue() is called
        JsonObject mockJson = mock(JsonObject.class);
        String expectedValue = "expectedValue";
        when(mockJson.getValue()).thenReturn(expectedValue);

        // Mock Injector to verify that its inject method is called with the correct arguments
        Injector mockInjector = mock(Injector.class);

        // Target object on which the field should be injected
        Object target = new Object();

        // Act
        resolver.assignField(mockJson, mockInjector, target);

        // Assert
        // Verify that injector.inject was called exactly once with the target object and the expected value
        verify(mockInjector, times(1)).inject(target, expectedValue);
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockInjector);
    }
}
