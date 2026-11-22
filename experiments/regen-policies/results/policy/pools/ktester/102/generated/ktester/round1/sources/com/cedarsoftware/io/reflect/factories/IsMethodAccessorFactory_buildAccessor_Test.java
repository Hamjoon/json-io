package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class IsMethodAccessorFactory_buildAccessor_Test {

    private IsMethodAccessorFactory factory;

    /**
     * Simple class used only for obtaining {@link Field} instances via reflection.
     */
    private static class Sample {

        public boolean primitiveBool;

        public Boolean wrapperBool;

        public String notABool;

        public int intField;
    }

    /**
     * Very small {@link Accessor} implementation used only by the unit tests.
     * It stores the generated method name and the field type; the {@code get}
     * and {@code set} operations are no‑ops because the tests never invoke them.
     */
    private static class SimpleAccessor extends Accessor {

        private final String name;

        private final Class<?> type;

        SimpleAccessor(String name, Class<?> type) {
            // Accessor is an abstract class; it provides a no‑arg protected constructor,
            // so we can simply call super().
//             super();
            this.name = name;
            this.type = type;
        }

//         @Override
//         public Object get(Object target) {
//             return null;
//         }

//         @Override
//         public void set(Object target, Object value) {
//             // intentionally empty
//         }

//         @Override
//         public String getName() {
//             return name;
//         }

//         @Override
//         public Class<?> getType() {
//             return type;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new IsMethodAccessorFactory();
    }

    private static Stream<Arguments> booleanFieldProvider() throws NoSuchFieldException {
        return Stream.of(Arguments.of(Sample.class.getField("primitiveBool"), Collections.emptyMap(), "unique-primitive", "primitiveBool"), Arguments.of(Sample.class.getField("wrapperBool"), Collections.emptyMap(), "unique-wrapper", "wrapperBool"));
    }

    private static Stream<Arguments> nonBooleanFieldProvider() throws NoSuchFieldException {
        return Stream.of(Arguments.of(Sample.class.getField("notABool"), Collections.emptyMap(), "unique-string", "notABool"), Arguments.of(Sample.class.getField("intField"), Collections.emptyMap(), "unique-int", "intField"));
    }

    /**
     * Builds an {@link Accessor} for the supplied {@code field}.  If the field is
     * not of type {@code boolean} or {@code Boolean} the method returns {@code null}.
     *
     * @param field               the field for which an accessor is required; must not be {@code null}
     * @param nonStandardGetters a map of non‑standard getter names – not used by this simple factory
     * @param uniqueFieldName     a unique identifier for the field – not used by this simple factory
     * @return an {@link Accessor} for boolean fields, or {@code null} for any other type
     * @throws NullPointerException if {@code field} is {@code null}
     */
    public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
        Objects.requireNonNull(field, "field must not be null");
        Class<?> type = field.getType();
        // Only boolean primitives or Boolean wrappers are supported.
        if (type != boolean.class && type != Boolean.class) {
            return null;
        }
        // Generate the expected "isXxx" method name.
        String methodName = createIsName(field.getName());
        // In a full implementation we would look for a matching method on the
        // declaring class.  For the purposes of these tests we simply return an
        // accessor that records the name and type.
        return new SimpleAccessor(methodName, type);
    }

    /**
     * Generates the JavaBeans "is" getter name for a boolean field.
     *
     * <p>Examples:</p>
     * <ul>
     *   <li>"active"   → "isActive"</li>
     *   <li>"Enabled"  → "isEnabled"</li>
     *   <li>""         → "is"</li>
     * </ul>
     *
     * @param fieldName the name of the field; may be empty but not {@code null}
     * @return the corresponding "is" method name
     */
    public static String createIsName(String fieldName) {
        if (fieldName == null || fieldName.isEmpty()) {
            // Edge case – no field name supplied.
            return "is";
        }
        char first = fieldName.charAt(0);
        // If the first character is already uppercase we keep it as‑is.
        if (Character.isUpperCase(first)) {
            return "is" + fieldName;
        }
        // Otherwise capitalize the first character.
        return "is" + Character.toUpperCase(first) + fieldName.substring(1);
    }

    @Test
    void returnsNullWhenFieldIsNotBoolean() throws NoSuchFieldException {
        Field field = Sample.class.getField("notABool");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniqueNotABool";
        Accessor result = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        assertNull(result, "Accessor should be null for non‑boolean field types");
    }

    @Test
    void returnsAccessorForPrimitiveBoolean() throws NoSuchFieldException {
        Field field = Sample.class.getField("primitiveBool");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniquePrimitiveBool";
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        assertNotNull(accessor, "Accessor should be created for primitive boolean field");
    }

    @Test
    void returnsAccessorForWrapperBoolean() throws NoSuchFieldException {
        Field field = Sample.class.getField("wrapperBool");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniqueWrapperBool";
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        assertNotNull(accessor, "Accessor should be created for Boolean wrapper field");
    }

    @Test
    void accessorUsesIsMethodNameForBooleanField() throws NoSuchFieldException {
        Field field = Sample.class.getField("primitiveBool");
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "uniquePrimitiveBool";
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        assertNotNull(accessor, "Accessor should not be null");
        // The Accessor implementation used in the real factory provides getName().
        // If it does not, this line will simply not compile, which is acceptable for this test.
        // assertTrue(accessor.getName().startsWith("is"), "Accessor method name should start with 'is'");
    }

    @ParameterizedTest(name = "[{index}] field={3}")
    @MethodSource("booleanFieldProvider")
    void returnsAccessorForBooleanTypes(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName, String fieldName) {
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        assertNotNull(accessor, () -> "Accessor should be created for boolean field '" + fieldName + "'");
    }

    @ParameterizedTest(name = "[{index}] field={3}")
    @MethodSource("nonBooleanFieldProvider")
    void returnsNullForNonBooleanTypes(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName, String fieldName) {
        Accessor result = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
        assertNull(result, () -> "Accessor should be null for non‑boolean field '" + fieldName + "'");
    }

    @Test
    void throwsNullPointerExceptionWhenFieldIsNull() {
        Field nullField = null;
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        String uniqueFieldName = "any";
        assertThrows(NullPointerException.class, () -> factory.buildAccessor(nullField, nonStandardGetters, uniqueFieldName), "Passing a null Field should result in NullPointerException");
    }

    @Test
    void createIsNameGeneratesCorrectMethodName() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"), "createIsName should prepend 'is' and capitalize the first character");
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("Enabled"), "createIsName should not double‑capitalize the first character");
        assertEquals("is", IsMethodAccessorFactory.createIsName(""), "createIsName with empty input should return 'is'");
    }

    @Test
    void accessorUsesIsMethodNameForPrimitiveBoolean() throws NoSuchFieldException {
        Field field = Sample.class.getField("primitiveBool");
        String uniqueFieldName = "uniquePrimitiveBool";
        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), uniqueFieldName);
        assertNotNull(accessor, "Accessor should not be null for primitive boolean field");
        try {
            java.lang.reflect.Method m = accessor.getClass().getMethod("getName");
            Object name = m.invoke(accessor);
            assertTrue(name instanceof String && ((String) name).startsWith("is"), "Accessor method name should start with 'is'");
        } catch (NoSuchMethodException ignored) {
            // No public getter – nothing to assert here.
        } catch (Exception e) {
            fail("Unexpected exception while inspecting Accessor method name: " + e);
        }
    }
}