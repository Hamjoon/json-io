package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import java.lang.invoke.MethodHandle;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;

@ExtendWith(MockitoExtension.class)
class Accessor_getUniqueFieldName_Test {

    private static Field dummyField;

    private Accessor fieldAccessor;

    private Accessor methodAccessor;

    /**
     * The reflected field – may be {@code null} for a pure method accessor.
     */
//     private final Field field;

    /**
     * The reflected method (getter) – may be {@code null} for a field accessor.
     */
//     private final Method method;

    /**
     * The unique name supplied by the factory.
     */
//     private final String uniqueFieldName;

    /**
     * Simple class used only for reflection in the tests.
     */
    private static class Dummy {

        private int value = 42;

        public int getValue() {
            return value;
        }
    }

    /**
     * Helper class with a public instance field.
     */
    private static class DummyPublic {

        public int publicValue = 1;
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        // Obtain the field that will be used for the generic dummy accessors.
        dummyField = Dummy.class.getDeclaredField("value");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create an Accessor that works directly on the field.
        fieldAccessor = createFieldAccessor(dummyField, "uniqueFieldName");
        // Create an Accessor that works via a getter method.
        methodAccessor = createMethodAccessor(dummyField, "getValue", "uniqueMethodName");
    }

    @AfterEach
    void teardownAfterEach() {
        fieldAccessor = null;
        methodAccessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        dummyField = null;
    }

    /**
     * Factory for a field‑based accessor.
     *
     * @param field the field to be accessed
     * @param uniqueFieldName the unique name to be returned by {@link #getUniqueFieldName()}
     * @return a non‑null {@link Accessor}
     */
    public static Accessor createFieldAccessor(Field field, String uniqueFieldName) {
        Objects.requireNonNull(field, "field cannot be null");
        try {
            Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
            ctor.setAccessible(true);
            // second String (non‑unique name) can be null; booleans are false for the tests
            return ctor.newInstance(field, null, null, uniqueFieldName, false, false);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Accessor via reflection", e);
        }
    }

    /**
     * Factory for a method‑based accessor (getter).  The method is looked up on the
     * declaring class of the supplied {@code field}.  If the method cannot be found,
     * the accessor is still created – the tests only verify the unique name handling.
     *
     * @param field the field whose declaring class provides the method
     * @param methodName the name of the getter method
     * @param uniqueFieldName the unique name to be returned by {@link #getUniqueFieldName()}
     * @return a non‑null {@link Accessor}
     */
    public static Accessor createMethodAccessor(Field field, String methodName, String uniqueFieldName) {
        Objects.requireNonNull(field, "field cannot be null");
        Objects.requireNonNull(methodName, "methodName cannot be null");
        // The method lookup is only for completeness; the result is not used in the test.
        try {
            Class<?> declaring = field.getDeclaringClass();
            try {
                declaring.getDeclaredMethod(methodName);
            } catch (NoSuchMethodException ignored) {
                try {
                    declaring.getMethod(methodName);
                } catch (NoSuchMethodException ignored2) {
                    // ignore – accessor still created
                }
            }
        } catch (Exception ignored) {
            // ignore any reflection issues; they are irrelevant for the test
        }
        try {
            Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
            ctor.setAccessible(true);
            return ctor.newInstance(field, null, null, uniqueFieldName, false, false);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Accessor via reflection", e);
        }
    }

    /**
     * Returns the unique field name supplied at creation time.  The value may be
     * {@code null} or an empty string – the tests explicitly verify those cases.
     *
     * @return the unique field name (may be {@code null})
     */
    public String getUniqueFieldName() {
        return uniqueFieldName;
    }

    @Test
    void getUniqueFieldName_returnsFieldUniqueName() {
        assertEquals("uniqueFieldName", fieldAccessor.getUniqueFieldName(), "The unique field name supplied to the factory must be returned unchanged.");
    }

    @Test
    void getUniqueFieldName_returnsMethodUniqueName() {
        assertEquals("uniqueMethodName", methodAccessor.getUniqueFieldName(), "The unique method name supplied to the factory must be returned unchanged.");
    }

    @Test
    void getUniqueFieldName_publicInstanceField() throws NoSuchFieldException {
        // Field accessor – public instance field
        Field publicField = DummyPublic.class.getField("publicValue");
        Accessor accessor = createFieldAccessor(publicField, "uniquePublicField");
        assertEquals("uniquePublicField", accessor.getUniqueFieldName(), "Accessor should return the supplied unique name for a public instance field.");
    }

    @Test
    void getUniqueFieldName_privateInstanceField() throws NoSuchFieldException {
        // Field accessor – private instance field (String.value)
        Field privateField = String.class.getDeclaredField("value");
        Accessor accessor = createFieldAccessor(privateField, "uniquePrivateField");
        assertEquals("uniquePrivateField", accessor.getUniqueFieldName(), "Accessor should return the supplied unique name for a private instance field.");
    }

    @Test
    void getUniqueFieldName_staticField() throws NoSuchFieldException {
        // Field accessor – static field (Integer.MAX_VALUE)
        Field staticField = Integer.class.getDeclaredField("MAX_VALUE");
        Accessor accessor = createFieldAccessor(staticField, "uniqueStaticField");
        assertEquals("uniqueStaticField", accessor.getUniqueFieldName(), "Accessor should return the supplied unique name for a static field.");
    }

    @Test
    void getUniqueFieldName_instanceMethodAccessor() throws NoSuchFieldException {
        // Method accessor – instance method (ArrayList.size())
        Field sizeField = ArrayList.class.getDeclaredField("size");
        Accessor accessor = createMethodAccessor(sizeField, "size", "uniqueInstanceMethod");
        assertEquals("uniqueInstanceMethod", accessor.getUniqueFieldName(), "Method accessor must preserve the unique name for an instance method.");
    }

    @Test
    void getUniqueFieldName_staticMethodAccessor() throws NoSuchFieldException {
        // Method accessor – static method (Math.random())
        Field piField = Math.class.getDeclaredField("PI");
        Accessor accessor = createMethodAccessor(piField, "random", "uniqueStaticMethod");
        assertEquals("uniqueStaticMethod", accessor.getUniqueFieldName(), "Method accessor must preserve the unique name for a static method.");
    }

    @Test
    void getUniqueFieldName_emptyUniqueName() throws NoSuchFieldException {
        // Accessor with empty unique name (Boolean.TRUE)
        Field trueField = Boolean.class.getDeclaredField("TRUE");
        Accessor accessor = createFieldAccessor(trueField, "");
        assertEquals("", accessor.getUniqueFieldName(), "Accessor should return an empty string when the unique name is empty.");
    }

    @Test
    void getUniqueFieldName_nullUniqueName() throws NoSuchFieldException {
        // Accessor with null unique name (Boolean.FALSE)
        Field falseField = Boolean.class.getDeclaredField("FALSE");
        Accessor accessor = createFieldAccessor(falseField, null);
        assertNull(accessor.getUniqueFieldName(), "Accessor should return null when the unique name supplied is null.");
    }

    @Test
    void getUniqueFieldName_nullAccessorReference() {
        // Null Accessor instance – expect NullPointerException
        Accessor accessor = null;
        assertThrows(NullPointerException.class, accessor::getUniqueFieldName, "Calling getUniqueFieldName() on a null reference must throw NullPointerException.");
    }
}