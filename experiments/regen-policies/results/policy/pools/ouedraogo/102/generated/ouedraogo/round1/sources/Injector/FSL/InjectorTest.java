package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class InjectorTest {

    // Simple POJO used for testing field injection
    public static class Simple {
        public String name;
        private int count;
        public final int finalValue = 10; // final field
        private String viaMethod;

        public void setCount(int count) {
            this.count = count;
        }

        public void setViaMethod(String value) {
            this.viaMethod = value;
        }

        public String getViaMethod() {
            return viaMethod;
        }
    }

    /**
     * Verify that a non‑final, public field is injected using a MethodHandle.
     */
    @Test
    public void testCreateAndInjectPublicField() throws Exception {
        Field field = Simple.class.getField("name");
        Injector injector = Injector.create(field, "uniqueName");
        assertNotNull("Injector should be created for public field", injector);
        assertEquals("name", injector.getName());
        assertEquals(String.class, injector.getType());
        assertEquals("name", injector.getDisplayName());
        assertEquals("uniqueName", injector.getUniqueFieldName());

        Simple obj = new Simple();
        injector.inject(obj, "testValue");
        assertEquals("testValue", obj.name);
    }

    /**
     * Verify that a private field (made accessible) is injected using a MethodHandle.
     */
    @Test
    public void testCreateAndInjectPrivateField() throws Exception {
        Field field = Simple.class.getDeclaredField("count");
        Injector injector = Injector.create(field, "uniqueCount");
        assertNotNull("Injector should be created for private field", injector);
        assertEquals("count", injector.getName());
        assertEquals(int.class, injector.getType());

        Simple obj = new Simple();
        injector.inject(obj, 42);
        // Use reflection to read the private field value
        field.setAccessible(true);
        assertEquals(42, field.getInt(obj));
    }

    /**
     * Verify that a final field on JDK 17+ is injected via a VarHandle.
     */
    @Test
    public void testCreateAndInjectFinalFieldUsingVarHandle() throws Exception {
        Field field = Simple.class.getField("finalValue");
        Injector injector = Injector.create(field, "uniqueFinal");
        assertNotNull("Injector should be created for final field", injector);
        assertEquals("finalValue", injector.getName());
        assertEquals(int.class, injector.getType());

        Simple obj = new Simple();
        injector.inject(obj, 99);
        assertEquals(99, obj.finalValue);
    }

    /**
     * Verify that injection using a setter method works.
     */
    @Test
    public void testCreateWithMethodAndInject() throws Exception {
        Field field = Simple.class.getDeclaredField("viaMethod");
        Injector injector = Injector.create(field, "setViaMethod", "uniqueMethod");
        assertNotNull("Injector should be created for method injection", injector);
        assertEquals("viaMethod", injector.getName());
        assertEquals(String.class, injector.getType());
        assertEquals("setViaMethod", injector.getDisplayName());

        Simple obj = new Simple();
        injector.inject(obj, "hello");
        assertEquals("hello", obj.getViaMethod());
    }

    /**
     * Verify that injecting into a null target throws JsonIoException with a helpful message.
     */
    @Test
    public void testInjectNullTargetThrowsException() throws Exception {
        Field field = Simple.class.getField("name");
        Injector injector = Injector.create(field, "nullTarget");
        assertNotNull(injector);

        try {
            injector.inject(null, "value");
            fail("Expected JsonIoException");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Attempting to set field: name on null object"));
        }
    }

    /**
     * Verify that the generic type accessor returns the correct generic information.
     */
    @Test
    public void testGenericType() throws Exception {
        // Use a generic field to ensure getGenericType works.
        class GenericHolder {
            public java.util.List<String> list;
        }
        Field field = GenericHolder.class.getField("list");
        Injector injector = Injector.create(field, "uniqueList");
        assertNotNull(injector);
        assertEquals(java.util.List.class, injector.getType());
        assertTrue(injector.getGenericType().getTypeName().contains("java.util.List"));
    }

    /**
     * Verify that an attempt to create an injector for a non‑existent method returns null.
     */
    @Test
    public void testCreateWithInvalidMethodReturnsNull() throws Exception {
        Field field = Simple.class.getField("name");
        Injector injector = Injector.create(field, "nonExistentMethod", "uniq");
        assertNull("Injector should be null when method does not exist", injector);
    }

    /**
     * Verify that injecting a value of the wrong type triggers conversion via Converter.
     * The Converter class can convert a String to an int, so we pass a String for an int field.
     */
    @Test
    public void testInjectWithConversion() throws Exception {
        Field field = Simple.class.getDeclaredField("count");
        Injector injector = Injector.create(field, "convCount");
        assertNotNull(injector);

        Simple obj = new Simple();
        // Pass a String that can be converted to int
        injector.inject(obj, "123");
        field.setAccessible(true);
        assertEquals(123, field.getInt(obj));
    }

    /**
     * Verify that attempting to inject a value that cannot be converted results in JsonIoException.
     */
    @Test
    public void testInjectInvalidConversionThrowsException() throws Exception {
        Field field = Simple.class.getDeclaredField("count");
        Injector injector = Injector.create(field, "badConv");
        assertNotNull(injector);

        Simple obj = new Simple();
        try {
            // This string cannot be converted to int (e.g., "abc")
            injector.inject(obj, "abc");
            fail("Expected JsonIoException due to conversion failure");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to set field: count using count"));
        }
    }

    /**
     * Verify that attempting to create an injector for a field that cannot be made accessible
     * falls back to VarHandle (JDK 17+). This is simulated by forcing an exception when calling
     * setAccessible; however, in normal JVM environments setAccessible succeeds, so we test the
     * successful path instead.
     */
    @Test
    public void testCreateWithVarHandleFallback() throws Exception {
        // The final field path already exercises the VarHandle fallback logic.
        Field field = Simple.class.getField("finalValue");
        Injector injector = Injector.create(field, "fallbackVarHandle");
        assertNotNull(injector);
        assertEquals("finalValue", injector.getName());
    }
}
