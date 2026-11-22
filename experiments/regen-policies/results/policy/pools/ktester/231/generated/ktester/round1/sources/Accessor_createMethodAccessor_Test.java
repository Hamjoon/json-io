package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Accessor_createMethodAccessor_Test {

    /**
     * The {@link Field} instance representing {@code TestBean.value}.
     */
    private Field testField;

    /**
     * Unique field name used when constructing the {@link Accessor}.
     */
    private String uniqueFieldName;

    /**
     * Simple bean used in the original test (kept for compatibility).
     */
    public static class // <-- made public so MethodHandles.publicLookup can see it
    TestBean {

        private String value;

        public TestBean(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Bean that contains a variety of fields and methods for the JSON cases.
     */
    static class TestClass {

        // public String field
        public String name;

        // public int field (primitive)
        public int age;

        // public Integer wrapper field
        public Integer ageObj;

        // private String field
        private String privateName;

        public TestClass() {
        }

        public String getName() {
            return name;
        }

        private String getPrivateName() {
            return privateName;
        }

        public static String staticGetName() {
            return "static";
        }

        public String getNameWithParam(String p) {
            return name + p;
        }

        public int getAge() {
            // matches primitive int field
            return age;
        }

        public String getAgePrimitive() {
            // returns String – mismatch for int field
            return Integer.toString(age);
        }

        public String getAgePrimitiveInt() {
            // returns primitive int – mismatch for Integer field
            return Integer.toString(age);
        }

        public int getAgePrimitiveInt2() {
            // returns primitive int – used for Integer field mismatch
            return age;
        }
    }

    /**
     * Superclass providing a method that will be inherited.
     */
    static class SuperClass {

        public String getName() {
            return "super";
        }
    }

    /**
     * Subclass that inherits {@code getName()} from {@link SuperClass}.
     */
    static class SubClass extends SuperClass {

        // field declared in subclass
        public String inheritedName;
    }

    /**
     * Interface defining a getter.
     */
    interface MyInterface {

        String getInterfaceValue();
    }

    /**
     * Concrete class implementing {@link MyInterface}.
     */
    static class ImplClass implements MyInterface {

        public String interfaceValue;

        @Override
        public String getInterfaceValue() {
            return interfaceValue;
        }
    }

    /**
     * Simple data holder used by the parameterised tests.
     */
    static final class TestCase {

        final String group;

        final Field field;

        final String methodName;

        final String uniqueFieldName;

        final boolean expectNonNull;

        final String description;

        TestCase(String group, Field field, String methodName, String uniqueFieldName, boolean expectNonNull, String description) {
            this.group = group;
            this.field = field;
            this.methodName = methodName;
            this.uniqueFieldName = uniqueFieldName;
            this.expectNonNull = expectNonNull;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        // Obtain the private field "value" from TestBean via reflection.
        testField = TestBean.class.getDeclaredField("value");
        // Ensure the field is accessible – Accessor works with the Field object itself,
        // not its accessibility flag.
        testField.setAccessible(true);
        // A deterministic unique name for the accessor; the actual value is not important
        // for the behaviour under test.
        uniqueFieldName = "uniqueTestField";
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to aid garbage collection and avoid cross‑test contamination.
        testField = null;
        uniqueFieldName = null;
    }

    /**
     * Successful accessor creation cases.
     */
    static Stream<TestCase> successfulCases() throws NoSuchFieldException {
        return Stream.of(// public String field + matching getter
        new TestCase("Successful accessor creation", TestClass.class.getDeclaredField("name"), "getName", "uniqueName", true, "Valid public instance method matching the field type exists"), // same as above but uniqueFieldName == null
        new TestCase("Successful accessor creation", TestClass.class.getDeclaredField("name"), "getName", null, true, "uniqueFieldName may be null"), // primitive int field + matching getter
        new TestCase("Primitive field type handling", TestClass.class.getDeclaredField("age"), "getAge", null, true, "Public instance method returns primitive int matching the primitive int field"), // inheritance – method defined in superclass
        new TestCase("Inheritance and interface method handling", SubClass.class.getDeclaredField("inheritedName"), "getName", "any", true, "Method is defined in a superclass; inherited method should be found"), // interface implementation
        new TestCase("Inheritance and interface method handling", ImplClass.class.getDeclaredField("interfaceValue"), "getInterfaceValue", "any", true, "Method is declared in an interface and implemented in the concrete class"), // empty unique field name
        new TestCase("Unique field name edge cases", TestClass.class.getDeclaredField("name"), "getName", "", true, "uniqueFieldName is an empty string; should be preserved"));
    }

    /**
     * Cases that must return {@code null} (invalid parameters, method not found, etc.).
     */
    static Stream<TestCase> nullReturningCases() throws NoSuchFieldException {
        return Stream.of(// null field
        new TestCase("Null or invalid parameters", null, "getName", "any", false, "field is null"), // null methodName
        new TestCase("Null or invalid parameters", TestClass.class.getDeclaredField("name"), null, "any", false, "methodName is null"), // empty methodName
        new TestCase("Null or invalid parameters", TestClass.class.getDeclaredField("name"), "", "any", false, "methodName is empty"), // non‑existent method
        new TestCase("Method not found or inaccessible", TestClass.class.getDeclaredField("name"), "nonExistentMethod", "any", false, "Method name does not exist"), // private method (cannot be accessed via publicLookup)
        new TestCase("Method not found or inaccessible", TestClass.class.getDeclaredField("privateName"), "getPrivateName", "any", false, "Method is private"), // static method – findVirtual expects instance method
        new TestCase("Method not found or inaccessible", TestClass.class.getDeclaredField("name"), "staticGetName", "any", false, "Method is static"), // method with parameter – signature mismatch
        new TestCase("Method not found or inaccessible", TestClass.class.getDeclaredField("name"), "getNameWithParam", "any", false, "Method exists but takes a parameter"), // return type mismatch: field int, method returns String
        new TestCase("Return type mismatch", TestClass.class.getDeclaredField("age"), "getName", "any", false, "Field type is int but method returns String"), // return type mismatch: field Integer, method returns primitive int
        new TestCase("Return type mismatch", TestClass.class.getDeclaredField("ageObj"), "getAgePrimitiveInt2", "any", false, "Field type is Integer wrapper but method returns primitive int"), // whitespace‑only method name
        new TestCase("Invalid method name whitespace", TestClass.class.getDeclaredField("name"), "   ", "any", false, "methodName consists only of whitespace"), // non‑identifier method name
        new TestCase("Invalid method name whitespace", TestClass.class.getDeclaredField("name"), "123invalid", "any", false, "methodName is not a valid Java identifier"));
    }

    @Test
    void testCreateMethodAccessor_successfulCreation() {
        // GIVEN – a public getter method that matches the field type.
        String methodName = "getValue";
        // WHEN – the accessor is created.
        Accessor accessor = Accessor.createMethodAccessor(testField, methodName, uniqueFieldName);
        // THEN – a non‑null accessor is returned with the expected properties.
        assertNotNull(accessor, "Accessor should not be null when method exists");
        assertTrue(accessor.isMethod(), "Accessor should be flagged as a method accessor");
        assertTrue(accessor.isPublic(), "Accessor should be flagged as public");
        assertEquals(methodName, accessor.getFieldOrMethodName(), "Accessor should store the supplied method name");
        assertEquals(uniqueFieldName, accessor.getUniqueFieldName(), "Accessor should store the supplied unique field name");
        assertEquals(testField.getType(), accessor.getFieldType(), "Accessor should report the correct field type");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should be non‑null for a valid method");
    }

    @Test
    void testCreateMethodAccessor_methodNotFound_returnsNull() {
        // GIVEN – a method name that does NOT exist on TestBean.
        String nonexistentMethod = "nonexistentGetter";
        // WHEN – the accessor creation is attempted.
        Accessor accessor = Accessor.createMethodAccessor(testField, nonexistentMethod, uniqueFieldName);
        // THEN – the factory should return null rather than throwing.
        assertNull(accessor, "Accessor should be null when the method cannot be found");
    }

    @ParameterizedTest(name = "[{index}] {0.group}: {0.description}")
    @MethodSource({ "successfulCases", "nullReturningCases" })
    void testCreateMethodAccessor(TestCase tc) {
        // GIVEN – the parameters defined in the test case
        Field field = tc.field;
        String methodName = tc.methodName;
        String uniqueName = tc.uniqueFieldName;
        // WHEN – invoke the factory method
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueName);
        // THEN – verify expectations
        if (tc.expectNonNull) {
            assertNotNull(accessor, () -> "Expected a non‑null Accessor for case: " + tc.description);
            assertTrue(accessor.isMethod(), () -> "Accessor should be flagged as a method accessor");
            assertTrue(accessor.isPublic(), () -> "Accessor should be flagged as public");
            assertEquals(methodName, accessor.getFieldOrMethodName(), () -> "Accessor should store the supplied method name");
            assertEquals(uniqueName, accessor.getUniqueFieldName(), () -> "Accessor should store the supplied unique field name (may be null or empty)");
            assertEquals(field.getType(), accessor.getFieldType(), () -> "Accessor should report the correct field type");
            MethodHandle mh = accessor.getMethodHandle();
            assertNotNull(mh, () -> "MethodHandle should be non‑null for a valid accessor");
        } else {
            assertNull(accessor, () -> "Expected null Accessor for case: " + tc.description);
        }
    }

    @Test
    void testCreateMethodAccessor_successfulCreation_original() {
        // GIVEN – a public getter method that matches the field type.
        String methodName = "getValue";
        // WHEN – the accessor is created.
        Accessor accessor = Accessor.createMethodAccessor(testField, methodName, uniqueFieldName);
        // THEN – a non‑null accessor is returned with the expected properties.
        assertNotNull(accessor, "Accessor should not be null when method exists");
        assertTrue(accessor.isMethod(), "Accessor should be flagged as a method accessor");
        assertTrue(accessor.isPublic(), "Accessor should be flagged as public");
        assertEquals(methodName, accessor.getFieldOrMethodName(), "Accessor should store the supplied method name");
        assertEquals(uniqueFieldName, accessor.getUniqueFieldName(), "Accessor should store the supplied unique field name");
        assertEquals(testField.getType(), accessor.getFieldType(), "Accessor should report the correct field type");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should be non‑null for a valid method");
    }

    @Test
    void testCreateMethodAccessor_methodNotFound_returnsNull_original() {
        // GIVEN – a method name that does NOT exist on TestBean.
        String nonexistentMethod = "nonexistentGetter";
        // WHEN – the accessor creation is attempted.
        Accessor accessor = Accessor.createMethodAccessor(testField, nonexistentMethod, uniqueFieldName);
        // THEN – the factory should return null rather than throwing.
        assertNull(accessor, "Accessor should be null when the method cannot be found");
    }
}
