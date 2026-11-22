package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /** Simple enum used for all test scenarios. */
    private enum Color {
        RED, GREEN, BLUE
    }

    /**
     * Sub‑class that exposes the protected members of {@link EnumClassFactory}
     * so they can be exercised directly in the test suite.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @Override
        public Enum fromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }

        @Override
        public String getEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    /* --------------------------------------------------------------------- */
    /* newInstance() - happy path tests                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void newInstanceUsesEnumNameKeyWhenPresent() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();
        json.put("Enum.name", "RED");               // key used by getEnumName()
        Object result = factory.newInstance(Color.class, json, null);
        assertEquals(Color.RED, result);
    }

    @Test
    public void newInstanceFallsBackToNameKeyWhenEnumNameMissing() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();
        json.put("name", "GREEN");                  // alternative key
        Object result = factory.newInstance(Color.class, json, null);
        assertEquals(Color.GREEN, result);
    }

    @Test
    public void newInstanceUsesValueWhenNoNameKeysArePresent() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();
        json.setValue("BLUE");                      // value is a plain String
        Object result = factory.newInstance(Color.class, json, null);
        assertEquals(Color.BLUE, result);
    }

    /* --------------------------------------------------------------------- */
    /* newInstance() - error handling                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void newInstanceThrowsWhenClassIsNotAnEnum() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();
        json.put("Enum.name", "RED");

        try {
            factory.newInstance(String.class, json, null);
            fail("Expected JsonIoException because target class is not an enum");
        } catch (JsonIoException ex) {
            assertTrue(ex.getMessage().contains("Unable to load enum"));
        }
    }

    @Test
    public void newInstanceThrowsWhenValueIsNotStringAndNoNamePresent() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();
        json.setValue(123);                         // non‑String value

        try {
            factory.newInstance(Color.class, json, null);
            fail("Expected JsonIoException because value is not a String");
        } catch (JsonIoException ex) {
            assertTrue(ex.getMessage().contains("Unable to instantiate enum"));
        }
    }

    @Test
    public void newInstanceThrowsWhenEnumConstantDoesNotExist() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();
        json.put("Enum.name", "PURPLE");            // not a constant of Color

        try {
            factory.newInstance(Color.class, json, null);
            fail("Expected IllegalArgumentException wrapped in JsonIoException");
        } catch (JsonIoException ex) {
            // Enum.valueOf throws IllegalArgumentException; factory does not catch it,
            // so it propagates as a RuntimeException. We verify the cause.
            assertTrue(ex.getCause() instanceof IllegalArgumentException);
        }
    }

    /* --------------------------------------------------------------------- */
    /* fromString() – direct tests (protected, accessed via subclass)        */
    /* --------------------------------------------------------------------- */

    @Test
    public void fromStringReturnsCorrectEnumConstant() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        Enum result = factory.fromString(Color.class, "GREEN");
        assertEquals(Color.GREEN, result);
    }

    @Test
    public void fromStringThrowsWhenNameIsInvalid() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        try {
            factory.fromString(Color.class, "YELLOW");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (IllegalArgumentException ex) {
            // Expected – Enum.valueOf throws this.
        }
    }

    /* --------------------------------------------------------------------- */
    /* getEnumName() – precedence logic                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void getEnumNamePrefersEnumNameOverName() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();
        json.put("Enum.name", "RED");
        json.put("name", "GREEN");                  // should be ignored
        String name = factory.getEnumName(json);
        assertEquals("RED", name);
    }

    @Test
    public void getEnumNameFallsBackToNameWhenEnumNameMissing() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();
        json.put("name", "BLUE");
        String name = factory.getEnumName(json);
        assertEquals("BLUE", name);
    }

    @Test
    public void getEnumNameReturnsNullWhenNoRelevantKeys() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();
        JsonObject json = new JsonObject();        // empty object
        String name = factory.getEnumName(json);
        assertNull(name);
    }
}
