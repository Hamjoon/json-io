package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addNonStandardGetter_Test {

    private WriteOptionsBuilder builder;

    /**
     * Simple POJO used only for the purpose of the tests.
     */
    private static class Sample {
        // No content needed
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    /**
     * Helper that uses reflection to obtain the internal {@code nonStandardGetters}
     * map from the builder's {@code DefaultWriteOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getNonStandardGetters(WriteOptionsBuilder b) throws Exception {
        // Access the private field 'options' inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(b);
        // Access the private field 'nonStandardGetters' inside DefaultWriteOptions
        Field gettersField = defaultOptions.getClass().getDeclaredField("nonStandardGetters");
        gettersField.setAccessible(true);
        return (Map<String, String>) ((Map<?, ?>) gettersField.get(defaultOptions)).get(b.getClass());
        // The map is a Map<Class<?>, Map<String,String>>; we will retrieve the inner map for the test class later.
    }

    /**
     * Retrieves the inner map for a specific class from the {@code nonStandardGetters}
     * structure.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getNonStandardGettersForClass(WriteOptionsBuilder b, Class<?> clazz) throws Exception {
        // Access the private field 'options' inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(b);
        // Access the private field 'nonStandardGetters' (Map<Class<?>, Map<String,String>>)
        Field gettersField = defaultOptions.getClass().getDeclaredField("nonStandardGetters");
        gettersField.setAccessible(true);
        Map<Class<?>, Map<String, String>> outerMap = (Map<Class<?>, Map<String, String>>) gettersField.get(defaultOptions);
        return outerMap.get(clazz);
    }

    @Test
    void addNonStandardGetterAddsMapping() throws Exception {
        // Arrange
        Class<?> testClass = Sample.class;
        String fieldName = "myField";
        String methodName = "myMethod";
        // Act
        WriteOptionsBuilder returned = builder.addNonStandardGetter(testClass, fieldName, methodName);
        // Assert fluent API
        assertSame(builder, returned, "addNonStandardGetter should return the same builder instance");
        // Verify internal map contains the entry
        Map<String, String> inner = getNonStandardGettersForClass(builder, testClass);
        assertNotNull(inner, "Inner map for the test class should have been created");
        assertEquals(methodName, inner.get(fieldName), "Method name should be stored for the given field");
    }

    @Test
    void addNonStandardGetterRejectsNullClass() {
        assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(null, "field", "method"), "Null class argument should cause an IllegalArgumentException");
    }

    @Test
    void addNonStandardGetterRejectsNullFieldName() {
        assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(Sample.class, null, "method"), "Null fieldName argument should cause an IllegalArgumentException");
    }

    @Test
    void addNonStandardGetterRejectsNullMethodName() {
        assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(Sample.class, "field", null), "Null methodName argument should cause an IllegalArgumentException");
    }

    @Test
    void addNonStandardGetterCreatesMappingForStringClass() throws Exception {
        // This test mirrors the JSON test case "addNonStandardGetter - successful addition when map is initially empty"
        Class<?> clazz = String.class;
        String field = "length";
        String method = "customLength";
        WriteOptionsBuilder returned = builder.addNonStandardGetter(clazz, field, method);
        assertSame(builder, returned, "Method should return the same builder instance");
        Map<String, String> inner = getNonStandardGettersForClass(builder, clazz);
        assertNotNull(inner, "Map for java.lang.String should be created");
        assertEquals(method, inner.get(field), "The field-to-method mapping must be stored correctly");
    }

    @Test
    void addNonStandardGetterAddsMultipleFieldsForSameClass() throws Exception {
        // Verify that subsequent calls for the same class accumulate mappings
        Class<?> clazz = String.class;
        builder.addNonStandardGetter(clazz, "length", "customLength");
        builder.addNonStandardGetter(clazz, "empty", "customEmpty");
        Map<String, String> inner = getNonStandardGettersForClass(builder, clazz);
        assertNotNull(inner, "Inner map should exist after multiple additions");
        assertEquals(2, inner.size(), "Both mappings should be present");
        assertEquals("customLength", inner.get("length"));
        assertEquals("customEmpty", inner.get("empty"));
    }
}
