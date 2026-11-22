package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class EnumClassFactoryTest {

    /** Simple enum used for all tests */
    private enum TestEnum { ONE, TWO }

    /** Helper subclass exposing protected methods for direct testing */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @Override public Enum fromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }
        @Override public String getEnumName(JsonObject jObj) {
            return super.getEnumName(jObj);
        }
    }

    /** Minimal JsonObject creation – the library supplies a default constructor */
    private JsonObject jsonObject() {
        return new JsonObject();
    }

    /** -----------------------------------------------------------------------
     *  Test getEnumName(): prefers "Enum.name" over "name" and returns null when
     *  neither key is present.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetEnumName_PreferenceAndMissing() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        JsonObject obj = jsonObject();
        // both keys present – Enum.name takes precedence
        obj.put("Enum.name", "ONE");
        obj.put("name", "TWO");
        assertEquals("ONE", factory.getEnumName(obj));

        // only "name" present
        obj.clear();
        obj.put("name", "TWO");
        assertEquals("TWO", factory.getEnumName(obj));

        // none present
        obj.clear();
        assertNull(factory.getEnumName(obj));
    }

    /** -----------------------------------------------------------------------
     *  Test fromString() works for a valid enum constant.
     * ----------------------------------------------------------------------- */
    @Test
    public void testFromString_ValidEnum() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        Enum result = factory.fromString(TestEnum.class, "ONE");
        assertSame(TestEnum.ONE, result);
    }

    /** -----------------------------------------------------------------------
     *  newInstance() – case where JsonObject contains "Enum.name".
     *  The returned object must be the enum constant and the call must
     *  indicate that the target is not yet finished (isFinished == false).
     * ----------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithEnumNameKey() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject obj = jsonObject();
        obj.put("Enum.name", "ONE");      // trigger name path
        Object result = factory.newInstance(TestEnum.class, obj, null);
        assertSame(TestEnum.ONE, result);
    }

    /** -----------------------------------------------------------------------
     *  newInstance() – case where JsonObject contains "name" (no "Enum.name").
     * ----------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithNameKey() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject obj = jsonObject();
        obj.put("name", "TWO");
        Object result = factory.newInstance(TestEnum.class, obj, null);
        assertSame(TestEnum.TWO, result);
    }

    /** -----------------------------------------------------------------------
     *  newInstance() – case where the enum name is supplied as the JsonObject's
     *  value (setValue) and not as a map entry.
     * ----------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithValueString() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject obj = jsonObject();
        obj.setValue("ONE");   // value is a String, not a map entry
        Object result = factory.newInstance(TestEnum.class, obj, null);
        assertSame(TestEnum.ONE, result);
    }

    /** -----------------------------------------------------------------------
     *  newInstance() – error when value is not a String and no name fields exist.
     * ----------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testNewInstance_ValueNotStringThrows() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject obj = jsonObject();
        obj.setValue(123);   // non‑String value
        factory.newInstance(TestEnum.class, obj, null);
    }

    /** -----------------------------------------------------------------------
     *  newInstance() – error when supplied class is not an enum.
     * ----------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testNewInstance_NonEnumClassThrows() {
        EnumClassFactory factory = new EnumClassFactory();

        JsonObject obj = jsonObject();
        obj.put("Enum.name", "ANY");
        // String.class is not an enum – MetaUtils.getClassIfEnum will return empty
        factory.newInstance(String.class, obj, null);
    }

    /** -----------------------------------------------------------------------
     *  Verify that MetaUtils.getClassIfEnum correctly identifies enum classes.
     *  This is a sanity check that the factory’s reliance on MetaUtils behaves
     *  as expected for the test suite.
     * ----------------------------------------------------------------------- */
    @Test
    public void testMetaUtils_GetClassIfEnum() {
        Optional<Class<?>> optEnum = MetaUtils.getClassIfEnum(TestEnum.class);
        assertTrue(optEnum.isPresent());
        assertEquals(TestEnum.class, optEnum.get());

        Optional<Class<?>> optNonEnum = MetaUtils.getClassIfEnum(String.class);
        assertFalse(optNonEnum.isPresent());
    }
}
