package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EnumClassFactory}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal enum reconstruction using the {@code "Enum.name"} JSON key.</li>
 *   <li>Fallback to the {@code "name"} JSON key when {@code "Enum.name"} is absent.</li>
 *   <li>Using the {@code JsonObject} value (set via {@code setValue}) when no name keys exist.</li>
 *   <li>Correct handling of non‑enum target classes – an exception must be thrown.</li>
 *   <li>Invalid value types (non‑String) – an exception must be thrown.</li>
 *   <li>Invalid enum constant names – the underlying {@code Enum.valueOf} throws {@code IllegalArgumentException}.</li>
 *   <li>Priority of {@code "Enum.name"} over {@code "name"} when both are present.</li>
 * </ul>
 *
 * <p>Only the public API shown in the supplied source is used; no mocking or subclassing of library
 * abstract types is performed. The {@code Resolver} argument is not required for the current
 * implementation and therefore {@code null} is safely passed.</p>
 */
public class EnumClassFactoryTest {

    /** Simple enum used for all test scenarios. */
    private enum TestEnum { ALPHA, BETA, GAMMA }

    private final EnumClassFactory factory = new EnumClassFactory();

    /**
     * Helper that creates a fresh {@link JsonObject} and populates it with the supplied
     * key/value pairs.
     */
    private JsonObject jsonObject(Object... keyValues) {
        JsonObject obj = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            obj.put(keyValues[i], keyValues[i + 1]);
        }
        return obj;
    }

    @Test
    public void newInstance_usesEnumNameKey() {
        JsonObject json = jsonObject("Enum.name", "ALPHA");
        Object result = factory.newInstance(TestEnum.class, json, null);
        assertEquals(TestEnum.ALPHA, result);
    }

    @Test
    public void newInstance_usesNameKeyWhenEnumNameMissing() {
        JsonObject json = jsonObject("name", "BETA");
        Object result = factory.newInstance(TestEnum.class, json, null);
        assertEquals(TestEnum.BETA, result);
    }

    @Test
    public void newInstance_usesValueWhenNoNameKeysPresent() {
        JsonObject json = new JsonObject();
        json.setValue("GAMMA");                 // no "Enum.name" nor "name"
        Object result = factory.newInstance(TestEnum.class, json, null);
        assertEquals(TestEnum.GAMMA, result);
    }

    @Test
    public void newInstance_prefersEnumNameOverNameKey() {
        JsonObject json = jsonObject("Enum.name", "ALPHA", "name", "BETA");
        Object result = factory.newInstance(TestEnum.class, json, null);
        // "Enum.name" must win, even though "name" also exists.
        assertEquals(TestEnum.ALPHA, result);
    }

    @Test(expected = JsonIoException.class)
    public void newInstance_nonEnumClassThrowsException() {
        JsonObject json = jsonObject("Enum.name", "ALPHA");
        // String.class is not an enum → ClassUtilities.getClassIfEnum returns null → exception.
        factory.newInstance(String.class, json, null);
    }

    @Test(expected = JsonIoException.class)
    public void newInstance_invalidValueTypeThrowsException() {
        JsonObject json = new JsonObject();
        json.setValue(123);                     // value is Integer, not String
        factory.newInstance(TestEnum.class, json, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void newInstance_unknownEnumConstantThrowsIllegalArgumentException() {
        JsonObject json = jsonObject("Enum.name", "UNKNOWN");
        // Enum.valueOf will throw IllegalArgumentException for an unknown constant name.
        factory.newInstance(TestEnum.class, json, null);
    }
}
