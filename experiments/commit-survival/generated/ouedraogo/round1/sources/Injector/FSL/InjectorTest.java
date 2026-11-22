package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class InjectorTest {

    /* ------------------------------------------------------------
     * Helper classes used for reflection in the tests
     * ------------------------------------------------------------ */
    public static class SimpleBean {
        private String name;
        public int count;
        private final String finalField = "fixed";
        public static String staticField;
        public void setName(String name) { this.name = name; }
        public void setCount(int count) { this.count = count; }
        public void failSetter(Object o) { throw new IllegalStateException("setter failed"); }
    }

    /* ------------------------------------------------------------
     * Tests for Injector.create(Field, String)
     * ------------------------------------------------------------ */

    @Test
    public void testCreateFieldInjector_NonStaticPrivateField() throws Exception {
        Field f = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(f, "uniqueName");
        assertNotNull("Injector should be created for private non‑static field", inj);
        assertEquals("name", inj.getName());
        assertEquals("name", inj.getDisplayName());
        assertEquals("uniqueName", inj.getUniqueFieldName());
        assertEquals(String.class, inj.getType());
    }

    @Test
    public void testCreateFieldInjector_StaticField() throws Exception {
        Field f = SimpleBean.class.getDeclaredField("staticField");
        Injector inj = Injector.create(f, "staticUnique");
        assertNotNull("Injector should be created for static field", inj);
        assertEquals("staticField", inj.getName());
        assertEquals("staticField", inj.getDisplayName());
        assertEquals(String.class, inj.getType());
    }

    @Test
    public void testCreateFieldInjector_FinalFieldReturnsNull() throws Exception {
        Field f = SimpleBean.class.getDeclaredField("finalField");
        Injector inj = Injector.create(f, "finalUnique");
        // unreflectSetter on a final field throws IllegalAccessException → null
        assertNull("Injector should be null for final field (illegal access)", inj);
    }

    /* ------------------------------------------------------------
     * Tests for Injector.create(Field, methodName, uniqueFieldName)
     * ------------------------------------------------------------ */

    @Test
    public void testCreateMethodInjector_ValidSetter() throws Exception {
        Field f = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(f, "setName", "methodUnique");
        assertNotNull("Injector should be created for existing setter method", inj);
        assertEquals("setName", inj.getDisplayName());
        assertEquals("methodUnique", inj.getUniqueFieldName());
        assertEquals(String.class, inj.getType());
    }

    @Test
    public void testCreateMethodInjector_NoSuchMethodReturnsNull() throws Exception {
        Field f = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(f, "nonExistingMethod", "whatever");
        assertNull("Injector should be null when method does not exist", inj);
    }

    /* ------------------------------------------------------------
     * Tests for Injector.inject(...)
     * ------------------------------------------------------------ */

    @Test(expected = JsonIoException.class)
    public void testInject_NullTargetObjectThrows() throws Exception {
        Field f = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(f, "unique");
        inj.inject(null, "value"); // should throw JsonIoException
    }

    @Test
    public void testInject_FieldInjection_Succeeds() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(f, "uniqueName");
        inj.inject(bean, "John Doe");
        assertEquals("John Doe", bean.name);
    }

    @Test
    public void testInject_MethodInjection_Succeeds() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getDeclaredField("count");
        Injector inj = Injector.create(f, "setCount", "methodCount");
        inj.inject(bean, 42);
        assertEquals(42, bean.count);
    }

    @Test
    public void testInject_ClassCastExceptionWithLinkedHashMapHandled() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(f, "uniqueName");

        // Pass a LinkedHashMap where a String is expected → ClassCastException with LinkedHashMap in message
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        map.put("key", "value");

        try {
            inj.inject(bean, map);
            fail("Expected JsonIoException because conversion fails");
        } catch (JsonIoException e) {
            // The cause should be the original ClassCastException
            assertTrue(e.getCause() instanceof ClassCastException);
            assertTrue(e.getMessage().contains("Unable to set field"));
        }
    }

    @Test
    public void testInject_MethodThrowsRuntimeExceptionWrapped() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(f, "failSetter", "methodFail");

        try {
            inj.inject(bean, "anything");
            fail("Expected JsonIoException because the method throws IllegalStateException");
        } catch (JsonIoException e) {
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertTrue(e.getMessage().contains("Unable to set field"));
        }
    }

    @Test
    public void testInject_ThrowableIsJsonIoExceptionPropagated() throws Exception {
        // Build an Injector that internally throws a JsonIoException from the MethodHandle
        // We'll achieve this by creating a subclass that overrides the injector field via reflection.
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getDeclaredField("name");
        Injector inj = Injector.create(f, "uniqueName");
        // Replace the private MethodHandle with a handle that always throws JsonIoException
        MethodHandle throwingHandle = MethodHandles.throwException(void.class, JsonIoException.class)
                .bindTo(new JsonIoException("inner"));
        java.lang.reflect.Field mhField = Injector.class.getDeclaredField("injector");
        mhField.setAccessible(true);
        mhField.set(inj, throwingHandle);

        try {
            inj.inject(bean, "test");
            fail("Expected JsonIoException to be propagated directly");
        } catch (JsonIoException e) {
            assertEquals("inner", e.getMessage());
        }
    }

    /* ------------------------------------------------------------
     * Tests for getter methods
     * ------------------------------------------------------------ */

    @Test
    public void testGetterMethodsReturnCorrectMetadata() throws Exception {
        Field f = SimpleBean.class.getDeclaredField("count");
        Injector inj = Injector.create(f, "uniqueCount");
        assertEquals("count", inj.getName());
        assertEquals("count", inj.getDisplayName());
        assertEquals("uniqueCount", inj.getUniqueFieldName());
        assertEquals(int.class, inj.getType());
        assertEquals(int.class, inj.getGenericType());
    }
}
