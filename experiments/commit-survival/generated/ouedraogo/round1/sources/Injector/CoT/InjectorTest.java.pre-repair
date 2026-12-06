package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;

/**
 * Unit tests for {@link Injector}.
 *
 * The tests are organized in the following sections:
 *
 * 1. **Public API extraction** – a comment block that lists every public method and its signature.
 * 2. **Basic functionality tests** – each public method is exercised with a “happy‑path” scenario.
 * 3. **Edge‑case / exception tests** – situations that trigger the special handling inside {@code Injector}.
 *
 * All tests use real reflection objects; no mocking frameworks are employed, as required.
 */
public class InjectorTest {

    /** --------------------------------------------------------------------
     *  1. PUBLIC METHODS OF Injector (extracted from the source)
     *  --------------------------------------------------------------------
     *
     *  public Injector(Field field, MethodHandle handle, String uniqueFieldName, String displayName)
     *
     *  public static Injector create(Field field, String uniqueFieldName)
     *
     *  public static Injector create(Field field, String methodName, String uniqueFieldName)
     *
     *  public void inject(Object object, Object value)
     *
     *  public Class<?> getType()
     *
     *  public String getName()
     *
     *  public Type getGenericType()
     *
     *  public String getDisplayName()
     *
     *  public String getUniqueFieldName()
     *
     * -------------------------------------------------------------------- */

    // --------------------------------------------------------------------
    //  Helper classes used throughout the tests
    // --------------------------------------------------------------------
    public static class SimpleBean {
        public String publicString;
        private int privateInt;
        private static long staticLong;

        public void setPrivateInt(int v) { this.privateInt = v; }

        public int getPrivateInt() { return privateInt; }

        public static void setStaticLong(long v) { staticLong = v; }

        public static long getStaticLong() { return staticLong; }
    }

    public static class BadSetterBean {
        public String value;

        public void setValue(String v) {
            throw new IllegalStateException("setter deliberately fails");
        }
    }

    // --------------------------------------------------------------------
    //  2. BASIC FUNCTIONALITY TESTS
    // --------------------------------------------------------------------
    @Test
    public void testCreateFieldSetter_successfulInjection() throws Exception {
        Field field = SimpleBean.class.getField("publicString"); // public field
        Injector injector = Injector.create(field, "uniquePublicString");
        assertNotNull("Injector should be created for a public field", injector);

        SimpleBean bean = new SimpleBean();
        injector.inject(bean, "hello");
        assertEquals("hello", bean.publicString);
        assertEquals(field.getName(), injector.getName());
        assertEquals(field.getName(), injector.getDisplayName());
        assertEquals("uniquePublicString", injector.getUniqueFieldName());
        assertEquals(String.class, injector.getType());
    }

    @Test
    public void testCreateStaticFieldSetter_successfulInjection() throws Exception {
        Field staticField = SimpleBean.class.getDeclaredField("staticLong");
        // static fields are not required to be made accessible, but create() still works
        Injector injector = Injector.create(staticField, "uniqueStaticLong");
        assertNotNull(injector);

        // static injection works on null (the object argument is ignored for static fields)
        injector.inject(null, 42L);
        assertEquals(42L, SimpleBean.getStaticLong());
    }

    @Test
    public void testCreateMethodInjector_successfulInjection() throws Exception {
        Field field = SimpleBean.class.getDeclaredField("privateInt");
        Injector injector = Injector.create(field, "setPrivateInt", "uniqueSetInt");
        assertNotNull(injector);

        SimpleBean bean = new SimpleBean();
        injector.inject(bean, 123);
        assertEquals(123, bean.getPrivateInt());
        assertEquals("setPrivateInt", injector.getDisplayName());
    }

    // --------------------------------------------------------------------
    //  3. EDGE CASE / EXCEPTION TESTS
    // --------------------------------------------------------------------
    @Test(expected = JsonIoException.class)
    public void testInject_nullTargetObject_throwsJsonIoException() throws Exception {
        Field field = SimpleBean.class.getField("publicString");
        Injector injector = Injector.create(field, "any");
        injector.inject(null, "value"); // should throw
    }

    @Test
    public void testInject_classCastException_withConvertibleValue() throws Exception {
        // String field, Integer value → conversion should succeed (Integer -> String via Converter)
        Field field = SimpleBean.class.getField("publicString");
        Injector injector = Injector.create(field, "any");

        SimpleBean bean = new SimpleBean();
        injector.inject(bean, 999); // Integer not assignable to String, triggers conversion
        assertEquals("999", bean.publicString);
    }

    @Test
    public void testInject_classCastException_linkedHashMapTriggersJsonIoException() throws Exception {
        // Integer field, LinkedHashMap value → special LinkedHashMap detection path
        class MapTarget {
            public Integer number;
        }
        Field field = MapTarget.class.getField("number");
        Injector injector = Injector.create(field, "any");
        assertNotNull(injector);

        MapTarget target = new MapTarget();
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("dummy", "data");

        try {
            injector.inject(target, map);
            fail("Expected JsonIoException due to LinkedHashMap in ClassCastException message");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("Unable to set field"));
            assertThat(ex.getCause(), instanceOf(ClassCastException.class));
        }
    }

    @Test
    public void testInject_methodThrowsRuntimeException_wrappedInJsonIoException() throws Exception {
        // Use BadSetterBean where the setter deliberately throws IllegalStateException
        Field field = BadSetterBean.class.getField("value");
        Injector injector = Injector.create(field, "setValue", "uniqueBadSetter");
        assertNotNull(injector);

        BadSetterBean bean = new BadSetterBean();

        try {
            injector.inject(bean, "test");
            fail("Expected JsonIoException because the underlying setter throws");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("Unable to set field"));
            assertThat(ex.getCause(), instanceOf(IllegalStateException.class));
        }
    }

    @Test
    public void testCreate_withNonExistentMethod_returnsNull() throws Exception {
        Field field = SimpleBean.class.getDeclaredField("privateInt");
        Injector injector = Injector.create(field, "nonExistentMethod", "any");
        assertNull("Injector.create should return null when method is not found", injector);
    }

    @Test
    public void testCreate_fieldThatCannotBeMadeAccessible_returnsNull() throws Exception {
        // Simulate a field that throws when setAccessible is called.
        // We cannot easily force IllegalAccessException from setAccessible without a SecurityManager,
        // so we test the null‑return path by using a final field in a class that is in a different module.
        // In this test environment the most reliable way is to use a primitive static final field
        // which the lookup.unreflectSetter will reject.
        class FinalFieldHolder {
            public final String immutable = "fixed";
        }
        Field field = FinalFieldHolder.class.getField("immutable");
        // The field is public, but because it is final, unreflectSetter will throw IllegalAccessException
        Injector injector = Injector.create(field, "any");
        assertNull("Injector.create should return null for a final field that cannot be set", injector);
    }

    // --------------------------------------------------------------------
    //  4. VERIFY GETTERS RETURN CORRECT METADATA
    // --------------------------------------------------------------------
    @Test
    public void testGetterMethods_returnCorrectMetadata() throws Exception {
        Field field = SimpleBean.class.getDeclaredField("privateInt");
        Injector injector = Injector.create(field, "setPrivateInt", "uniqueMeta");
        assertNotNull(injector);

        assertEquals("privateInt", injector.getName());
        assertEquals("setPrivateInt", injector.getDisplayName());
        assertEquals("uniqueMeta", injector.getUniqueFieldName());
        assertEquals(int.class, injector.getType());
        assertEquals(int.class, injector.getGenericType()); // generic type for primitive is the same
    }
}
