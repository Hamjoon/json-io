package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
// corrected import
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_createInstanceUsingClassFactory_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    ReadOptions readOptions;

    @Mock
    ReferenceTracker references;

    @Mock
    Converter converter;

    @Mock
    JsonObject jsonObject;

    @Mock
    JsonReader.ClassFactory classFactory;

    /* --------------------------------------------------------------------- */
    Resolver resolver;

    /* --------------------------------------------------------------------- */
    private static class SampleClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract Resolver.
        resolver = new Resolver(readOptions, references, converter) {

            @Override
            protected void cleanup() {
            }

            @Override
            protected Object createInstance(JsonObject jsonObj) {
                // visibility must match the abstract method
                return null;
            }

            @Override
            protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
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

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_NoFactory_ReturnsNoFactoryConstant() {
        // Arrange – readOptions returns null for any class
        when(readOptions.getClassFactory(any())).thenReturn(null);
        // Act
        Object result = resolver.createInstanceUsingClassFactory(String.class, jsonObject);
        // Assert – the private constant NO_FACTORY has the literal value "_︿_ψ_☼"
        assertEquals("_︿_ψ_☼", result);
        // Verify that no interaction with JsonObject occurs
        verifyNoInteractions(jsonObject);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_FactoryCreatesObject_NotFinal() {
        // Arrange
        Object created = new Object();
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(false);
        when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
        when(jsonObject.setTarget(created)).thenReturn("target-set");
        // Act
        Object result = resolver.createInstanceUsingClassFactory(Integer.class, jsonObject);
        // Assert
        assertEquals("target-set", result);
        // Verify the correct calls
        verify(readOptions).getClassFactory(Integer.class);
        verify(classFactory).isObjectFinal();
        verify(classFactory).newInstance(Integer.class, jsonObject, resolver);
        verify(jsonObject).setTarget(created);
        verify(jsonObject, never()).setFinishedTarget(any(), anyBoolean());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_FactoryCreatesObject_Final() {
        // Arrange
        Object created = new Object();
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(true);
        when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
        when(jsonObject.setFinishedTarget(created, true)).thenReturn("finished-target-set");
        // Act
        Object result = resolver.createInstanceUsingClassFactory(Double.class, jsonObject);
        // Assert
        assertEquals("finished-target-set", result);
        // Verify the correct calls
        verify(readOptions).getClassFactory(Double.class);
        verify(classFactory).isObjectFinal();
        verify(classFactory).newInstance(Double.class, jsonObject, resolver);
        verify(jsonObject).setFinishedTarget(created, true);
        verify(jsonObject, never()).setTarget(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_FactoryThrowsException_Propagates() {
        // Arrange
        RuntimeException factoryEx = new RuntimeException("factory failure");
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(false);
        when(classFactory.newInstance(any(), any(), any())).thenThrow(factoryEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject));
        assertSame(factoryEx, thrown);
        verify(classFactory).newInstance(SampleClass.class, jsonObject, resolver);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_SetTargetReturnsCustomObject() {
        // Arrange
        Object created = new Object();
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(false);
        when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
        when(jsonObject.setTarget(created)).thenReturn("customReturn");
        // Act
        Object result = resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject);
        // Assert
        assertEquals("customReturn", result);
        verify(jsonObject).setTarget(created);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_FactoryReturnsNull_InstanceHandled() {
        // Arrange
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(false);
        when(classFactory.newInstance(any(), any(), any())).thenReturn(null);
        when(jsonObject.setTarget(null)).thenReturn("customReturn");
        // Act
        Object result = resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject);
        // Assert
        assertEquals("customReturn", result);
        verify(classFactory).newInstance(SampleClass.class, jsonObject, resolver);
        verify(jsonObject).setTarget(null);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_SetTargetThrowsException_Propagates() {
        // Arrange
        Object created = new Object();
        RuntimeException targetEx = new RuntimeException("target failure");
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(false);
        when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
        when(jsonObject.setTarget(created)).thenThrow(targetEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject));
        assertSame(targetEx, thrown);
        verify(jsonObject).setTarget(created);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_SetFinishedTargetThrowsException_Propagates() {
        // Arrange
        Object created = new Object();
        RuntimeException finEx = new RuntimeException("finished failure");
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(true);
        when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
        when(jsonObject.setFinishedTarget(created, true)).thenThrow(finEx);
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject));
        assertSame(finEx, thrown);
        verify(jsonObject).setFinishedTarget(created, true);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_NullInstance_FinalFlag() {
        // Arrange
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(true);
        when(classFactory.newInstance(any(), any(), any())).thenReturn(null);
        when(jsonObject.setFinishedTarget(null, true)).thenReturn("finalReturn");
        // Act
        Object result = resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject);
        // Assert
        assertEquals("finalReturn", result);
        verify(jsonObject).setFinishedTarget(null, true);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_NullClass_ThrowsNPE() {
        // Arrange: mock throws NPE when null is passed
        when(readOptions.getClassFactory(isNull())).thenThrow(NullPointerException.class);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> resolver.createInstanceUsingClassFactory(null, jsonObject));
        verify(readOptions).getClassFactory(null);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_NullJsonObject_PropagatesNPE() {
        // Arrange
        when(readOptions.getClassFactory(any())).thenReturn(classFactory);
        when(classFactory.isObjectFinal()).thenReturn(false);
        when(classFactory.newInstance(any(), eq(null), any())).thenThrow(NullPointerException.class);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, null));
        verify(classFactory).newInstance(SampleClass.class, null, resolver);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createInstanceUsingClassFactory_ResolverWithNullReadOptions_ThrowsNPE() throws Exception {
        // Use reflection to set the private readOptions field to null
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolver, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject));
    }
}
