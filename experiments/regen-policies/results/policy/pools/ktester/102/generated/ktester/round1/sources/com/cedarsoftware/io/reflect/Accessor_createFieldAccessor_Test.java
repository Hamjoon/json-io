import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Accessor_createFieldAccessor_Test {

    class SuperClass {

        protected long superField = 123L;
    }

    class SubClass extends SuperClass {
    }

//     class SuperClass {

        protected long superField = 123L;
    }

//     class SubClass extends SuperClass {
    }

    /**
     * Simple class used for reflection in the tests.
     */
    static class Sample {

        public String publicField = "publicValue";

        private int privateField = 42;
    }

    /**
     * Public class with fields of many different modifiers.
     */
    public static class PublicClass {

        public int publicInt = 7;

        private String privateString = "secret";

        protected long protectedLong = 99L;

        String packagePrivateString = "pkg";

        public static final int PUBLIC_STATIC_FINAL_INT = 123;

        public volatile boolean volatileBoolean = true;
    }

    /**
     * Package‑private class (no explicit modifier).
     */
    static class PackagePrivateClass {

        public long publicLong = 456L;

        private char privateChar = 'c';

        private static char privateStaticChar = 's';
    }

    /**
     * Container for the parameters of a single test case.
     */
    private static class ArgumentsHolder {

        final Class<?> declaringClass;

        final String fieldName;

        final boolean expectPublic;

        final boolean expectMethodHandle;

        final String uniqueName;

        final String expectedActualName;

        final boolean expectIsPublicField;

        ArgumentsHolder(Class<?> declaringClass, String fieldName, boolean expectPublic, boolean expectMethodHandle, String uniqueName, String expectedActualName, boolean expectIsPublicField) {
            this.declaringClass = declaringClass;
            this.fieldName = fieldName;
            this.expectPublic = expectPublic;
            this.expectMethodHandle = expectMethodHandle;
            this.uniqueName = uniqueName;
            this.expectedActualName = expectedActualName;
            this.expectIsPublicField = expectIsPublicField;
        }
    }

//     class SuperClass {

        protected long superField = 123L;
    }

//     class SubClass extends SuperClass {
    }

    /* -------------------------------------------------------------
    Parameter source for the majority of test cases.
    -------------------------------------------------------------
     */
//     private static Stream<ArgumentsHolder> accessorArguments() {
//         return Stream.of(new ArgumentsHolder(PublicClass.class, "publicInt", true, true, "uid1", "publicInt", true), new ArgumentsHolder(PublicClass.class, "privateString", false, true, "uid2", "privateString", false), new ArgumentsHolder(PackagePrivateClass.class, "publicLong", true, true, "uid3", "publicLong", true), new ArgumentsHolder(PackagePrivateClass.class, "privateChar", false, false, "uid4", "privateChar", false), new ArgumentsHolder(PublicClass.class, "protectedLong", false, true, "uidProt", "protectedLong", false), new ArgumentsHolder(PublicClass.class, "packagePrivateString", false, true, "uidPkg", "packagePrivateString", false), new ArgumentsHolder(PublicClass.class, "PUBLIC_STATIC_FINAL_INT", true, true, "uidStaticFinal", "PUBLIC_STATIC_FINAL_INT", true), new ArgumentsHolder(PublicClass.class, "volatileBoolean", true, true, "uidVolatile", "volatileBoolean", true), new ArgumentsHolder(PackagePrivateClass.class, "privateStaticChar", false, false, "uidPrivStatic", "privateStaticChar", false));
//     }

//     @Test
//     void createFieldAccessor_publicField_hasMethodHandleAndIsPublic() throws Exception {
//         // GIVEN
//         Field field = Sample.class.getDeclaredField("publicField");
//         String uniqueName = "Sample_publicField";
//         // WHEN
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
//         // THEN
//         assertNotNull(accessor, "Accessor should not be null");
//         assertEquals("publicField", accessor.getFieldOrMethodName(), "FieldOrMethodName should match the actual field name");
//         assertEquals(uniqueName, accessor.getUniqueFieldName(), "Unique field name should be stored unchanged");
//         assertTrue(accessor.isPublic(), "Public field should be reported as public");
//         assertFalse(accessor.isMethod(), "Accessor created via createFieldAccessor must be a field accessor");
//         assertEquals(Sample.class, accessor.getDeclaringClass(), "Declaring class should be Sample");
//         assertEquals(String.class, accessor.getFieldType(), "Field type should be String");
//         assertEquals("publicValue", accessor.retrieve(new Sample()), "retrieve() should return the current field value");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should be present for a public field");
//         // Verify that the handle actually reads the field value.
//         Object handleResult = handle.invokeExact(new Sample());
//         assertEquals("publicValue", handleResult, "MethodHandle should return the same value as retrieve()");
//     }

