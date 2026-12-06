package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import java.util.List;
import java.util.Set;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /*------------------------------------------------------------*/
    /** Simple enum used by the tests */
    private enum SampleEnum {
        ONE, TWO, THREE
    }

    /*------------------------------------------------------------*/
    /** Minimal concrete Resolver – all abstract methods are no‑ops
     *  because EnumClassFactory does not use the resolver during
     *  newInstance(). */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(null, null, null); // arguments are not used in our tests
        }
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }
    }

    private final EnumClassFactory factory = new EnumClassFactory();
    private final Resolver dummyResolver = new DummyResolver();

    /*------------------------------------------------------------*/
    /** 1. Enum name supplied via the key "Enum.name" */
    @Test
    public void testNewInstance_WithEnumNameKey_EnumName() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "ONE");               // the enum constant name
        Object result = factory.newInstance(SampleEnum.class, json, dummyResolver);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.ONE, result);
    }

    /*------------------------------------------------------------*/
    /** 2. Enum name supplied via the fallback key "name" */
    @Test
    public void testNewInstance_WithNameKey_Name() {
        JsonObject json = new JsonObject();
        json.put("name", "TWO");
        Object result = factory.newInstance(SampleEnum.class, json, dummyResolver);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.TWO, result);
    }

    /*------------------------------------------------------------*/
    /** 3. No name field, but the JsonObject's value holds the enum name */
    @Test
    public void testNewInstance_WithValueString() {
        JsonObject json = new JsonObject();
        json.setValue("THREE");                     // value is a String
        Object result = factory.newInstance(SampleEnum.class, json, dummyResolver);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.THREE, result);
    }

    /*------------------------------------------------------------*/
    /** 4. Value is not a String – should raise JsonIoException */
    @Test
    public void testNewInstance_ValueNotString_ThrowsException() {
        JsonObject json = new JsonObject();
        json.setValue(123);                         // non‑String value
        try {
            factory.newInstance(SampleEnum.class, json, dummyResolver);
            fail("Expected JsonIoException because value is not a String");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to instantiate enum"));
        }
    }

    /*------------------------------------------------------------*/
    /** 5. Class supplied is not an enum – should raise JsonIoException */
    @Test
    public void testNewInstance_NonEnumClass_ThrowsException() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "ONE");
        try {
            factory.newInstance(String.class, json, dummyResolver);
            fail("Expected JsonIoException because class is not an enum");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to load enum"));
        }
    }

    /*------------------------------------------------------------*/
    /** 6. Enum constant name does not exist – Enum.valueOf throws IllegalArgumentException */
    @Test
    public void testNewInstance_InvalidEnumConstant_ThrowsIllegalArgumentException() {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "NON_EXISTENT");
        try {
            factory.newInstance(SampleEnum.class, json, dummyResolver);
            fail("Expected IllegalArgumentException because enum constant is invalid");
        } catch (IllegalArgumentException e) {
            // expected – Enum.valueOf propagates this exception
        }
    }

    /*------------------------------------------------------------*/
    /** 7. Protected getEnumName() prefers "Enum.name" over "name" */
    @Test
    public void testGetEnumName_Priority() throws Exception {
        JsonObject json = new JsonObject();
        json.put("Enum.name", "ONE");
        json.put("name", "TWO");

        // Use reflection to reach the protected method
        Method getEnumName = EnumClassFactory.class.getDeclaredMethod("getEnumName", JsonObject.class);
        getEnumName.setAccessible(true);
        String result = (String) getEnumName.invoke(factory, json);
        assertEquals("ONE", result);   // "Enum.name" should win
    }

    /*------------------------------------------------------------*/
    /** 8. Protected fromString() correctly converts a valid name */
    @Test
    public void testFromString_Valid() throws Exception {
        Method fromString = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
        fromString.setAccessible(true);
        Enum<?> enumValue = (Enum<?>) fromString.invoke(factory, SampleEnum.class, "TWO");
        assertEquals(SampleEnum.TWO, enumValue);
    }

    /*------------------------------------------------------------*/
    /** 9. Protected fromString() throws IllegalArgumentException for unknown name */
    @Test
    public void testFromString_Invalid() throws Exception {
        Method fromString = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
        fromString.setAccessible(true);
        try {
            fromString.invoke(factory, SampleEnum.class, "BAD");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The underlying method throws IllegalArgumentException,
            // which is wrapped in InvocationTargetException.
            assertTrue(ite.getCause() instanceof IllegalArgumentException);
        }
    }
}
