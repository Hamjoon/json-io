package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.ArrayList;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_createInstanceUsingClassFactory_Test {

    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    @Mock
    private JsonReader.ClassFactory mockClassFactory;

    @Mock
    private JsonObject mockJsonObject;

    /**
     * Concrete Resolver used for the tests.
     */
    private Resolver resolverUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete Resolver. All abstract methods are implemented as no‑ops.
        resolverUnderTest = new Resolver(mockReadOptions, mockReferenceTracker, mockConverter) {

            @Override
            protected void cleanup() {
            }

            @Override
            Object createInstance(JsonObject jsonObj) {
                return null;
            }

            @Override
            protected Object readWithFactoryIfExists(final Object o, final java.lang.reflect.Type compType) {
                return null;
            }

            @Override
            protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
                return null;
            }

            @Override
            protected void setArrayElement(Object array, int index, Object element) {
            }

            @Override
            public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
                return null;
            }

            @Override
            protected void traverseArray(JsonObject jsonObj) {
            }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {
            }

            @Override
            public void traverseFields(final JsonObject jsonObj) {
            }

            @Override
            public <T> T traverseJsonObject(JsonObject root) {
                return null;
            }

            @Override
            protected void traverseMap(JsonObject jsonObj) {
            }

            @Override
            protected void traverseObject(JsonObject jsonObj) {
            }

            @Override
            protected void traverseSpecificType(JsonObject jsonObj) {
            }

            @Override
            public boolean valueToTarget(JsonObject jsonObject) {
                return false;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockReadOptions, mockReferenceTracker, mockConverter, mockClassFactory, mockJsonObject);
    }

    private static Stream<Arguments> nullInstanceProvider() {
        return Stream.of(Arguments.of(java.util.ArrayList.class, false, "setTarget"), Arguments.of(java.util.HashMap.class, true, "setFinishedTarget"));
    }

    @Test
    void whenNoClassFactory_returnNoFactorySentinel()throws Exception {
        // Arrange
        Class<?> targetClass = String.class;
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(null);
        // Act
        Object result = resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject);
        // Assert
        Field f = Resolver.class.getDeclaredField("NO_FACTORY");
        f.setAccessible(true);
        Object sentinel = f.get(null);
        assertEquals(sentinel, result, "When no ClassFactory is registered the method must return the NO_FACTORY sentinel.");
        // Verify that no interaction with JsonObject occurs.
        verifyNoInteractions(mockJsonObject);
    }

    @Test
    void whenFactoryCreatesInstance_andIsObjectFinalFalse_useSetTarget() {
        // Arrange
        Class<?> targetClass = Integer.class;
        Object factoryCreated = Integer.valueOf(42);
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.isObjectFinal()).thenReturn(false);
        when(mockClassFactory.newInstance(targetClass, mockJsonObject, resolverUnderTest)).thenReturn(factoryCreated);
        when(mockJsonObject.setTarget(factoryCreated)).thenReturn(factoryCreated);
        // Act
        Object result = resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject);
        // Assert
        assertSame(factoryCreated, result, "When the factory is not final the returned object should be the one set via setTarget.");
        verify(mockJsonObject, times(1)).setTarget(factoryCreated);
        verify(mockJsonObject, never()).setFinishedTarget(any(), anyBoolean());
    }

    @Test
    void whenFactoryCreatesInstance_andIsObjectFinalTrue_useSetFinishedTarget() {
        // Arrange
        Class<?> targetClass = Double.class;
        Object factoryCreated = Double.valueOf(3.14);
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.isObjectFinal()).thenReturn(true);
        when(mockClassFactory.newInstance(targetClass, mockJsonObject, resolverUnderTest)).thenReturn(factoryCreated);
        when(mockJsonObject.setFinishedTarget(factoryCreated, true)).thenReturn(factoryCreated);
        // Act
        Object result = resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject);
        // Assert
        assertSame(factoryCreated, result, "When the factory reports the object as final the returned object should be the one set via setFinishedTarget.");
        verify(mockJsonObject, times(1)).setFinishedTarget(factoryCreated, true);
        verify(mockJsonObject, never()).setTarget(any());
    }

    @Test
    void whenFactoryCreatesNull_andIsObjectFinalFalse_setTargetReturnsNull() {
        // Arrange
        Class<?> targetClass = ArrayList.class;
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.isObjectFinal()).thenReturn(false);
        when(mockClassFactory.newInstance(targetClass, mockJsonObject, resolverUnderTest)).thenReturn(null);
        when(mockJsonObject.setTarget(null)).thenReturn(null);
        // Act
        Object result = resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject);
        // Assert
        assertNull(result, "When the factory returns null and isObjectFinal is false the method should return null.");
        verify(mockJsonObject).setTarget(null);
        verify(mockJsonObject, never()).setFinishedTarget(any(), anyBoolean());
    }

    @Test
    void whenFactoryCreatesNull_andIsObjectFinalTrue_setFinishedTargetReturnsNull() {
        // Arrange
        Class<?> targetClass = java.util.TreeMap.class;
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.isObjectFinal()).thenReturn(true);
        when(mockClassFactory.newInstance(targetClass, mockJsonObject, resolverUnderTest)).thenReturn(null);
        when(mockJsonObject.setFinishedTarget(null, true)).thenReturn(null);
        // Act
        Object result = resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject);
        // Assert
        assertNull(result, "When the factory returns null and isObjectFinal is true the method should return null.");
        verify(mockJsonObject).setFinishedTarget(null, true);
        verify(mockJsonObject, never()).setTarget(any());
    }

    @Test
    void whenFactoryThrowsException_propagatesRuntimeException() {
        // Arrange
        Class<?> targetClass = java.util.HashSet.class;
        RuntimeException factoryEx = new RuntimeException("factory error");
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.newInstance(targetClass, mockJsonObject, resolverUnderTest)).thenThrow(factoryEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject));
        assertSame(factoryEx, thrown, "Exception from factory must propagate unchanged.");
        verifyNoInteractions(mockJsonObject);
    }

    @Test
    void whenJsonObjectSetTargetThrowsException_propagatesRuntimeException() {
        // Arrange
        Class<?> targetClass = java.util.ArrayDeque.class;
        Object factoryCreated = new java.util.ArrayDeque<>();
        RuntimeException jsonEx = new RuntimeException("jsonObj error");
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.isObjectFinal()).thenReturn(false);
        when(mockClassFactory.newInstance(targetClass, mockJsonObject, resolverUnderTest)).thenReturn(factoryCreated);
        when(mockJsonObject.setTarget(factoryCreated)).thenThrow(jsonEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject));
        assertSame(jsonEx, thrown, "Exception from JsonObject.setTarget must propagate unchanged.");
    }

    @Test
    void whenJsonObjectSetFinishedTargetThrowsException_propagatesRuntimeException() {
        // Arrange
        Class<?> targetClass = java.util.concurrent.ConcurrentHashMap.class;
        Object factoryCreated = new java.util.concurrent.ConcurrentHashMap<>();
        RuntimeException jsonEx = new RuntimeException("finished error");
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.isObjectFinal()).thenReturn(true);
        when(mockClassFactory.newInstance(targetClass, mockJsonObject, resolverUnderTest)).thenReturn(factoryCreated);
        when(mockJsonObject.setFinishedTarget(factoryCreated, true)).thenThrow(jsonEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject));
        assertSame(jsonEx, thrown, "Exception from JsonObject.setFinishedTarget must propagate unchanged.");
    }

    @Test
    void whenIsObjectFinalThrowsException_propagatesRuntimeException() {
        // Arrange
        Class<?> targetClass = java.util.LinkedHashMap.class;
        Object factoryCreated = new java.util.LinkedHashMap<>();
        RuntimeException finalEx = new RuntimeException("final error");
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.newInstance(targetClass, mockJsonObject, resolverUnderTest)).thenReturn(factoryCreated);
        when(mockClassFactory.isObjectFinal()).thenThrow(finalEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject));
        assertSame(finalEx, thrown, "Exception from isObjectFinal must propagate unchanged.");
        verify(mockJsonObject, never()).setFinishedTarget(any(), anyBoolean());
        verify(mockJsonObject, never()).setTarget(any());
    }

    @Test
    void whenReadOptionsLookupThrowsException_propagatesRuntimeException() {
        // Arrange
        Class<?> targetClass = java.util.TreeSet.class;
        RuntimeException lookupEx = new RuntimeException("lookup error");
        when(mockReadOptions.getClassFactory(targetClass)).thenThrow(lookupEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject));
        assertSame(lookupEx, thrown, "Exception from ReadOptions.getClassFactory must propagate unchanged.");
        verifyNoInteractions(mockClassFactory, mockJsonObject);
    }

    @Test
    void whenReadOptionsIsNull_throwsNullPointerException() throws Exception {
        // Arrange: set the private readOptions field to null via reflection
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolverUnderTest, null);
        Class<?> targetClass = Integer.class;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> resolverUnderTest.createInstanceUsingClassFactory(targetClass, mockJsonObject), "Calling with a null readOptions should result in NPE.");
    }

    @Test
    void whenJsonObjectIsNull_throwsNullPointerException() {
        // Arrange
        Class<?> targetClass = java.util.HashSet.class;
        when(mockReadOptions.getClassFactory(targetClass)).thenReturn(mockClassFactory);
        when(mockClassFactory.isObjectFinal()).thenReturn(false);
        when(mockClassFactory.newInstance(targetClass, null, resolverUnderTest)).thenReturn(new java.util.HashSet<>());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> resolverUnderTest.createInstanceUsingClassFactory(targetClass, null), "Passing a null JsonObject should result in NPE when the resolver tries to use it.");
    }

    @ParameterizedTest(name = "[{index}] class={0}, final={1}")
    @MethodSource("nullInstanceProvider")
    void whenFactoryReturnsNull_andFinalFlagHandled_correctMethodInvoked(Class<?> clazz, boolean isFinal, String expectedMethod) {
        // Arrange
        when(mockReadOptions.getClassFactory(clazz)).thenReturn(mockClassFactory);
        when(mockClassFactory.isObjectFinal()).thenReturn(isFinal);
        when(mockClassFactory.newInstance(clazz, mockJsonObject, resolverUnderTest)).thenReturn(null);
        if (isFinal) {
            when(mockJsonObject.setFinishedTarget(null, true)).thenReturn(null);
        } else {
            when(mockJsonObject.setTarget(null)).thenReturn(null);
        }
        // Act
        Object result = resolverUnderTest.createInstanceUsingClassFactory(clazz, mockJsonObject);
        // Assert
        assertNull(result, "Result should be null when factory returns null.");
        if (isFinal) {
            verify(mockJsonObject).setFinishedTarget(null, true);
            verify(mockJsonObject, never()).setTarget(any());
        } else {
            verify(mockJsonObject).setTarget(null);
            verify(mockJsonObject, never()).setFinishedTarget(any(), anyBoolean());
        }
    }
}