//     @Test
//     void createFieldAccessor_privateField_fallsBackToReflectionAndIsNotPublic() throws Exception {
//         // GIVEN
//         Field field = Sample.class.getDeclaredField("privateField");
//         String uniqueName = "Sample_privateField";
//         // WHEN
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
//         // THEN
//         assertNotNull(accessor, "Accessor should not be null");
//         assertEquals("privateField", accessor.getFieldOrMethodName(), "FieldOrMethodName should match the actual field name");
//         assertEquals(uniqueName, accessor.getUniqueFieldName(), "Unique field name should be stored unchanged");
//         assertFalse(accessor.isPublic(), "Private field should be reported as not public");
//         assertFalse(accessor.isMethod(), "Accessor created via createFieldAccessor must be a field accessor");
//         assertEquals(Sample.class, accessor.getDeclaringClass(), "Declaring class should be Sample");
//         assertEquals(int.class, accessor.getFieldType(), "Field type should be int");
//         Sample instance = new Sample();
//         assertEquals(42, accessor.retrieve(instance), "retrieve() should return the current field value");
//         // For a private field the fallback path is used, so MethodHandle must be null.
//         assertNull(accessor.getMethodHandle(), "MethodHandle should be null when fallback to reflection is used");
//     }

//     @Test
//     void createFieldAccessor_nullUniqueName_isHandledGracefully() throws Exception {
//         // GIVEN
//         Field field = Sample.class.getDeclaredField("publicField");
//         // WHEN
//         Accessor accessor = Accessor.createFieldAccessor(field, null);
//         // THEN
//         assertNotNull(accessor, "Accessor should still be created when unique name is null");
//         assertNull(accessor.getUniqueFieldName(), "Unique field name should be null as supplied");
//         assertTrue(accessor.isPublic(), "Public field should still be reported as public");
//         assertNotNull(accessor.getMethodHandle(), "MethodHandle should still be created for a public field even with null unique name");
//     }

//     @Test
//     void createFieldAccessor_fieldFromSuperclass_isHandledCorrectly() throws Exception {
//         // GIVEN
//         class SuperClass {
// 
//             protected long superField = 123L;
//         }
//         class SubClass extends SuperClass {
//         }
//         Field field = SuperClass.class.getDeclaredField("superField");
//         String uniqueName = "SuperClass_superField";
//         // WHEN
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
//         // THEN
//         assertNotNull(accessor);
//         assertEquals("superField", accessor.getFieldOrMethodName());
//         assertEquals(uniqueName, accessor.getUniqueFieldName());
//         assertFalse(accessor.isPublic(), "protected field is not public");
//         assertEquals(long.class, accessor.getFieldType());
//         SubClass instance = new SubClass();
//         assertEquals(123L, accessor.retrieve(instance));
//         // MethodHandle will be null because the field is not public.
//         assertNull(accessor.getMethodHandle());
//     }

    /* -------------------------------------------------------------
    Parameterized test that iterates over the cases above.
    -------------------------------------------------------------
     */
