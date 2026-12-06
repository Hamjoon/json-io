package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Injector_create_2_Test {

    private static Field nameField;

    private static Field secretField;

    private static Field testClassValueField;

    /**
     * Simple bean used for the original explicit tests.
     */
    private static class SampleBean {

        private String name;

        // public setter – matches the field type (String)
        public void setName(String name) {
            this.name = name;
        }

        // private setter – used to provoke IllegalAccessException
        @SuppressWarnings("unused")
        private void setSecret(String secret) {
        }
    }

    /**
     * Additional bean used for the JSON‑driven tests.
     */
    private static class TestClass {

        private String value;

        // public setter that matches the field type (String)
        public void setValue(String value) {
            this.value = value;
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        // Fields for the original explicit tests
        nameField = SampleBean.class.getDeclaredField("name");
        // same field, different method visibility
        secretField = SampleBean.class.getDeclaredField("name");
        // Field for the JSON‑driven tests
        testClassValueField = TestClass.class.getDeclaredField("value");
    }

    /**
     * Provides arguments for the {@code create_validInjector} group.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>the {@link Field} to inject into,</li>
     *   <li>the name of the setter method,</li>
     *   <li>the unique field name string.</li>
     * </ul>
     * The expectation for all rows is that a non‑null {@link Injector} is returned.
     * </p>
     */
    private static Stream<Arguments> validInjectorProvider() {
        return Stream.of(Arguments.of(testClassValueField, "setValue", "unique1"));
    }

    /**
     * Provides arguments for the {@code create_noSuchMethod} group.
     *
     * <p>All rows are expected to result in {@code null} because the method name does not
     * correspond to a suitable instance method.</p>
     */
    private static Stream<Arguments> noSuchMethodProvider() {
        return Stream.of(Arguments.of(testClassValueField, "nonExistentMethod", "unique2"));
    }

    /**
     * Verify that a valid setter method results in a non‑null {@link Injector}
     * and that its public accessor methods expose the expected values.
     */
    @Test
    void testCreateSuccess() {
        // GIVEN
        String methodName = "setName";
        String uniqueFieldName = "uniqueName";
        // WHEN
        Injector injector = Injector.create(nameField, methodName, uniqueFieldName);
        // THEN
        assertNotNull(injector, "Injector should be created when the method exists and is accessible");
        assertEquals(methodName, injector.getDisplayName(), "Display name should be the method name supplied to the factory");
        assertEquals(uniqueFieldName, injector.getUniqueFieldName(), "Unique field name should be stored unchanged");
        assertEquals(nameField.getName(), injector.getName(), "Injector#getName() should return the underlying field name");
        assertEquals(nameField.getType(), injector.getType(), "Injector#getType() should return the field's type");
        assertEquals(nameField.getGenericType(), injector.getGenericType(), "Injector#getGenericType() should match the field's generic type");
    }

    /**
     * Verify that when the requested method does not exist, the factory returns {@code null}
     * rather than throwing an exception.
     */
    @Test
    void testCreateMethodNotFound() {
        // GIVEN
        String nonExistentMethod = "doesNotExist";
        String uniqueFieldName = "uniqueName";
        // WHEN
        Injector injector = Injector.create(nameField, nonExistentMethod, uniqueFieldName);
        // THEN
        assertNull(injector, "Injector should be null when the method cannot be found");
    }

    /**
     * Verify that a method that exists but is not accessible (private) also results in {@code null}.
     * This exercises the IllegalAccessException path inside the factory.
     */
    @Test
    void testCreateIllegalAccess() {
        // GIVEN
        String privateMethod = "setSecret";
        String uniqueFieldName = "uniqueSecret";
        // WHEN
        Injector injector = Injector.create(secretField, privateMethod, uniqueFieldName);
        // THEN
        assertNull(injector, "Injector should be null when the method exists but is not accessible");
    }

    /**
     * Parameterized test that asserts a valid {@link Injector} is created.
     *
     * @param field            the field to be injected
     * @param methodName       the setter method name
     * @param uniqueFieldName  the unique identifier used by the injector
     */
    @ParameterizedTest(name = "[{index}] validInjector – field={0}, method={1}")
    @MethodSource("validInjectorProvider")
    void testCreateValidInjector(Field field, String methodName, String uniqueFieldName) {
        // WHEN
        Injector injector = Injector.create(field, methodName, uniqueFieldName);
        // THEN
        assertNotNull(injector, "Injector should be created for a public setter with matching signature");
        assertEquals(methodName, injector.getDisplayName(), "Display name must match the supplied method name");
        assertEquals(uniqueFieldName, injector.getUniqueFieldName(), "Unique field name must be stored unchanged");
        assertEquals(field.getName(), injector.getName(), "Injector#getName() must return the underlying field name");
        assertEquals(field.getType(), injector.getType(), "Injector#getType() must return the field's type");
        assertEquals(field.getGenericType(), injector.getGenericType(), "Injector#getGenericType() must match the field's generic type");
    }

    /**
     * Parameterized test that verifies the factory returns {@code null}
     * when the requested method cannot be found.
     *
     * @param field            the field to be injected
     * @param methodName       a non‑existent method name
     * @param uniqueFieldName  the unique identifier (irrelevant for this case)
     */
    @ParameterizedTest(name = "[{index}] noSuchMethod – field={0}, method={1}")
    @MethodSource("noSuchMethodProvider")
    void testCreateNoSuchMethod(Field field, String methodName, String uniqueFieldName) {
        // WHEN
        Injector injector = Injector.create(field, methodName, uniqueFieldName);
        // THEN
        assertNull(injector, "Injector should be null when the method cannot be located");
    }
}
