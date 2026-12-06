package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Type;
import org.junit.jupiter.api.Test;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.ParameterizedType;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import com.cedarsoftware.io.MetaUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class Accessor_createFieldAccessor_Test {

    private Sample sampleInstance;

    private final Field field;

    private final String uniqueFieldName;

    private final MethodHandle getter;

    private final boolean isPublic;

    private final boolean isStatic;

    /**
     * Simple class used to expose fields of different visibility for testing.
     */
    static class Sample {

        public String publicField = "publicValue";

        private int privateField = 42;
    }

    /**
     * Public class with a variety of fields.
     */
    public static class PublicClass {

        public int publicInt = 7;

        private String privateString = "secret";

        protected long protectedLong = 123L;

        String packagePrivateString = "default";

        public static int staticPublicInt = 42;

        public final double finalPublicDouble = 3.14;

        public boolean[] booleanArray = new boolean[] { true, false };

        public List<String> genericList = new ArrayList<>(List.of("a", "b"));
    }

    /**
     * Package‑private class (no explicit modifier).
     */
    static class PackagePrivateClass {

        public long publicLong = 99L;

        private double privateDouble = 2.718;
    }

    /**
     * Class used to simulate a field that cannot be accessed via MethodHandles.
     */
    public static class InaccessibleClass {

        public int inaccessibleField = 1;
    }

    /**
     * Class used for the null‑unique‑name test.
     */
    public static class SimpleClass {

        public int publicInt = 10;
    }

    @BeforeEach
    void setupBeforeEach() {
        sampleInstance = new Sample();
    }

    @AfterEach
    void teardownAfterEach() {
        sampleInstance = null;
    }

    /**
     * Create an accessor for a given field.  If the underlying {@link MethodHandle}
     * cannot be created because of an {@link IllegalAccessException} the method
     * returns {@code null} (as required by the test suite).  Any {@link SecurityException}
     * thrown by {@link MetaUtils#trySetAccessible(Field)} is allowed to propagate.
     *
     * @param field the reflective {@link Field} (must not be {@code null})
     * @param uniqueFieldName a name used by the serializer; may be {@code null}
     * @return an {@link Accessor} or {@code null} if the field cannot be accessed
     */
//     public static Accessor createFieldAccessor(Field field, String uniqueFieldName) {
//         if (field == null) {
//             throw new NullPointerException("field argument is null");
//         }
//         // Make the field accessible – may throw SecurityException which should propagate.
//         MetaUtils.trySetAccessible(field);
//         boolean isPublic = Modifier.isPublic(field.getModifiers());
//         boolean isStatic = Modifier.isStatic(field.getModifiers());
//         MethodHandle getter;
//         try {
//             MethodHandles.Lookup lookup = MethodHandles.lookup();
//             getter = lookup.unreflectGetter(field);
//         } catch (IllegalAccessException e) {
//             // Per test contract – return null when the getter cannot be created.
//             return null;
//         }
//         // The Accessor constructor expects: Field, MethodHandle, field name, unique name,
//         // isPublic, isStatic.
//         return new Accessor(field, getter, field.getName(), uniqueFieldName, isPublic, isStatic);
//     }

    /**
     * @return {@code true} if the underlying field is declared public.
     */
    public boolean isPublic() {
        return isPublic;
    }

    /**
     * @return {@code false} – this accessor always represents a field, never a method.
     */
    public boolean isMethod() {
        return false;
    }

    /**
     * @return the name of the field (same as {@link #getActualFieldName()}).
     */
    public String getFieldOrMethodName() {
        return field.getName();
    }

    /**
     * @return the unique name supplied at creation time (may be {@code null}).
     */
    public String getUniqueFieldName() {
        return uniqueFieldName;
    }

    /**
     * @return the class that declares the field.
     */
    public Class<?> getDeclaringClass() {
        return field.getDeclaringClass();
    }

    /**
     * @return the raw type of the field.
     */
    public Class<?> getFieldType() {
        return field.getType();
    }

    /**
     * @return the generic type of the field (may be a {@link java.lang.reflect.ParameterizedType}).
     */
    public Type getGenericType() {
        return field.getGenericType();
    }

    /**
     * @return the actual field name (identical to {@link #getFieldOrMethodName()}).
     */
    public String getActualFieldName() {
        return field.getName();
    }

    /**
     * @return the underlying {@link MethodHandle} used to read the field.
     */
    public MethodHandle getMethodHandle() {
        return getter;
    }

    /**
     * Retrieve the value of the field from the supplied instance.
     *
     * @param instance the object from which to read the field; may be {@code null}
     *                 for static fields.
     * @return the field value (may be {@code null})
     */
    public Object retrieve(Object instance) {
        try {
            if (isStatic) {
                // static fields require no receiver argument
                return getter.invoke();
            } else {
                return getter.invoke(instance);
            }
        } catch (Throwable t) {
            // Wrap any checked exception in a RuntimeException – the tests do not
            // expect checked exceptions from retrieve().
            throw new RuntimeException(t);
        }
    }

    @Test
    @DisplayName("createFieldAccessor returns a valid Accessor for a public field")
    void testCreateFieldAccessorWithPublicField() throws Exception {
        Field field = Sample.class.getDeclaredField("publicField");
        String uniqueName = "uniquePublic";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor, "Accessor should not be null for a public field");
        assertTrue(accessor.isPublic(), "Accessor should report the field as public");
        assertFalse(accessor.isMethod(), "Accessor should report that it is not a method");
        assertEquals("publicField", accessor.getFieldOrMethodName(), "FieldOrMethodName should match the actual field name");
        assertEquals(uniqueName, accessor.getUniqueFieldName(), "Unique field name should be preserved");
        assertEquals(Sample.class, accessor.getDeclaringClass(), "Declaring class should be Sample");
        assertEquals(String.class, accessor.getFieldType(), "Field type should be String");
        Object retrieved = accessor.retrieve(sampleInstance);
        assertEquals("publicValue", retrieved, "Accessor should retrieve the correct value from the instance");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should be non‑null");
    }

    @Test
    @DisplayName("createFieldAccessor returns a valid Accessor for a private field")
    void testCreateFieldAccessorWithPrivateField() throws Exception {
        Field field = Sample.class.getDeclaredField("privateField");
        String uniqueName = "uniquePrivate";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor, "Accessor should not be null for a private field");
        assertFalse(accessor.isPublic(), "Accessor should report the field as non‑public");
        assertFalse(accessor.isMethod(), "Accessor should report that it is not a method");
        assertEquals("privateField", accessor.getFieldOrMethodName(), "FieldOrMethodName should match the actual field name");
        assertEquals(uniqueName, accessor.getUniqueFieldName(), "Unique field name should be preserved");
        assertEquals(Sample.class, accessor.getDeclaringClass(), "Declaring class should be Sample");
        assertEquals(int.class, accessor.getFieldType(), "Field type should be int");
        Object retrieved = accessor.retrieve(sampleInstance);
        assertEquals(42, retrieved, "Accessor should retrieve the correct value from the instance");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should be non‑null");
    }

    @Test
    @DisplayName("Public field in public class – normal path")
    void testPublicFieldInPublicClass() throws Exception {
        Field field = PublicClass.class.getDeclaredField("publicInt");
        String uniqueName = "pubInt";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor, "Accessor should be non‑null");
        assertTrue(accessor.isPublic(), "Field is public");
        assertFalse(accessor.isMethod(), "Should be a field accessor");
        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(int.class, accessor.getFieldType());
        PublicClass instance = new PublicClass();
        assertEquals(7, accessor.retrieve(instance));
        assertNotNull(accessor.getMethodHandle(), "MethodHandle must be present");
    }

    @Test
    @DisplayName("Private field in public class – make accessible")
    void testPrivateFieldInPublicClass() throws Exception {
        Field field = PublicClass.class.getDeclaredField("privateString");
        String uniqueName = "privStr";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertFalse(accessor.isPublic(), "Private field should be reported as non‑public");
        assertEquals("privateString", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getFieldType());
        PublicClass instance = new PublicClass();
        assertEquals("secret", accessor.retrieve(instance));
    }

    @Test
    @DisplayName("Public field in non‑public class – make class accessible")
    void testPublicFieldInPackagePrivateClass() throws Exception {
        Field field = PackagePrivateClass.class.getDeclaredField("publicLong");
        String uniqueName = "pubLong";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertTrue(accessor.isPublic(), "Field is public even though class is package‑private");
        assertEquals("publicLong", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PackagePrivateClass.class, accessor.getDeclaringClass());
        assertEquals(long.class, accessor.getFieldType());
        PackagePrivateClass instance = new PackagePrivateClass();
        assertEquals(99L, accessor.retrieve(instance));
    }

    @Test
    @DisplayName("Private field in non‑public class – make both accessible")
    void testPrivateFieldInPackagePrivateClass() throws Exception {
        Field field = PackagePrivateClass.class.getDeclaredField("privateDouble");
        String uniqueName = "privDbl";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertFalse(accessor.isPublic(), "Private field should be reported as non‑public");
        assertEquals("privateDouble", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PackagePrivateClass.class, accessor.getDeclaringClass());
        assertEquals(double.class, accessor.getFieldType());
        PackagePrivateClass instance = new PackagePrivateClass();
        assertEquals(2.718, accessor.retrieve(instance));
    }

    @Test
    @DisplayName("IllegalAccessException handling – returns null")
    void testIllegalAccessExceptionReturnsNull() throws Exception {
        Field field = InaccessibleClass.class.getDeclaredField("inaccessibleField");
        String uniqueName = "inacc";
        try (MockedStatic<MethodHandles> mhMock = Mockito.mockStatic(MethodHandles.class)) {
            MethodHandles.Lookup mockLookup = Mockito.mock(MethodHandles.Lookup.class);
            mhMock.when(MethodHandles::lookup).thenReturn(mockLookup);
            Mockito.when(mockLookup.unreflectGetter(field)).thenThrow(new IllegalAccessException());
            Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
            assertNull(accessor, "When IllegalAccessException is thrown the method should return null");
        }
    }

    @Test
    @DisplayName("Protected field in public class – make accessible")
    void testProtectedFieldInPublicClass() throws Exception {
        Field field = PublicClass.class.getDeclaredField("protectedLong");
        String uniqueName = "protLong";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertFalse(accessor.isPublic(), "Protected field is not public");
        assertEquals("protectedLong", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(long.class, accessor.getFieldType());
        PublicClass instance = new PublicClass();
        assertEquals(123L, accessor.retrieve(instance));
    }

    @Test
    @DisplayName("Package‑private field in public class – make accessible")
    void testPackagePrivateFieldInPublicClass() throws Exception {
        Field field = PublicClass.class.getDeclaredField("packagePrivateString");
        String uniqueName = "pkgPrivStr";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertFalse(accessor.isPublic(), "Package‑private field should be reported as non‑public");
        assertEquals("packagePrivateString", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getFieldType());
        PublicClass instance = new PublicClass();
        assertEquals("default", accessor.retrieve(instance));
    }

    @Test
    @DisplayName("Static public field in public class – normal path")
    void testStaticPublicField() throws Exception {
        Field field = PublicClass.class.getDeclaredField("staticPublicInt");
        String uniqueName = "staticInt";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertTrue(accessor.isPublic(), "Static public field is public");
        assertEquals("staticPublicInt", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(42, accessor.retrieve(null));
    }

    @Test
    @DisplayName("Final public field in public class – normal path")
    void testFinalPublicField() throws Exception {
        Field field = PublicClass.class.getDeclaredField("finalPublicDouble");
        String uniqueName = "finalDbl";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertTrue(accessor.isPublic(), "Final public field is public");
        assertEquals("finalPublicDouble", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(double.class, accessor.getFieldType());
        PublicClass instance = new PublicClass();
        assertEquals(3.14, accessor.retrieve(instance));
    }

    @Test
    @DisplayName("Array field (public) – normal path")
    void testArrayField() throws Exception {
        Field field = PublicClass.class.getDeclaredField("booleanArray");
        String uniqueName = "boolArr";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertTrue(accessor.isPublic(), "Array field is public");
        assertEquals("booleanArray", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(boolean[].class, accessor.getFieldType());
        PublicClass instance = new PublicClass();
        assertArrayEquals(new boolean[] { true, false }, (boolean[]) accessor.retrieve(instance));
    }

    @Test
    @DisplayName("Generic type field (public) – normal path")
    void testGenericField() throws Exception {
        Field field = PublicClass.class.getDeclaredField("genericList");
        String uniqueName = "genList";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertNotNull(accessor);
        assertTrue(accessor.isPublic(), "Generic field is public");
        assertEquals("genericList", accessor.getActualFieldName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(List.class, accessor.getFieldType());
        assertTrue(accessor.getGenericType() instanceof ParameterizedType, "Generic type should be a ParameterizedType");
        ParameterizedType pt = (ParameterizedType) accessor.getGenericType();
        assertEquals(List.class, pt.getRawType());
        assertEquals(String.class, pt.getActualTypeArguments()[0]);
        PublicClass instance = new PublicClass();
        assertEquals(List.of("a", "b"), accessor.retrieve(instance));
    }

    @Test
    @DisplayName("Null field argument – NPE expected")
    void testNullFieldArgument() {
        String uniqueName = "any";
        assertThrows(NullPointerException.class, () -> Accessor.createFieldAccessor(null, uniqueName), "Passing null for the Field argument should throw NPE");
    }

    @Test
    @DisplayName("Null uniqueFieldName – accessor created with null name")
    void testNullUniqueFieldName() throws Exception {
        Field field = SimpleClass.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, null);
        assertNotNull(accessor, "Accessor should still be created");
        assertNull(accessor.getUniqueFieldName(), "Unique field name should be stored as null");
        assertEquals("publicInt", accessor.getActualFieldName());
    }

    @Test
    @DisplayName("SecurityException from trySetAccessible – propagates")
    void testSecurityExceptionFromTrySetAccessible() throws Exception {
        Field field = PackagePrivateClass.class.getDeclaredField("privateDouble");
        String uniqueName = "secPrivDbl";
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class)) {
            metaMock.when(() -> MetaUtils.trySetAccessible(field)).thenThrow(new SecurityException("access denied"));
            SecurityException thrown = assertThrows(SecurityException.class, () -> Accessor.createFieldAccessor(field, uniqueName), "SecurityException should propagate");
            assertEquals("access denied", thrown.getMessage());
        }
    }
}