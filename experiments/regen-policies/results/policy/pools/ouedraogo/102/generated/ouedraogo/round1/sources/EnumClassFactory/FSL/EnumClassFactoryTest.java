package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    // Simple enum used for the tests
    private enum Color {
        RED, GREEN, BLUE
    }

    // -----------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------
    private JsonObject jsonObjectWithEnumName(String key, String enumName) {
        JsonObject obj = new JsonObject();
        obj.put(key, enumName);
        return obj;
    }

    private JsonObject jsonObjectWithValue(Object value) {
        JsonObject obj = new JsonObject();
        obj.setValue(value);
        return obj;
    }

    // -----------------------------------------------------------------
    // Tests for getEnumName()
    // -----------------------------------------------------------------
    @Test
    public void testGetEnumName_EnumNameKey() {
        JsonObject obj = jsonObjectWithEnumName("Enum.name", "RED");
        EnumClassFactory factory = new EnumClassFactory();
        String name = factory.getEnumName(obj);
        assertEquals("RED", name);
    }

    @Test
    public void testGetEnumName_NameKeyWhenEnumNameMissing() {
        JsonObject obj = jsonObjectWithEnumName("name", "GREEN");
        EnumClassFactory factory = new EnumClassFactory();
        String name = factory.getEnumName(obj);
        assertEquals("GREEN", name);
    }

    @Test
    public void testGetEnumName_PrefersEnumNameOverName() {
        JsonObject obj = new JsonObject();
        obj.put("Enum.name", "BLUE");
        obj.put("name", "RED"); // both present – should pick Enum.name
        EnumClassFactory factory = new EnumClassFactory();
        String name = factory.getEnumName(obj);
        assertEquals("BLUE", name);
    }

    @Test
    public void testGetEnumName_ReturnsNullWhenNoKey() {
        JsonObject obj = new JsonObject(); // empty
        EnumClassFactory factory = new EnumClassFactory();
        assertNull(factory.getEnumName(obj));
    }

    // -----------------------------------------------------------------
    // Tests for fromString()
    // -----------------------------------------------------------------
    @Test
    public void testFromString_ValidEnumConstant() {
        EnumClassFactory factory = new EnumClassFactory();
        Enum result = factory.fromString(Color.class, "RED");
        assertSame(Color.RED, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromString_InvalidEnumConstantThrows() {
        EnumClassFactory factory = new EnumClassFactory();
        // Enum.valueOf throws IllegalArgumentException for unknown names
        factory.fromString(Color.class, "PURPLE");
    }

    // -----------------------------------------------------------------
    // Tests for newInstance()
    // -----------------------------------------------------------------
    @Test
    public void testNewInstance_UsesEnumNameField() {
        JsonObject obj = jsonObjectWithEnumName("Enum.name", "GREEN");
        EnumClassFactory factory = new EnumClassFactory();

        Object result = factory.newInstance(Color.class, obj, null);
        assertSame(Color.GREEN, result);
    }

    @Test
    public void testNewInstance_UsesNameFieldWhenEnumNameMissing() {
        JsonObject obj = jsonObjectWithEnumName("name", "BLUE");
        EnumClassFactory factory = new EnumClassFactory();

        Object result = factory.newInstance(Color.class, obj, null);
        assertSame(Color.BLUE, result);
    }

    @Test
    public void testNewInstance_UsesJsonObjectValueWhenNoNameField() {
        JsonObject obj = jsonObjectWithValue("RED");
        EnumClassFactory factory = new EnumClassFactory();

        Object result = factory.newInstance(Color.class, obj, null);
        assertSame(Color.RED, result);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_ValueNotStringThrows() {
        JsonObject obj = jsonObjectWithValue(123); // not a String
        EnumClassFactory factory = new EnumClassFactory();

        factory.newInstance(Color.class, obj, null);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_NonEnumClassThrows() {
        JsonObject obj = jsonObjectWithValue("anything");
        EnumClassFactory factory = new EnumClassFactory();

        // String.class is not an enum – should trigger the first exception path
        factory.newInstance(String.class, obj, null);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_NullEnumNameAndNoValueThrows() {
        JsonObject obj = new JsonObject(); // empty, no name, no value
        EnumClassFactory factory = new EnumClassFactory();

        factory.newInstance(Color.class, obj, null);
    }

    // -----------------------------------------------------------------
    // Additional edge‑case coverage
    // -----------------------------------------------------------------
    @Test
    public void testNewInstance_NameFieldEmptyString() {
        JsonObject obj = jsonObjectWithEnumName("Enum.name", "");
        EnumClassFactory factory = new EnumClassFactory();

        // Empty string is still a valid enum constant name only if such a constant exists;
        // it does not, so we expect an IllegalArgumentException wrapped in JsonIoException.
        try {
            factory.newInstance(Color.class, obj, null);
            fail("Expected JsonIoException due to invalid enum name");
        } catch (JsonIoException e) {
            // The underlying cause should be IllegalArgumentException from Enum.valueOf
            assertTrue(e.getMessage().contains("Unable to load enum"));
        }
    }

    @Test
    public void testGetEnumName_WithNullJsonObject() {
        EnumClassFactory factory = new EnumClassFactory();
        try {
            factory.getEnumName(null);
            fail("Expected NullPointerException when JsonObject is null");
        } catch (NullPointerException expected) {
            // expected – method does not guard against null
        }
    }
}
