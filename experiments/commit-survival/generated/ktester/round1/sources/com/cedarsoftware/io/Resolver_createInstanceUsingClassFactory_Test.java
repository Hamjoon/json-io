package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_createInstanceUsingClassFactory_Test {

    // ----------------------------------------------------------------------
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferences;

    @Mock
    Converter mockConverter;

    @Mock
    JsonObject mockJsonObject;

    @Mock
    JsonReader.ClassFactory mockFactory;

    /**
     * Instance of the concrete resolver used in every test.
     */
    private Resolver resolver;

    /**
     * The class under test – a minimal concrete subclass of the abstract Resolver.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // ----------------------------------------------------------------------
        // Abstract members – they are not used by the tests for createInstanceUsingClassFactory,
        // so we provide no‑op implementations.
        // ----------------------------------------------------------------------
        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
        }

        @Override
        protected void cleanup() {
        }

        @Override
        Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        Object createJavaFromJson(Object root) {
            return null;
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    /* ----------------------------------------------------------------------
     * Helper placeholder classes to make the test code compile.
     * ---------------------------------------------------------------------- */
    private static class Foo {
    }

    private static class Bar {
    }

    private static class NullTarget {
    }

    private static class Boom {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test.
        resolver = new TestResolver(mockReadOptions, mockReferences, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no leftover interactions affect the next test.
        clearInvocations(mockReadOptions, mockFactory, mockJsonObject);
    }

    @Test
    void whenNoFactoryExists_returnsNoFactoryConstant() {
        Class<?> dummyClass = String.class;
        // readOptions.getClassFactory(dummyClass) → null
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(null);
        Object result = resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject);
        // The private constant is "_︿_ψ_☼".  We assert the exact string value.
        assertEquals("_︿_ψ_☼", result);
        verify(mockReadOptions).getClassFactory(dummyClass);
        verifyNoMoreInteractions(mockReadOptions, mockFactory, mockJsonObject);
    }

    @Test
    void whenFactoryExists_andIsObjectFinal_true_returnsFinishedTarget() {
        Class<?> dummyClass = Integer.class;
        Object createdInstance = new Object();
        // Factory is present and reports that the object is final.
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.isObjectFinal()).thenReturn(true);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(createdInstance);
        // setFinishedTarget should return the value that the resolver finally returns.
        when(mockJsonObject.setFinishedTarget(createdInstance, true)).thenReturn(createdInstance);
        Object result = resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject);
        assertSame(createdInstance, result);
        InOrder inOrder = inOrder(mockReadOptions, mockFactory, mockJsonObject);
        inOrder.verify(mockReadOptions).getClassFactory(dummyClass);
        inOrder.verify(mockFactory).newInstance(dummyClass, mockJsonObject, resolver);
        inOrder.verify(mockFactory).isObjectFinal();
        inOrder.verify(mockJsonObject).setFinishedTarget(createdInstance, true);
        verifyNoMoreInteractions(mockReadOptions, mockFactory, mockJsonObject);
    }

    @Test
    void whenFactoryExists_andIsObjectFinal_false_returnsCreatedInstanceAndSetsTarget() {
        Class<?> dummyClass = Double.class;
        Object createdInstance = new Object();
        // Factory is present but does NOT mark the object as final.
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.isObjectFinal()).thenReturn(false);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(createdInstance);
        // setTarget is a void method – we just verify that it is called.
        doNothing().when(mockJsonObject).setTarget(createdInstance);
        Object result = resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject);
        assertSame(createdInstance, result);
        InOrder inOrder = inOrder(mockReadOptions, mockFactory, mockJsonObject);
        inOrder.verify(mockReadOptions).getClassFactory(dummyClass);
        inOrder.verify(mockFactory).newInstance(dummyClass, mockJsonObject, resolver);
        inOrder.verify(mockFactory).isObjectFinal();
        inOrder.verify(mockJsonObject).setTarget(createdInstance);
        verifyNoMoreInteractions(mockReadOptions, mockFactory, mockJsonObject);
    }

    @Test
    void whenClassParameterIsNull_fallbackToNoFactory() {
        when(mockReadOptions.getClassFactory(null)).thenReturn(null);
        Object result = resolver.createInstanceUsingClassFactory(null, mockJsonObject);
        assertEquals("_︿_ψ_☼", result);
        verify(mockReadOptions).getClassFactory(null);
        verifyNoMoreInteractions(mockReadOptions, mockFactory, mockJsonObject);
    }

    @Test
    void whenFactoryExists_andIsObjectFinal_true_doesNotCallSetTarget() {
        Class<?> dummyClass = Foo.class;
        Object created = new Object();
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(created);
        when(mockFactory.isObjectFinal()).thenReturn(true);
        when(mockJsonObject.setFinishedTarget(created, true)).thenReturn(created);
        resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject);
        verify(mockJsonObject, never()).setTarget(any());
    }

    @Test
    void whenFactoryReturnsNullTarget_andIsObjectFinal_true_returnsSetFinishedTargetResult() {
        Class<?> dummyClass = NullTarget.class;
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(null);
        when(mockFactory.isObjectFinal()).thenReturn(true);
        when(mockJsonObject.setFinishedTarget(null, true)).thenReturn("sentinel");
        Object result = resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject);
        assertEquals("sentinel", result);
        verify(mockJsonObject).setFinishedTarget(null, true);
    }

    @Test
    void whenFactoryIsObjectFinal_true_setFinishedTargetThrows_propagatesException() {
        Class<?> dummyClass = Foo.class;
        RuntimeException boom = new RuntimeException("boom");
        Object created = new Object();
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(created);
        when(mockFactory.isObjectFinal()).thenReturn(true);
        when(mockJsonObject.setFinishedTarget(created, true)).thenThrow(boom);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject));
        assertSame(boom, ex);
    }

    @Test
    void whenFactoryExists_andIsObjectFinal_false_doesNotCallSetFinishedTarget() {
        Class<?> dummyClass = Bar.class;
        Object created = new Object();
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(created);
        when(mockFactory.isObjectFinal()).thenReturn(false);
        doNothing().when(mockJsonObject).setTarget(created);
        resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject);
        verify(mockJsonObject, never()).setFinishedTarget(any(), anyBoolean());
    }

    @Test
    void whenFactoryReturnsNullTarget_andIsObjectFinal_false_returnsNull() {
        Class<?> dummyClass = NullTarget.class;
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(null);
        when(mockFactory.isObjectFinal()).thenReturn(false);
        doNothing().when(mockJsonObject).setTarget(null);
        Object result = resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject);
        assertNull(result);
        verify(mockJsonObject).setTarget(null);
    }

    @Test
    void whenFactoryIsObjectFinal_false_setTargetThrows_propagatesException() {
        Class<?> dummyClass = Bar.class;
        RuntimeException boom = new RuntimeException("boom");
        Object created = new Object();
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(created);
        when(mockFactory.isObjectFinal()).thenReturn(false);
        doThrow(boom).when(mockJsonObject).setTarget(created);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject));
        assertSame(boom, ex);
    }

    /* ----------------------------------------------------------------------
     * 4. Exception propagation from the factory or ReadOptions.
     * ---------------------------------------------------------------------- */
    @Test
    void whenFactoryNewInstanceThrows_propagatesException() {
        Class<?> dummyClass = Boom.class;
        RuntimeException boom = new RuntimeException("boom");
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenThrow(boom);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject));
        assertSame(boom, ex);
    }

    @Test
    void whenFactoryIsObjectFinalThrows_propagatesException() {
        Class<?> dummyClass = Foo.class;
        RuntimeException boom = new RuntimeException("boom");
        Object created = new Object();
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.newInstance(dummyClass, mockJsonObject, resolver)).thenReturn(created);
        when(mockFactory.isObjectFinal()).thenThrow(boom);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject));
        assertSame(boom, ex);
    }

    @Test
    void whenReadOptionsGetClassFactoryThrows_propagatesException() {
        Class<?> dummyClass = Boom.class;
        RuntimeException boom = new RuntimeException("boom");
        when(mockReadOptions.getClassFactory(dummyClass)).thenThrow(boom);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(dummyClass, mockJsonObject));
        assertSame(boom, ex);
    }

    @Test
    void whenReadOptionsIsNull_throwsNullPointerException() {
        // Resolver constructed with a null ReadOptions.
        Resolver resolverWithNullReadOptions = new TestResolver(null, mockReferences, mockConverter);
        Class<?> dummyClass = String.class;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> resolverWithNullReadOptions.createInstanceUsingClassFactory(dummyClass, mockJsonObject));
        // Message is not defined; we only assert the type.
    }

    @Test
    void whenJsonObjectIsNull_throwsNullPointerException() {
        Class<?> dummyClass = Integer.class;
        // readOptions.getClassFactory will be called first; we can return null to avoid later NPE,
        // but the test expects NPE because later the method tries to call methods on jsonObj.
        when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        when(mockFactory.isObjectFinal()).thenReturn(true);
        when(mockFactory.newInstance(eq(dummyClass), isNull(), any())).thenReturn(new Object());
        assertThrows(NullPointerException.class, () -> resolver.createInstanceUsingClassFactory(dummyClass, null));
    }
}
