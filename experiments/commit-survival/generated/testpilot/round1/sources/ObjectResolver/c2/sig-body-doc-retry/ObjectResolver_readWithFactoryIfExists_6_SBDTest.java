package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_readWithFactoryIfExists_6_SBDTest {

    @Test
    public void testReadWithFactoryIfExists() {
        // ------------------------------------------------------------
        // Arrange – mock the ReadOptions so that it reports the
        // inferred type as “not a custom‑reader class”.  In that case
        // ObjectResolver.readWithFactoryIfExists must return null
        // without touching any of the factory/reader logic.
        // ------------------------------------------------------------
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        when(mockReadOptions.isNotCustomReaderClass(String.class)).thenReturn(true);

        // Mock the other constructor dependencies.
        ReferenceTracker mockReferenceTracker = mock(ReferenceTracker.class);
        Converter mockConverter = mock(Converter.class);

        // Create a spy of ObjectResolver so we can stub the protected
        // getReadOptions() method while still using the real implementation
        // of readWithFactoryIfExists().
        ObjectResolver resolver = spy(new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));

        // Stub the protected accessor.
        doReturn(mockReadOptions).when(resolver).getReadOptions();

        // Any non‑null object works – the method will return before it is
        // examined because of the early‑return condition.
        Object dummyInput = new Object();

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        Object result = resolver.readWithFactoryIfExists(dummyInput, String.class);

        // ------------------------------------------------------------
        // Assert – the method must return null and must not have tried to
        // create an instance via a factory or a custom reader.
        // ------------------------------------------------------------
        assertNull("When the inferred type is marked as not having a custom reader, " +
                   "readWithFactoryIfExists should return null.", result);

        // Verify that the factory/reader paths were never entered.
        verify(resolver, never()).createInstance(any());
        verify(resolver, never()).createInstanceUsingClassFactory(any(), any());
    }
}
