package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.Resolver;


import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;

/**
 * Test suite for {@link EnumClassFactory}.
 *
 * <p><strong>Public methods of {@code EnumClassFactory}</strong></p>
 * <ul>
 *   <li>{@code Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)}</li>
 *   <li>{@code Enum fromString(Class<?> c, String s)} (protected, accessed via reflection)</li>
 *   <li>{@code String getEnumName(JsonObject jObj)} (protected, accessed via reflection)</li>
 * </ul>
 *
 * The tests cover:
 * <ul>
 *   <li>normal creation from {@code Enum.name} or {@code name} field</li>
 *   <li>creation from the {@code JsonObject} value when no name field is present</li>
 *   <li>error handling when the supplied class is not an enum</li>
 *   <li>error handling for unsupported value types</li>
 *   <li>invalid enum name strings (expect {@code IllegalArgumentException})</li>
 *   <li>edge‑case handling of {@code getEnumName}</li>
 * </ul>
 */
public class EnumClassFactoryTest {

    /** Simple enum used for all test scenarios. */
    private enum Color {
        RED, GREEN, BLUE
    }

    /** Helper to obtain a non‑null {@link Resolver} instance without mocking. */
    private static Resolver getResolver() {
        // JsonReader creates its own concrete Resolver implementation.
        JsonReader reader = new JsonReader(new ByteArrayInputStream(new byte[0]), new ReadOptions());
        return reader.getResolver();
    }

    /** Helper to invoke protected methods via reflection. */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        java.lang.reflect.Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* --------------------------------------------------------------
     * Tests for public method newInstance(...)
     * -------------------------------------------------------------- */

    @Test
    public void testNewInstance_WithEnumNameField_ReturnsEnumConstant() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject();
        // put the key that EnumClassFactory looks for first: "Enum.name"
        jObj.put("Enum.name", "GREEN");

        Object result = factory.newInstance(Color.class, jObj, getResolver());

        assertTrue(result instanceof Color);
        assertEquals(Color.GREEN, result);
    }

    @Test
    public void testNewInstance_WithLegacyNameField_ReturnsEnumConstant() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject();
        // only the legacy "name" key is present
        jObj.put("name", "BLUE");

        Object result = factory.newInstance(Color.class, jObj, getResolver());

        assertTrue(result instanceof Color);
        assertEquals(Color.BLUE, result);
    }

    @Test
    public void testNewInstance_WithValueStringWhenNoNameField_ReturnsEnumConstant() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject();
        // No name fields; set the raw value instead.
        jObj.setValue("RED");

        Object result = factory.newInstance(Color.class, jObj, getResolver());

        assertTrue(result instanceof Color);
        assertEquals(Color.RED, result);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_WithNonEnumClass_ThrowsException() {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "ANY");

        // String.class is not an enum → should throw JsonIoException
        factory.newInstance(String.class, jObj, getResolver());
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_WithUnsupportedValueType_ThrowsException() {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject();
        // No name fields; set a non‑String value
        jObj.setValue(12345);

        factory.newInstance(Color.class, jObj, getResolver());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNewInstance_WithInvalidEnumName_PropagatesIllegalArgumentException() {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "PURPLE"); // not a valid constant

        // Enum.valueOf will throw IllegalArgumentException which is not caught
        factory.newInstance(Color.class, jObj, getResolver());
    }

    /* --------------------------------------------------------------
     * Tests for protected method fromString(...)
     * -------------------------------------------------------------- */

    @Test
    public void testFromString_ValidName_ReturnsEnum() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();
        Enum result = (Enum) invokeProtected(factory, "fromString",
                new Class[]{Class.class, String.class}, Color.class, "RED");
        assertEquals(Color.RED, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFromString_InvalidName_ThrowsIllegalArgumentException() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();
        // This should throw IllegalArgumentException from Enum.valueOf
        invokeProtected(factory, "fromString",
                new Class[]{Class.class, String.class}, Color.class, "YELLOW");
    }

    /* --------------------------------------------------------------
     * Tests for protected method getEnumName(...)
     * -------------------------------------------------------------- */

    @Test
    public void testGetEnumName_PrefersEnumNameKey() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject();
        jObj.put("Enum.name", "GREEN");
        jObj.put("name", "RED"); // should be ignored because Enum.name takes precedence

        String name = (String) invokeProtected(factory, "getEnumName",
                new Class[]{JsonObject.class}, jObj);
        assertEquals("GREEN", name);
    }

    @Test
    public void testGetEnumName_UsesLegacyNameWhenEnumNameMissing() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject();
        jObj.put("name", "BLUE");

        String name = (String) invokeProtected(factory, "getEnumName",
                new Class[]{JsonObject.class}, jObj);
        assertEquals("BLUE", name);
    }

    @Test
    public void testGetEnumName_ReturnsNullWhenNoNamePresent() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();
        JsonObject jObj = new JsonObject(); // empty

        String name = (String) invokeProtected(factory, "getEnumName",
                new Class[]{JsonObject.class}, jObj);
        assertNull(name);
    }
}
