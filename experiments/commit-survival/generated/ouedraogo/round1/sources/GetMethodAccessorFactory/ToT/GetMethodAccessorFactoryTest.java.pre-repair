package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link GetMethodAccessorFactory}.
 *
 * <p>Three “experts” contributed the following scenarios:</p>
 *
 * <ul>
 *   <li><b>Expert 1</b> – verifies that the factory builds a method accessor that uses the
 *       conventional {@code getXxx()} name when no non‑standard getter is supplied.</li>
 *   <li><b>Expert 2</b> – verifies that a custom getter name supplied via the
 *       {@code nonStandardGetters} map is honoured.</li>
 *   <li><b>Expert 3</b> – probes the private static {@code createGetterName} utility directly
 *       (via reflection) for normal, edge‑case and error conditions.</li>
 * </ul>
 *
 * <p>All tests construct real objects; no mocking or subclassing of library types is performed.</p>
 */
public class GetMethodAccessorFactoryTest {

    // -------------------------------------------------------------------------
    // Helper classes used by the tests
    // -------------------------------------------------------------------------

    /** Simple POJO with a standard getter. */
    public static class StandardBean {
        private String name;

        public String getName() {
            return name;
        }
    }

    /** POJO that deliberately uses a non‑standard getter name. */
    public static class NonStandardBean {
        private int count;

        // Non‑standard getter name
        public int retrieveCount() {
            return count;
        }
    }

    /** POJO with an already‑capitalised field name (edge case for capitalization). */
    public static class CapitalisedBean {
        private String URL;

        public String getURL() {
            return URL;
        }
    }

    // -------------------------------------------------------------------------
    // Test 1 – standard getter name generation
    // -------------------------------------------------------------------------

    @Test
    public void expert1_buildAccessor_usesStandardGetterWhenNoOverride() throws Exception {
        // Arrange
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = StandardBean.class.getDeclaredField("name");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "stdBean_name";

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert
        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor must represent a method", accessor.isMethod());
        // Expected conventional getter name: getName
        assertEquals("Method name should follow JavaBean convention",
                "getName", accessor.getFieldOrMethodName());
        // The unique field name supplied must be preserved
        assertEquals("Unique field name must be stored unchanged",
                uniqueFieldName, accessor.getUniqueFieldName());
    }

    // -------------------------------------------------------------------------
    // Test 2 – non‑standard getter name supplied via map
    // -------------------------------------------------------------------------

    @Test
    public void expert2_buildAccessor_usesNonStandardGetterFromMap() throws Exception {
        // Arrange
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = NonStandardBean.class.getDeclaredField("count");
        // Build the map: Class -> (fieldName -> customGetterName)
        Map<String, String> fieldToGetter = new HashMap<>();
        fieldToGetter.put("count", "retrieveCount");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(NonStandardBean.class, fieldToGetter);
        String uniqueFieldName = "nonStdBean_count";

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert
        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertEquals("retrieveCount", accessor.getFieldOrMethodName());
        assertEquals(uniqueFieldName, accessor.getUniqueFieldName());
    }

    // -------------------------------------------------------------------------
    // Test 3 – private static createGetterName logic
    // -------------------------------------------------------------------------

    @Test
    public void expert3_createGetterName_capitalisesFirstCharacter() throws Exception {
        // Arrange
        String fieldName = "value";

        // Use reflection to make the private static method accessible
        java.lang.reflect.Method method = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        method.setAccessible(true);

        // Act
        String getterName = (String) method.invoke(null, fieldName);

        // Assert
        assertEquals("getValue", getterName);
    }

    @Test
    public void expert3_createGetterName_alreadyCapitalisedField() throws Exception {
        // Arrange
        String fieldName = "URL";

        java.lang.reflect.Method method = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        method.setAccessible(true);

        // Act
        String getterName = (String) method.invoke(null, fieldName);

        // Assert
        // First character is already upper‑case, so result should be "getURL"
        assertEquals("getURL", getterName);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void expert3_createGetterName_emptyFieldName_throwsException() throws Exception {
        // Arrange
        String empty = "";

        java.lang.reflect.Method method = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        method.setAccessible(true);

        // Act – should throw StringIndexOutOfBoundsException because charAt(0) is illegal
        method.invoke(null, empty);
    }

    // -------------------------------------------------------------------------
    // Additional sanity check – ensure that the accessor actually calls the method
    // -------------------------------------------------------------------------

    @Test
    public void expert1_accessor_retrievesValueViaMethod() throws Exception {
        // Arrange
        StandardBean bean = new StandardBean();
        java.lang.reflect.Field field = StandardBean.class.getDeclaredField("name");
        // Set the private field directly to simulate a populated bean
        field.setAccessible(true);
        field.set(bean, "testName");

        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "stdBean_name");

        // Act
        Object retrieved = accessor.retrieve(bean);

        // Assert
        assertEquals("The accessor should invoke getName() and return the field value",
                "testName", retrieved);
    }
}
