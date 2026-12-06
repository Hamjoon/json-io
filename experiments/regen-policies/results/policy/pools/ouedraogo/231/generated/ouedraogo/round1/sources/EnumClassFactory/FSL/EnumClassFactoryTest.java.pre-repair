package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /** Simple enum used for all test scenarios */
    private enum SampleEnum {
        ONE, TWO, THREE
    }

    /** Minimal concrete Resolver – all abstract methods are no‑ops because the factory under test does not invoke them. */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /** Subclass that simply exposes the protected getEnumName method for direct testing. */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @Override
        public String getEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    private final EnumClassFactory factory = new EnumClassFactory();
    private final DummyResolver resolver = new DummyResolver();

    /* -------------------------------------------------------------
     *  Tests for the protected getEnumName(JsonObject) helper method
     * ------------------------------------------------------------- */
    @Test
    public void getEnumName_returnsEnumNameWhenPresent() {
        JsonObject jo = new JsonObject();
        jo.put("Enum.name", "ONE");
        jo.put("name", "TWO");   // should be ignored because Enum.name wins

        TestableEnumClassFactory testFactory = new TestableEnumClassFactory();
        assertEquals("ONE", testFactory.getEnumName(jo));
    }

    @Test
    public void getEnumName_fallsBackToNameWhenEnumNameMissing() {
        JsonObject jo = new JsonObject();
        jo.put("name", "THREE");

        TestableEnumClassFactory testFactory = new TestableEnumClassFactory();
        assertEquals("THREE", testFactory.getEnumName(jo));
    }

    @Test
    public void getEnumName_returnsNullWhenNeitherKeyPresent() {
        JsonObject jo = new JsonObject(); // empty map
        TestableEnumClassFactory testFactory = new TestableEnumClassFactory();
        assertNull(testFactory.getEnumName(jo));
    }

    /* -------------------------------------------------------------
     *  Tests for newInstance(Class, JsonObject, Resolver)
     * ------------------------------------------------------------- */

    @Test
    public void newInstance_usesEnumNameField() {
        JsonObject jo = new JsonObject();
        jo.put("Enum.name", "TWO");   // matches SampleEnum.TWO

        Object result = factory.newInstance(SampleEnum.class, jo, resolver);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.TWO, result);
    }

    @Test
    public void newInstance_usesLegacyNameFieldWhenEnumNameMissing() {
        JsonObject jo = new JsonObject();
        jo.put("name", "THREE");   // matches SampleEnum.THREE

        Object result = factory.newInstance(SampleEnum.class, jo, resolver);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.THREE, result);
    }

    @Test
    public void newInstance_usesJsonObjectValueWhenNoNameProvided() {
        JsonObject jo = new JsonObject();
        jo.setValue("ONE");   // raw value, not a map entry

        Object result = factory.newInstance(SampleEnum.class, jo, resolver);
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.ONE, result);
    }

    @Test
    public void newInstance_throwsWhenValueIsNotString() {
        JsonObject jo = new JsonObject();
        jo.setValue(123);   // non‑String value

        try {
            factory.newInstance(SampleEnum.class, jo, resolver);
            fail("Expected JsonIoException because value is not a String");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to instantiate enum"));
        }
    }

    @Test
    public void newInstance_throwsWhenClassIsNotEnum() {
        JsonObject jo = new JsonObject();
        jo.put("Enum.name", "ANY");

        try {
            factory.newInstance(String.class, jo, resolver);
            fail("Expected JsonIoException because target class is not an enum");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to load enum"));
        }
    }

    @Test
    public void newInstance_throwsWhenEnumNameIsAbsentAndValueIsMissing() {
        JsonObject jo = new JsonObject(); // empty, no name, no value

        try {
            factory.newInstance(SampleEnum.class, jo, resolver);
            fail("Expected JsonIoException because neither name nor value is present");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to instantiate enum"));
        }
    }

    /* -------------------------------------------------------------
     *  Direct tests for the protected fromString method via reflection
     * ------------------------------------------------------------- */
    @Test
    public void fromString_returnsCorrectEnumConstant() throws Exception {
        // Use reflection because the method is protected
        java.lang.reflect.Method m = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
        m.setAccessible(true);
        Object result = m.invoke(factory, SampleEnum.class, "ONE");
        assertTrue(result instanceof SampleEnum);
        assertEquals(SampleEnum.ONE, result);
    }

    @Test
    public void fromString_throwsIllegalArgumentExceptionForInvalidConstant() throws Exception {
        java.lang.reflect.Method m = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
        m.setAccessible(true);
        try {
            m.invoke(factory, SampleEnum.class, "NON_EXISTENT");
            fail("Expected IllegalArgumentException from Enum.valueOf");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalArgumentException);
        }
    }
}
