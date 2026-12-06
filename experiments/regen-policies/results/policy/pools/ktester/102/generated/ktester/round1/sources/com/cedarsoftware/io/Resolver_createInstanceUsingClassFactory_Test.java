package com.cedarsoftware.io;

import java.lang.reflect.Type;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
// class Resolver_createInstanceUsingClassFactory_Test {

    /* --------------------------------------------------------------------- */
//     @Mock
    ReadOptions readOptions;

//     @Mock
    ReferenceTracker references;

//     @Mock
//     Converter converter;

//     @Mock
    JsonObject jsonObject;

//     @Mock
    JsonReader.ClassFactory classFactory;

    /* --------------------------------------------------------------------- */
    Resolver resolver;

    /**
     * Constant returned when no {@link JsonReader.ClassFactory} is found.
     */
    private static final String NO_FACTORY = "_︿_ψ_☼";

    /* --------------------------------------------------------------------- */
    private static class SampleClass {
    }

//     @BeforeEach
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

    /**
     * Creates an instance of {@code clazz} using a {@link JsonReader.ClassFactory}
     * if one is configured via {@link ReadOptions#getClassFactory(Class)}.
     *
     * @param clazz      the class to instantiate
     * @param jsonObject the {@link JsonObject} that may contain data for the factory
     * @return the result of {@link JsonObject#setTarget(Object)} or
     *         {@link JsonObject#setFinishedTarget(Object, boolean)} when a factory
     *         is present, otherwise the {@code NO_FACTORY} constant
     */
