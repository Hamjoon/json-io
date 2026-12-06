package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /** Simple enum used for all tests */
    private enum TestEnum { ALPHA, BETA, GAMMA }

    /** Helper subclass that exposes the protected methods for direct testing */
    private static class ExposedEnumClassFactory extends EnumClassFactory {
        @Override
        public Enum fromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }
        public String callGetEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    /** Creates a fresh JsonObject for each test */
    private JsonObject newJsonObject() {
        return new JsonObject();
    }

    /** Creates a dummy resolver – the factory never uses it, so a null is safe */
    private Resolver dummyResolver() {
        return null;
    }

    @Test
    public void testNewInstance_WithEnumName_Field_Enum_name() {
        JsonObject jObj = newJsonObject();
        jObj.put("Enum.name", "ALPHA");   // the name of the enum constant
        EnumClassFactory factory = new EnumClassFactory();

        Object result = factory.newInstance(TestEnum.class, jObj, dummyResolver());

        assertTrue("Result should be an instance of TestEnum", result instanceof TestEnum);
        assertEquals(TestEnum.ALPHA, result);
    }

    @Test
    public void testNewInstance_WithEnumName_Field_name() {
        JsonObject jObj = newJsonObject();
        jObj.put("name", "BETA");   // fallback field name
        EnumClassFactory factory = new EnumClassFactory();

        Object result = factory.newInstance(TestEnum.class, jObj, dummyResolver());

        assertTrue(result instanceof TestEnum);
        assertEquals(TestEnum.BETA, result);
    }

    @Test
    public void testNewInstance_WithStringValue_WhenNoNameFields() {
        JsonObject jObj = newJsonObject();
        // No "Enum.name" or "name" entries – we rely on the JsonObject's value
        jObj.setValue("GAMMA");

        EnumClassFactory factory = new EnumClassFactory();

        Object result = factory.newInstance(TestEnum.class, jObj, dummyResolver());

        assertTrue(result instanceof TestEnum);
        assertEquals(TestEnum.GAMMA, result);
    }

    @Test
    public void testNewInstance_ThrowsWhenValueIsNotString() {
        JsonObject jObj = newJsonObject();
        jObj.setValue(123); // non‑String value

        EnumClassFactory factory = new EnumClassFactory();

        try {
            factory.newInstance(TestEnum.class, jObj, dummyResolver());
            fail("Expected JsonIoException because value is not a String");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("Unable to instantiate enum"));
        }
    }

    @Test
    public void testNewInstance_ThrowsWhenClassIsNotEnum() {
        JsonObject jObj = newJsonObject();
        jObj.put("Enum.name", "ANY");

        EnumClassFactory factory = new EnumClassFactory();

        try {
            factory.newInstance(String.class, jObj, dummyResolver());
            fail("Expected JsonIoException because target class is not an enum");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("Unable to load enum"));
        }
    }

    @Test
    public void testGetEnumName_PrefersEnumNameOverName() {
        JsonObject jObj = newJsonObject();
        jObj.put("Enum.name", "ALPHA");
        jObj.put("name", "BETA");

        ExposedEnumClassFactory factory = new ExposedEnumClassFactory();

        String name = factory.callGetEnumName(jObj);
        assertEquals("ALPHA", name);
    }

    @Test
    public void testGetEnumName_FallsBackToName() {
        JsonObject jObj = newJsonObject();
        jObj.put("name", "GAMMA");

        ExposedEnumClassFactory factory = new ExposedEnumClassFactory();

        String name = factory.callGetEnumName(jObj);
        assertEquals("GAMMA", name);
    }

    @Test
    public void testGetEnumName_ReturnsNullWhenMissing() {
        JsonObject jObj = newJsonObject(); // empty object

        ExposedEnumClassFactory factory = new ExposedEnumClassFactory();

        String name = factory.callGetEnumName(jObj);
        assertNull(name);
    }

    @Test
    public void testFromString_ValidEnumConstant() {
        ExposedEnumClassFactory factory = new ExposedEnumClassFactory();

        Enum result = factory.fromString(TestEnum.class, "BETA");
        assertEquals(TestEnum.BETA, result);
    }

    @Test
    public void testFromString_ThrowsWhenInvalidConstant() {
        ExposedEnumClassFactory factory = new ExposedEnumClassFactory();

        try {
            factory.fromString(TestEnum.class, "UNKNOWN");
            fail("Expected IllegalArgumentException from Enum.valueOf for unknown constant");
        } catch (IllegalArgumentException e) {
            // Expected – Enum.valueOf throws IllegalArgumentException
        }
    }
}
