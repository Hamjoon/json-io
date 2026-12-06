package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class InjectorTest {

    /* -----------------------------------------------------------------------
     * Helper classes used in the tests
     * -----------------------------------------------------------------------
     */

    // Simple POJO with a public mutable field
    public static class SimpleBean {
        public int number;
    }

    // POJO with a private field and a public setter method
    public static class BeanWithSetter {
        private String text;

        public void setText(String t) {
            this.text = t;
        }

        public String getText() {
            return text;
        }
    }

    // POJO with a final field (used to test the fallback‑to‑Field.set path)
    public static class BeanWithFinalField {
        public final double value = 0.0;
    }

    // POJO with a generic field to test getGenericType()
    public static class BeanWithGeneric {
        public java.util.List<String> list;
    }

    /* -----------------------------------------------------------------------
     * Tests for the static factory methods
     * -----------------------------------------------------------------------
     */

    @Test
    public void testCreateAndInjectSimplePublicField() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field field = SimpleBean.class.getField("number");

        Injector injector = Injector.create(field, "uniqueNumber");
        assertNotNull("Injector should not be null for a public mutable field", injector);
        assertEquals("display name must be the field name", "number", injector.getDisplayName());

        injector.inject(bean, 42);
        assertEquals("Field should have been set to the injected value", 42, bean.number);
    }

    @Test
    public void testCreateWithMethodNameInjection() throws Exception {
        BeanWithSetter bean = new BeanWithSetter();
        Field field = BeanWithSetter.class.getDeclaredField("text");

        Injector injector = Injector.create(field, "setText", "uniqueText");
        assertNotNull("Injector should be created when the setter method exists", injector);
        assertEquals("display name must be the method name supplied", "setText", injector.getDisplayName());

        injector.inject(bean, "hello world");
        assertEquals("The setter method should have been invoked", "hello world", bean.getText());
    }

    @Test
    public void testCreateWithMethodNameReturnsNullWhenMethodMissing() throws Exception {
        BeanWithSetter bean = new BeanWithSetter();
        Field field = BeanWithSetter.class.getDeclaredField("text");

        Injector injector = Injector.create(field, "nonExistingMethod", "unique");
        assertNull("Injector should be null when the method cannot be found", injector);
    }

    @Test
    public void testCreateAndInjectPrivateFieldUsingMethodHandle() throws Exception {
        // The field is private but we ask the Injector to use a MethodHandle (unreflectSetter)
        BeanWithSetter bean = new BeanWithSetter();
        Field field = BeanWithSetter.class.getDeclaredField("text");

        // The regular create() should make the field accessible and then obtain a MethodHandle
        Injector injector = Injector.create(field, "uniqueText");
        assertNotNull("Injector should be created for a private field", injector);
        assertFalse("Injector should not be using Field.set() fallback", getUseFieldSet(injector));

        injector.inject(bean, "private injection");
        assertEquals("Private field should have been set via MethodHandle", "private injection", bean.getText());
    }

    /* -----------------------------------------------------------------------
     * Tests for error handling in inject()
     * -----------------------------------------------------------------------
     */

    @Test(expected = JsonIoException.class)
    public void testInjectThrowsWhenTargetObjectIsNull() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field field = SimpleBean.class.getField("number");
        Injector injector = Injector.create(field, "uniqueNumber");

        // This should throw a JsonIoException with a message that contains the field name
        injector.inject(null, 10);
    }

    @Test
    public void testInjectHandlesClassCastExceptionWithConversion() throws Exception {
        // Integer field, we will inject a Long which needs conversion
        class Bean {
            public Integer wrapper;
        }

        Bean bean = new Bean();
        Field field = Bean.class.getField("wrapper");
        Injector injector = Injector.create(field, "uniqueWrapper");
        assertNotNull(injector);

        // Direct injection of a Long will cause a ClassCastException inside MethodHandle.invoke()
        injector.inject(bean, Long.valueOf(123L));

        assertEquals("The Long value should be converted to Integer", Integer.valueOf(123), bean.wrapper);
    }

    @Test
    public void testInjectPropagatesJsonIoExceptionFromUnderlyingFailure() throws Exception {
        // Use a final field to force the fallback path that ultimately uses Field.set()
        BeanWithFinalField bean = new BeanWithFinalField();
        Field field = BeanWithFinalField.class.getField("value");
        Injector injector = Injector.create(field, "uniqueValue");
        assertNotNull(injector);

        try {
            injector.inject(bean, 3.14);
            // In recent JDKs setting a final primitive field via reflection throws IllegalAccessException.
            // The Injector should wrap that in a JsonIoException.
            fail("Expected a JsonIoException because the final field cannot be modified");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), org.hamcrest.Matchers.containsString("Unable to set field"));
        }
    }

    /* -----------------------------------------------------------------------
     * Tests for the accessor methods
     * -----------------------------------------------------------------------
     */

    @Test
    public void testGettersReturnCorrectMetadata() throws Exception {
        BeanWithGeneric bean = new BeanWithGeneric();
        Field field = BeanWithGeneric.class.getField("list");

        Injector injector = Injector.create(field, "uniqueList");
        assertNotNull(injector);

        assertEquals("Field name must match", "list", injector.getName());
        assertEquals("Display name must be the field name by default", "list", injector.getDisplayName());
        assertEquals("Unique field name must be what we supplied", "uniqueList", injector.getUniqueFieldName());
        assertEquals("Field type must be List", java.util.List.class, injector.getType());
        assertEquals("Generic type must be java.util.List<java.lang.String>", field.getGenericType(), injector.getGenericType());
    }

    /* -----------------------------------------------------------------------
     * Helper to peek at the private useFieldSet flag (used only for assertions)
     * -----------------------------------------------------------------------
     */

    private static boolean getUseFieldSet(Injector injector) throws Exception {
        java.lang.reflect.Field f = Injector.class.getDeclaredField("useFieldSet");
        f.setAccessible(true);
        return f.getBoolean(injector);
    }
}
