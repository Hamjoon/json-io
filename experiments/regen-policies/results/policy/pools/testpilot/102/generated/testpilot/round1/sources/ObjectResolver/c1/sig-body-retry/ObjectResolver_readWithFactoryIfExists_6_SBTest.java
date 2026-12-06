package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ObjectResolver_readWithFactoryIfExists_6_SBTest {

    /**
     * Subclass that makes the protected {@code readWithFactoryIfExists} method visible for testing.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        TestableObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        public Object callReadWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the collaborators that the resolver will use.
        ReadOptions   mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockRefTracker = Mockito.mock(ReferenceTracker.class);
        Converter     mockConverter   = Mockito.mock(Converter.class);

        // Create a spy of the testable resolver so we can stub its public helpers.
        TestableObjectResolver resolver = Mockito.spy(
                new TestableObjectResolver(mockReadOptions, mockRefTracker, mockConverter));

        // Stub the resolver to return our mocks (even though they were passed to the ctor,
        // this makes the test robust if the implementation changes).
        Mockito.doReturn(mockReadOptions).when(resolver).getReadOptions();
        Mockito.doReturn(mockConverter).when(resolver).getConverter();

        // The inferred type is Integer.class.
        Type inferredType = Integer.class;

        // The resolver should *not* skip this type because it is not excluded from custom readers.
        Mockito.when(mockReadOptions.isNotCustomReaderClass(Mockito.any(Class.class))).thenReturn(false);

        // No custom class factory or custom reader should be used for this test.
        Mockito.when(mockReadOptions.getClassFactory(Mockito.any(Class.class))).thenReturn(null);
        Mockito.when(mockReadOptions.getCustomReader(Mockito.any(Class.class))).thenReturn(null);

        // Simulate that the converter can handle simple conversion from String to Integer.
        Mockito.when(mockConverter.isSimpleTypeConversionSupported(String.class, Integer.class)).thenReturn(true);
        Mockito.when(mockConverter.convert("123", Integer.class)).thenReturn(123);

        // Act ----------------------------------------------------------------
        Object result = resolver.callReadWithFactoryIfExists("123", inferredType);

        // Assert -------------------------------------------------------------
        // The result should be the Integer value produced by the mocked converter.
        assertThat(result, is(instanceOf(Integer.class)));
        assertEquals(123, result);

        // Verify that the converter was consulted exactly as expected.
        Mockito.verify(mockConverter).isSimpleTypeConversionSupported(String.class, Integer.class);
        Mockito.verify(mockConverter).convert("123", Integer.class);
        // No custom factory or reader should have been invoked.
        Mockito.verify(mockReadOptions, Mockito.never()).getClassFactory(Mockito.any(Class.class));
        Mockito.verify(mockReadOptions, Mockito.never()).getCustomReader(Mockito.any(Class.class));
    }
}