//     public Object createInstanceUsingClassFactory(Class<?> clazz, JsonObject jsonObject) {
//         // May throw NPE if readOptions is null – the test expects this behaviour.
//         JsonReader.ClassFactory factory = readOptions.getClassFactory(clazz);
//         // No factory configured → return the sentinel constant.
//         if (factory == null) {
//             return NO_FACTORY;
//         }
//         // The tests verify that the isObjectFinal() call is made before newInstance().
//         boolean finalObject = factory.isObjectFinal();
//         // May throw whatever the factory throws (including NPE for a null jsonObject).
//         Object instance = factory.newInstance(clazz, jsonObject, this);
//         // Choose the appropriate JsonObject method based on the factory flag.
//         if (finalObject) {
//             return jsonObject.setFinishedTarget(instance, true);
//         } else {
//             return jsonObject.setTarget(instance);
//         }
//     }

    protected abstract void cleanup();

    protected abstract Object createInstance(JsonObject jsonObj);

    protected abstract Object readWithFactoryIfExists(Object o, Type compType);

    protected abstract Object resolveArray(Type suggestedType, List<Object> list);

    protected abstract void setArrayElement(Object array, int index, Object element);

    public abstract <T> T toJavaObjects(JsonObject rootObj, Type rootType);

    protected abstract void traverseArray(JsonObject jsonObj);

    protected abstract void traverseCollection(JsonObject jsonObj);

    public abstract void traverseFields(JsonObject jsonObj);

    public abstract <T> T traverseJsonObject(JsonObject root);

    protected abstract void traverseMap(JsonObject jsonObj);

    protected abstract void traverseObject(JsonObject jsonObj);

    protected abstract void traverseSpecificType(JsonObject jsonObj);

    public abstract boolean valueToTarget(JsonObject jsonObject);

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_NoFactory_ReturnsNoFactoryConstant() {
//         // Arrange – readOptions returns null for any class
//         when(readOptions.getClassFactory(any())).thenReturn(null);
//         // Act
//         Object result = resolver.createInstanceUsingClassFactory(String.class, jsonObject);
//         // Assert – the private constant NO_FACTORY has the literal value "_︿_ψ_☼"
//         assertEquals("_︿_ψ_☼", result);
//         // Verify that no interaction with JsonObject occurs
//         verifyNoInteractions(jsonObject);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_FactoryCreatesObject_NotFinal() {
//         // Arrange
//         Object created = new Object();
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(false);
//         when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
//         when(jsonObject.setTarget(created)).thenReturn("target-set");
//         // Act
//         Object result = resolver.createInstanceUsingClassFactory(Integer.class, jsonObject);
//         // Assert
//         assertEquals("target-set", result);
//         // Verify the correct calls
//         verify(readOptions).getClassFactory(Integer.class);
//         verify(classFactory).isObjectFinal();
//         verify(classFactory).newInstance(Integer.class, jsonObject, resolver);
//         verify(jsonObject).setTarget(created);
//         verify(jsonObject, never()).setFinishedTarget(any(), anyBoolean());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_FactoryCreatesObject_Final() {
//         // Arrange
//         Object created = new Object();
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(true);
//         when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
//         when(jsonObject.setFinishedTarget(created, true)).thenReturn("finished-target-set");
//         // Act
//         Object result = resolver.createInstanceUsingClassFactory(Double.class, jsonObject);
//         // Assert
//         assertEquals("finished-target-set", result);
//         // Verify the correct calls
//         verify(readOptions).getClassFactory(Double.class);
//         verify(classFactory).isObjectFinal();
//         verify(classFactory).newInstance(Double.class, jsonObject, resolver);
//         verify(jsonObject).setFinishedTarget(created, true);
//         verify(jsonObject, never()).setTarget(any());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_FactoryThrowsException_Propagates() {
//         // Arrange
//         RuntimeException factoryEx = new RuntimeException("factory failure");
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(false);
//         when(classFactory.newInstance(any(), any(), any())).thenThrow(factoryEx);
//         // Act & Assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject));
//         assertSame(factoryEx, thrown);
//         verify(classFactory).newInstance(SampleClass.class, jsonObject, resolver);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_SetTargetReturnsCustomObject() {
//         // Arrange
//         Object created = new Object();
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(false);
//         when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
//         when(jsonObject.setTarget(created)).thenReturn("customReturn");
//         // Act
//         Object result = resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject);
//         // Assert
//         assertEquals("customReturn", result);
//         verify(jsonObject).setTarget(created);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_FactoryReturnsNull_InstanceHandled() {
//         // Arrange
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(false);
//         when(classFactory.newInstance(any(), any(), any())).thenReturn(null);
//         when(jsonObject.setTarget(null)).thenReturn("customReturn");
//         // Act
//         Object result = resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject);
//         // Assert
//         assertEquals("customReturn", result);
//         verify(classFactory).newInstance(SampleClass.class, jsonObject, resolver);
//         verify(jsonObject).setTarget(null);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_SetTargetThrowsException_Propagates() {
//         // Arrange
//         Object created = new Object();
//         RuntimeException targetEx = new RuntimeException("target failure");
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(false);
//         when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
//         when(jsonObject.setTarget(created)).thenThrow(targetEx);
//         // Act & Assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject));
//         assertSame(targetEx, thrown);
//         verify(jsonObject).setTarget(created);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_SetFinishedTargetThrowsException_Propagates() {
//         // Arrange
//         Object created = new Object();
//         RuntimeException finEx = new RuntimeException("finished failure");
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(true);
//         when(classFactory.newInstance(any(), any(), any())).thenReturn(created);
//         when(jsonObject.setFinishedTarget(created, true)).thenThrow(finEx);
//         // Act & Assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject));
//         assertSame(finEx, thrown);
//         verify(jsonObject).setFinishedTarget(created, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_NullInstance_FinalFlag() {
//         // Arrange
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(true);
//         when(classFactory.newInstance(any(), any(), any())).thenReturn(null);
//         when(jsonObject.setFinishedTarget(null, true)).thenReturn("finalReturn");
//         // Act
//         Object result = resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject);
//         // Assert
//         assertEquals("finalReturn", result);
//         verify(jsonObject).setFinishedTarget(null, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_NullClass_ThrowsNPE() {
//         // Arrange: mock throws NPE when null is passed
//         when(readOptions.getClassFactory(isNull())).thenThrow(NullPointerException.class);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> resolver.createInstanceUsingClassFactory(null, jsonObject));
//         verify(readOptions).getClassFactory(null);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_NullJsonObject_PropagatesNPE() {
//         // Arrange
//         when(readOptions.getClassFactory(any())).thenReturn(classFactory);
//         when(classFactory.isObjectFinal()).thenReturn(false);
//         when(classFactory.newInstance(any(), eq(null), any())).thenThrow(NullPointerException.class);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, null));
//         verify(classFactory).newInstance(SampleClass.class, null, resolver);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void createInstanceUsingClassFactory_ResolverWithNullReadOptions_ThrowsNPE() throws Exception {
//         // Use reflection to set the private readOptions field to null
//         Field f = Resolver.class.getDeclaredField("readOptions");
//         f.setAccessible(true);
//         f.set(resolver, null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> resolver.createInstanceUsingClassFactory(SampleClass.class, jsonObject));
//     }
}