package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link GetMethodAccessorFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of public method signatures.</li>
 *   <li>Standard getter name generation.</li>
 *   <li>Usage of a non‑standard getter name supplied via the {@code nonStandardGetters} map.</li>
 *   <li>Behaviour when the field name already starts with an uppercase character.</li>
 *   <li>Null handling for the {@code field} and {@code uniqueFieldName} parameters.</li>
 * </ul>
 */
public class GetMethodAccessorFactoryTest {

    /**
     * Public methods of {@link GetMethodAccessorFactory} (including inherited default methods):
     *
     * <pre>
     * public Accessor buildAccessor(Field field,
     *                               Map<Class<?>, Map<String, String>> nonStandardGetters,
     *                               String uniqueFieldName)
     *
     * public default String getPossibleMethodName(Map<Class<?>, Map<String, String>> nonStandardGetters,
     *                                            Class<?> clazz,
     *                                            String fieldName)
     * </pre>
     *
     * The private helper {@code createGetterName(String)} is exercised indirectly via {@code buildAccessor}.
     */

    /* --------------------------------------------------------------------- */
    /* Helper bean classes used in the tests                                 */
    /* --------------------------------------------------------------------- */

    /** Simple bean with a normal‑casing field. */
    static class SampleBean {
        public int value;
        public String URL; // field that already starts with an uppercase character
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    /**
     * Verify that when no non‑standard getter mapping is supplied,
     * {@code buildAccessor} creates an accessor that refers to the
     * conventional getter name (e.g. {@code getValue}).
     */
    @Test
    public void testBuildAccessorUsesStandardGetter() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = SampleBean.class.getField("value");
        Map<Class<?>, Map<String, String>> nonStandard = Collections.emptyMap();
        String uniqueName = "uniqueStandard";

        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueName);

        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should follow JavaBean convention",
                "getValue", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved",
                uniqueName, accessor.getUniqueFieldName());
    }

    /**
     * Verify that a custom getter name supplied via {@code nonStandardGetters}
     * overrides the default naming convention.
     */
    @Test
    public void testBuildAccessorUsesNonStandardGetter() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = SampleBean.class.getField("value");

        // Build a map that tells the factory to use "customGet" for the "value" field.
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customGet");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(SampleBean.class, fieldMap);

        String uniqueName = "uniqueCustom";

        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueName);

        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be the one supplied in nonStandardGetters",
                "customGet", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved",
                uniqueName, accessor.getUniqueFieldName());
    }

    /**
     * Verify that a field whose name already starts with an uppercase character
     * results in a getter name that does **not** duplicate the uppercase transformation.
     * Example: field {@code URL} → getter {@code getURL}.
     */
    @Test
    public void testBuildAccessorWithUppercaseFieldName() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = SampleBean.class.getField("URL");
        Map<Class<?>, Map<String, String>> nonStandard = Collections.emptyMap();

        Accessor accessor = factory.buildAccessor(field, nonStandard, null);

        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Getter for already‑uppercase field should be getURL",
                "getURL", accessor.getFieldOrMethodName());
        assertNull("Unique field name was passed as null, accessor should report null",
                accessor.getUniqueFieldName());
    }

    /**
     * Passing a {@code null} {@code Field} should result in a {@link NullPointerException}
     * because the implementation dereferences {@code field.getName()} without a check.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildAccessorNullFieldThrowsException() {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        // Intentionally pass null for the field parameter.
        factory.buildAccessor(null, Collections.emptyMap(), "anyName");
    }

    /**
     * Verify that a {@code null} {@code uniqueFieldName} does not cause a failure.
     * The accessor should still be created and return {@code null} for
     * {@link Accessor#getUniqueFieldName()}.
     */
    @Test
    public void testBuildAccessorNullUniqueFieldName() throws Exception {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Field field = SampleBean.class.getField("value");
        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), null);

        assertNotNull("Accessor should be created even when uniqueFieldName is null", accessor);
        assertNull("Accessor#getUniqueFieldName() should return null when null was supplied",
                accessor.getUniqueFieldName());
        assertEquals("Method name should still follow standard convention",
                "getValue", accessor.getFieldOrMethodName());
    }
}