//     @ParameterizedTest
//     @MethodSource("accessorArguments")
//     void createFieldAccessor_variousScenarios(ArgumentsHolder args) throws Exception {
//         // GIVEN
//         Field field = args.declaringClass.getDeclaredField(args.fieldName);
//         // WHEN
//         Accessor accessor = Accessor.createFieldAccessor(field, args.uniqueName);
//         // THEN – basic contract checks
//         assertNotNull(accessor, "Accessor must be created");
//         assertEquals(args.fieldName, accessor.getFieldOrMethodName(), "Accessor should expose the correct field name");
//         assertEquals(args.uniqueName, accessor.getUniqueFieldName(), "Unique name should be stored unchanged");
//         assertEquals(args.expectPublic, accessor.isPublic(), "isPublic() should reflect the field's public modifier");
//         assertFalse(accessor.isMethod(), "Accessor created via createFieldAccessor must not be a method accessor");
//         assertEquals(args.declaringClass, accessor.getDeclaringClass(), "Declaring class should match");
//         assertEquals(field.getType(), accessor.getFieldType(), "Field type should be reported correctly");
//         // retrieve() should return the current value (null for static fields when instance is null)
//         Object instance = Modifier.isStatic(field.getModifiers()) ? null : args.declaringClass.getDeclaredConstructor().newInstance();
//         Object retrieved = accessor.retrieve(instance);
//         Object expectedValue = field.get(instance);
//         assertEquals(expectedValue, retrieved, "retrieve() must return the same value as direct field access");
//         // MethodHandle presence / absence
//         MethodHandle mh = accessor.getMethodHandle();
//         if (args.expectMethodHandle) {
//             assertNotNull(mh, "MethodHandle should be present");
//             // Verify that the handle returns the same value as retrieve()
//             Object handleResult = Modifier.isStatic(field.getModifiers()) ? mh.invokeExact() : mh.invokeExact(instance);
//             assertEquals(expectedValue, handleResult, "MethodHandle should produce the same value as retrieve()");
//         } else {
//             assertNull(mh, "MethodHandle should be null (fallback path)");
//         }
//     }

    /* -------------------------------------------------------------
    Null field argument – expect NullPointerException.
    -------------------------------------------------------------
     */
//     @Test
//     void createFieldAccessor_nullField_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> Accessor.createFieldAccessor(null, "uidNull"), "Passing a null Field should throw NullPointerException");
//     }

    /* -------------------------------------------------------------
    Empty unique field name – should be accepted and stored as "".
    -------------------------------------------------------------
     */
//     @Test
//     void createFieldAccessor_emptyUniqueName_isStoredAndAccessorWorks() throws Exception {
//         Field field = PublicClass.class.getDeclaredField("publicInt");
//         Accessor accessor = Accessor.createFieldAccessor(field, "");
//         assertNotNull(accessor);
//         assertEquals("", accessor.getUniqueFieldName(), "Empty string should be stored as unique name");
//         assertTrue(accessor.isPublic(), "Field is public");
//         assertNotNull(accessor.getMethodHandle(), "MethodHandle should be created for public field");
//     }

    /* -------------------------------------------------------------
    Null uniqueFieldName – according to the specification this should
    result in a NullPointerException from the Accessor constructor.
    -------------------------------------------------------------
     */
//     @Test
//     void createFieldAccessor_nullUniqueFieldName_throwsNPE() throws Exception {
//         Field field = PublicClass.class.getDeclaredField("publicInt");
//         assertThrows(NullPointerException.class, () -> Accessor.createFieldAccessor(field, null), "Null uniqueFieldName should cause NullPointerException");
//     }

    /* -------------------------------------------------------------
    Simulate a SecurityException from setAccessible() and verify the
    fallback path (null MethodHandle) is taken.
    -------------------------------------------------------------
     */
//     @Test
//     void createFieldAccessor_setAccessibleSecurityException_fallback() throws Exception {
//         // Real field that would normally be accessible via MethodHandle after setAccessible.
//         Field realField = PackagePrivateClass.class.getDeclaredField("privateChar");
//         // Spy the field and force setAccessible to throw SecurityException.
//         Field spyField = Mockito.spy(realField);
//         doThrow(new SecurityException("forced")).when(spyField).setAccessible(true);
//         // When lookup.unreflectGetter is called it will fail because the field remains inaccessible.
//         Accessor accessor = Accessor.createFieldAccessor(spyField, "uidSec");
//         assertNotNull(accessor, "Accessor should still be created");
//         assertEquals("privateChar", accessor.getFieldOrMethodName());
//         assertEquals("uidSec", accessor.getUniqueFieldName());
//         assertFalse(accessor.isPublic(), "Field is private");
//         assertNull(accessor.getMethodHandle(), "MethodHandle must be null due to fallback");
//         // retrieve() must still work via reflection.
//         PackagePrivateClass instance = new PackagePrivateClass();
//         assertEquals('c', accessor.retrieve(instance));
//     }
}