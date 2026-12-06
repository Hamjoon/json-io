package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Accessor_getFieldType_Test {

    private Accessor intAccessor;

    private Accessor stringAccessor;

    private Accessor listAccessor;

    /**
     * Simple holder class used only for reflection in the tests.
     */
    private static class Sample {

        public int primitiveInt;

        public String objectString;

        private java.util.List<String> genericList;

        // array field for additional test case
        public int[] intArray;

        // plain Object field for additional test case
        public Object objectField;
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the Field objects from the Sample class.
        Field intField = Sample.class.getField("primitiveInt");
        Field stringField = Sample.class.getField("objectString");
        Field listField = Sample.class.getDeclaredField("genericList");
        // private field – make it accessible for the accessor.
        listField.setAccessible(true);
        // Create Accessor instances via the public factory method.
        intAccessor = Accessor.createFieldAccessor(intField, "intField");
        stringAccessor = Accessor.createFieldAccessor(stringField, "stringField");
        listAccessor = Accessor.createFieldAccessor(listField, "listField");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        intAccessor = null;
        stringAccessor = null;
        listAccessor = null;
    }

    @Test
    void getFieldType_returnsPrimitiveIntClass() {
        // Verify that a primitive int field reports int.class.
        Class<?> result = intAccessor.getFieldType();
        assertEquals(int.class, result, "Accessor should report the primitive type int for the field 'primitiveInt'.");
    }

    @Test
    void getFieldType_returnsStringClass() {
        // Verify that a String field reports java.lang.String.class.
        Class<?> result = stringAccessor.getFieldType();
        assertEquals(String.class, result, "Accessor should report java.lang.String for the field 'objectString'.");
    }

    @Test
    void getFieldType_returnsListClass() {
        // Verify that a generic List field reports java.util.List.class (type erasure).
        Class<?> result = listAccessor.getFieldType();
        assertEquals(java.util.List.class, result, "Accessor should report java.util.List for the field 'genericList'.");
    }

    @Test
    void getFieldType_returnsIntArrayClass() throws Exception {
        // Create an accessor for an int[] field and verify it reports int[].class.
        Field arrayField = Sample.class.getField("intArray");
        Accessor arrayAccessor = Accessor.createFieldAccessor(arrayField, "intArrayField");
        Class<?> result = arrayAccessor.getFieldType();
        assertEquals(int[].class, result, "Accessor should report int[].class for the field 'intArray'.");
    }

    @Test
    void getFieldType_returnsObjectClass() throws Exception {
        // Create an accessor for an Object field and verify it reports java.lang.Object.class.
        Field objField = Sample.class.getField("objectField");
        Accessor objAccessor = Accessor.createFieldAccessor(objField, "objectField");
        Class<?> result = objAccessor.getFieldType();
        assertEquals(Object.class, result, "Accessor should report java.lang.Object for the field 'objectField'.");
    }
}
