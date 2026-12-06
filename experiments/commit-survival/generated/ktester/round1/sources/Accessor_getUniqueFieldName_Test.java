package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class Accessor_getUniqueFieldName_Test {

    private static Field dummyField;

    private Accessor fieldAccessor;

    private Accessor methodAccessor;

    /**
     * Simple class used only for reflection in the tests.
     */
    private static class Dummy {

        private int value = 42;

        public int getValue() {
            return value;
        }
    }

    /**
     * Helper class with a public instance field.
     */
    private static class DummyPublic {

        public int publicValue = 1;
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        // Obtain the field that will be used for the generic dummy accessors.
        dummyField = Dummy.class.getDeclaredField("value");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create an Accessor that works directly on the field.
        fieldAccessor = Accessor.createFieldAccessor(dummyField, "uniqueFieldName");
        // Create an Accessor that works via a getter method.
        methodAccessor = Accessor.createMethodAccessor(dummyField, "getValue", "uniqueMethodName");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – not strictly required but keeps the test tidy.
        fieldAccessor = null;
        methodAccessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the static reflection reference.
        dummyField = null;
    }

    @Test
    void getUniqueFieldName_returnsFieldUniqueName() {
        assertEquals("uniqueFieldName", fieldAccessor.getUniqueFieldName(), "The unique field name supplied to the factory must be returned unchanged.");
    }

    @Test
    void getUniqueFieldName_returnsMethodUniqueName() {
        assertEquals("uniqueMethodName", methodAccessor.getUniqueFieldName(), "The unique method name supplied to the factory must be returned unchanged.");
    }

    @Test
    void getUniqueFieldName_publicInstanceField() throws NoSuchFieldException {
        // Field accessor – public instance field
        Field publicField = DummyPublic.class.getField("publicValue");
        Accessor accessor = Accessor.createFieldAccessor(publicField, "uniquePublicField");
        assertEquals("uniquePublicField", accessor.getUniqueFieldName(), "Accessor should return the supplied unique name for a public instance field.");
    }

    @Test
    void getUniqueFieldName_privateInstanceField() throws NoSuchFieldException {
        // Field accessor – private instance field (String.value)
        Field privateField = String.class.getDeclaredField("value");
        Accessor accessor = Accessor.createFieldAccessor(privateField, "uniquePrivateField");
        assertEquals("uniquePrivateField", accessor.getUniqueFieldName(), "Accessor should return the supplied unique name for a private instance field.");
    }

    @Test
    void getUniqueFieldName_staticField() throws NoSuchFieldException {
        // Field accessor – static field (Integer.MAX_VALUE)
        Field staticField = Integer.class.getDeclaredField("MAX_VALUE");
        Accessor accessor = Accessor.createFieldAccessor(staticField, "uniqueStaticField");
        assertEquals("uniqueStaticField", accessor.getUniqueFieldName(), "Accessor should return the supplied unique name for a static field.");
    }

    @Test
    void getUniqueFieldName_instanceMethodAccessor() throws NoSuchFieldException {
        // Method accessor – instance method (ArrayList.size())
        Field sizeField = ArrayList.class.getDeclaredField("size");
        Accessor accessor = Accessor.createMethodAccessor(sizeField, "size", "uniqueInstanceMethod");
        assertEquals("uniqueInstanceMethod", accessor.getUniqueFieldName(), "Method accessor must preserve the unique name for an instance method.");
    }

    @Test
    void getUniqueFieldName_staticMethodAccessor() throws NoSuchFieldException {
        // Method accessor – static method (Math.random())
        Field piField = Math.class.getDeclaredField("PI");
        Accessor accessor = Accessor.createMethodAccessor(piField, "random", "uniqueStaticMethod");
        assertEquals("uniqueStaticMethod", accessor.getUniqueFieldName(), "Method accessor must preserve the unique name for a static method.");
    }

    @Test
    void getUniqueFieldName_emptyUniqueName() throws NoSuchFieldException {
        // Accessor with empty unique name (Boolean.TRUE)
        Field trueField = Boolean.class.getDeclaredField("TRUE");
        Accessor accessor = Accessor.createFieldAccessor(trueField, "");
        assertEquals("", accessor.getUniqueFieldName(), "Accessor should return an empty string when the unique name is empty.");
    }

    @Test
    void getUniqueFieldName_nullUniqueName() throws NoSuchFieldException {
        // Accessor with null unique name (Boolean.FALSE)
        Field falseField = Boolean.class.getDeclaredField("FALSE");
        Accessor accessor = Accessor.createFieldAccessor(falseField, null);
        assertNull(accessor.getUniqueFieldName(), "Accessor should return null when the unique name supplied is null.");
    }

    @Test
    void getUniqueFieldName_nullAccessorReference() {
        // Null Accessor instance – expect NullPointerException
        Accessor accessor = null;
        assertThrows(NullPointerException.class, accessor::getUniqueFieldName, "Calling getUniqueFieldName() on a null reference must throw NullPointerException.");
    }
}
