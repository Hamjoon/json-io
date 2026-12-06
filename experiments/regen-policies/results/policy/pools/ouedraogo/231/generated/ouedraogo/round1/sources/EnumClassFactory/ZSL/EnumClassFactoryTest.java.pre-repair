package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /** Simple enum used for testing */
    private enum SampleEnum {
        ONE,
        TWO
    }

    /**
     * Helper subclass that exposes the protected methods of EnumClassFactory
     * for direct testing via public wrappers.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        public Enum publicFromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }

        public String publicGetEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    /**
     * Creates a JsonObject with a map entry. The JsonObject class implements Map,
     * so we can use the standard put method.
     */
    private JsonObject createJsonObjectWithEntry(String key, Object value) {
        JsonObject obj = new JsonObject();
        obj.put(key, value);
        return obj;
    }

    @Test
    public void testGetEnumNamePrefersEnumNameKey() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        JsonObject json = new JsonObject();
        json.put("Enum.name", "ONE");
        json.put("name", "TWO"); // should be ignored because Enum.name is present

        String enumName = factory.publicGetEnumName(json);
        assertEquals("Enum.name should take precedence over name", "ONE", enumName);
    }

    @Test
    public void testGetEnumNameFallsBackToNameKey() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        JsonObject json = new JsonObject();
        json.put("name", "TWO");

        String enumName = factory.publicGetEnumName(json);
        assertEquals("Should return value of name key when Enum.name is absent", "TWO", enumName);
    }

    @Test
    public void testFromStringReturnsCorrectEnumConstant() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        Enum result = factory.publicFromString(SampleEnum.class, "ONE");
        assertSame("fromString should return the matching enum constant", SampleEnum.ONE, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromStringWithInvalidConstantThrowsException() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        // Enum.valueOf throws IllegalArgumentException for unknown constants
        factory.publicFromString(SampleEnum.class, "NON_EXISTENT");
    }

    @Test
    public void testNewInstanceUsesEnumNameField() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject json = new JsonObject();
        json.put("Enum.name", "TWO"); // name field that should be used

        // Resolver is not used inside newInstance, so null is acceptable
        Object result = factory.newInstance(SampleEnum.class, json, (Resolver) null);
        assertSame("newInstance should resolve enum using Enum.name field", SampleEnum.TWO, result);
    }

    @Test
    public void testNewInstanceUsesValueWhenNameMissing() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject json = new JsonObject();
        // No Enum.name or name keys; set the raw value instead
        json.setValue("ONE");

        Object result = factory.newInstance(SampleEnum.class, json, (Resolver) null);
        assertSame("newInstance should resolve enum using raw string value", SampleEnum.ONE, result);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstanceWithNonEnumClassThrowsException() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject json = new JsonObject();
        json.put("Enum.name", "anything");

        // Pass a class that is not an enum (e.g., String.class)
        factory.newInstance(String.class, json, (Resolver) null);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstanceWithUnsupportedValueThrowsException() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject json = new JsonObject();
        // No name fields; set a non‑String raw value
        json.setValue(12345);

        factory.newInstance(SampleEnum.class, json, (Resolver) null);
    }

    @Test
    public void testNewInstanceWhenBothEnumNameAndRawValuePresentPrefersEnumName() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject json = new JsonObject();
        json.put("Enum.name", "ONE");
        json.setValue("TWO"); // raw value should be ignored because Enum.name is present

        Object result = factory.newInstance(SampleEnum.class, json, (Resolver) null);
        assertSame("Enum.name should take precedence over raw value", SampleEnum.ONE, result);
    }
}
