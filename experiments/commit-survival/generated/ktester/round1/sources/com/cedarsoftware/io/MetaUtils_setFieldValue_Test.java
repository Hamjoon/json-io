package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MetaUtils_setFieldValue_Test {

    /**
     * Simple class with a public field – happy‑path scenario.
     */
    public static class PublicFieldHolder {

        public String text;
    }

    /**
     * Simple class with a private field – used to trigger an IllegalAccessException.
     */
    public static class PrivateFieldHolder {

        private int number;
    }

    /**
     * Sample class containing the various field configurations required by the JSON test cases.
     */
    public static class SampleClass {

        // public primitive
        public int intValue;

        // private reference
        private String privateStr;

        // public static
        public static String staticStr;

        // public final
        public final int finalInt = 1;

        // public reference type
        public Object objField;

        // default constructor
        public SampleClass() {
        }
    }

    @Test
    void setFieldValue_ShouldSetPublicFieldSuccessfully() throws Exception {
        // GIVEN
        PublicFieldHolder instance = new PublicFieldHolder();
        // public field
        Field field = PublicFieldHolder.class.getField("text");
        // WHEN
        MetaUtils.setFieldValue(field, instance, "hello world");
        // THEN
        assertEquals("hello world", instance.text, "The public field should have been set to the supplied value.");
    }

    @Test
    void setFieldValue_NullInstance_ShouldThrowJsonIoException() throws Exception {
        // GIVEN
        PublicFieldHolder instance = null;
        Field field = PublicFieldHolder.class.getField("text");
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.setFieldValue(field, instance, "value"));
        assertTrue(ex.getMessage().contains("Attempting to set field"), "Exception message should indicate an attempt to set a field on a null object.");
        assertTrue(ex.getMessage().contains(field.getName()), "Exception message should contain the field name.");
    }

    @Test
    void setFieldValue_InaccessibleField_ShouldThrowJsonIoException() throws Exception {
        // GIVEN
        PrivateFieldHolder instance = new PrivateFieldHolder();
        // private field, not made accessible
        Field privateField = PrivateFieldHolder.class.getDeclaredField("number");
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.setFieldValue(privateField, instance, 42));
        assertTrue(ex.getMessage().contains("Cannot set field"), "Exception message should indicate that the field could not be set.");
        assertTrue(ex.getMessage().contains(privateField.getName()), "Exception message should contain the field name.");
        assertTrue(ex.getMessage().contains(instance.getClass().getName()), "Exception message should contain the class name of the instance.");
    }

    @Test
    void setFieldValue_PublicPrimitiveField_ShouldSetValue() throws Exception {
        // GIVEN
        SampleClass instance = new SampleClass();
        Field intField = SampleClass.class.getField("intValue");
        // WHEN
        MetaUtils.setFieldValue(intField, instance, 42);
        // THEN
        assertEquals(42, instance.intValue, "Public primitive field should be set to the supplied integer value.");
    }

    @Test
    void setFieldValue_PrivateFieldMadeAccessible_ShouldSetValue() throws Exception {
        // GIVEN
        SampleClass instance = new SampleClass();
        Field privateStrField = SampleClass.class.getDeclaredField("privateStr");
        // make it accessible before calling the method
        privateStrField.setAccessible(true);
        // WHEN
        MetaUtils.setFieldValue(privateStrField, instance, "newValue");
        // THEN
        // Use reflection to read the private field for verification
        assertEquals("newValue", privateStrField.get(instance), "Private field that was made accessible should be set correctly.");
    }

    @Test
    void setFieldValue_StaticField_WithNonNullInstance_ShouldSetStaticValue() throws Exception {
        // GIVEN
        // instance is required by the method even for static fields
        SampleClass instance = new SampleClass();
        Field staticField = SampleClass.class.getField("staticStr");
        // Ensure a clean start
        SampleClass.staticStr = null;
        // WHEN
        MetaUtils.setFieldValue(staticField, instance, "staticValue");
        // THEN
        assertEquals("staticValue", SampleClass.staticStr, "Static field should be updated regardless of the instance passed.");
    }

    @Test
    void setFieldValue_FinalField_ShouldWrapIllegalAccessExceptionInJsonIoException() throws Exception {
        // GIVEN
        SampleClass instance = new SampleClass();
        // public final
        Field finalField = SampleClass.class.getField("finalInt");
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.setFieldValue(finalField, instance, 99));
        assertTrue(ex.getMessage().contains("Cannot set field"), "Exception message should indicate that the final field could not be set.");
        assertTrue(ex.getMessage().contains(finalField.getName()), "Exception message should contain the field name.");
        assertTrue(ex.getMessage().contains(instance.getClass().getName()), "Exception message should contain the class name of the instance.");
    }

    @Test
    void setFieldValue_AssignNullToReferenceField_ShouldSucceed() throws Exception {
        // GIVEN
        SampleClass instance = new SampleClass();
        instance.objField = "notNull";
        Field objField = SampleClass.class.getField("objField");
        // WHEN
        MetaUtils.setFieldValue(objField, instance, null);
        // THEN
        assertNull(instance.objField, "Reference‑type field should be set to null without error.");
    }

    @Test
    void setFieldValue_NullFieldParameter_ShouldThrowNullPointerException() {
        // GIVEN
        SampleClass instance = new SampleClass();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MetaUtils.setFieldValue(null, instance, "any"));
    }
}
