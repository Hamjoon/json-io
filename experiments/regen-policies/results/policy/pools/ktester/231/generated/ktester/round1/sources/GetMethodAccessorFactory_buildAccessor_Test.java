package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class GetMethodAccessorFactory_buildAccessor_Test {

    private GetMethodAccessorFactory factory;

    /**
     * Simple class used as a declaring class for the mocked {@link Field}.
     */
    private static class SampleClass {

        private int value;

        private int age;

        private int count;

        private int size;

        private boolean active;

        private Boolean enabled;
    }

    /**
     * Another class to verify that mappings for a different type are ignored.
     */
    private static class OtherClass {

        private boolean active;
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new GetMethodAccessorFactory();
    }

    /**
     * When the {@code nonStandardGetters} map does not contain an entry for the field,
     * the factory should fall back to the standard getter name (e.g. {@code getFoo}).
     */
//     @Test
//     void buildAccessor_usesStandardGetter_whenNoNonStandardMapping() throws Exception {
//         // given
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("value");
//         Class<?> declaringClass = SampleClass.class;
//         // cast needed because Mockito cannot infer the generic type of Class<?>
//         when(field.getDeclaringClass()).thenReturn(declaringClass);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         String uniqueFieldName = "unique";
//         Accessor expectedAccessor = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "getValue", uniqueFieldName)).thenReturn(expectedAccessor);
//             // when
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             // then
//             assertSame(expectedAccessor, actual, "Returned accessor should be the one created by Accessor.createMethodAccessor");
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "getValue", uniqueFieldName), times(1));
//         }
//     }

    /**
     * When the {@code nonStandardGetters} map contains a custom method name for the field,
     * the factory should use that custom name instead of the standard {@code getXxx} format.
     */
//     @Test
//     void buildAccessor_usesNonStandardGetter_whenMappingExists() throws Exception {
//         // given
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("age");
//         Class<?> declaringClass = SampleClass.class;
//         when(field.getDeclaringClass()).thenReturn(declaringClass);
//         Map<String, String> fieldMap = new HashMap<>();
//         // custom getter name
//         fieldMap.put("age", "retrieveAge");
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         nonStandardGetters.put(declaringClass, fieldMap);
//         String uniqueFieldName = "uniqueAge";
//         Accessor expectedAccessor = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "retrieveAge", uniqueFieldName)).thenReturn(expectedAccessor);
//             // when
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             // then
//             assertSame(expectedAccessor, actual, "Returned accessor should be created with the custom method name");
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "retrieveAge", uniqueFieldName), times(1));
//         }
//     }

    /**
     * Non‑standard getter present: mapping exists for the field, the factory must use the mapped name.
     */
//     @Test
//     void buildAccessor_usesMappedGetter_whenNonStandardMappingPresent() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("value");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         Map<String, String> inner = new HashMap<>();
//         inner.put("value", "customGetValue");
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         nonStandardGetters.put(SampleClass.class, inner);
//         String uniqueFieldName = "value#1";
//         Accessor expected = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "customGetValue", uniqueFieldName)).thenReturn(expected);
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             assertSame(expected, actual);
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "customGetValue", uniqueFieldName), times(1));
//         }
//     }

    /**
     * No non‑standard getter: empty map leads to the default getter name.
     */
//     @Test
//     void buildAccessor_usesDefaultGetter_whenNoMapping() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("count");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         String uniqueFieldName = "count#2";
//         Accessor expected = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "getCount", uniqueFieldName)).thenReturn(expected);
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             assertSame(expected, actual);
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "getCount", uniqueFieldName), times(1));
//         }
//     }

    /**
     * Map contains the declaring class but not the specific field – should fall back to default getter.
     */
//     @Test
//     void buildAccessor_ignoresUnrelatedFieldMapping() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("size");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         Map<String, String> inner = new HashMap<>();
//         // different field name
//         inner.put("length", "customGetLength");
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         nonStandardGetters.put(SampleClass.class, inner);
//         String uniqueFieldName = "size#3";
//         Accessor expected = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "getSize", uniqueFieldName)).thenReturn(expected);
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             assertSame(expected, actual);
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "getSize", uniqueFieldName), times(1));
//         }
//     }

    /**
     * Non‑standard map contains a different declaring class – should be ignored.
     */
//     @Test
//     void buildAccessor_ignoresMappingsForOtherClasses() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("active");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         // primitive boolean
//         when(field.getType()).thenReturn(boolean.class);
//         Map<String, String> otherInner = new HashMap<>();
//         otherInner.put("active", "customIsActive");
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         // different class
//         nonStandardGetters.put(OtherClass.class, otherInner);
//         String uniqueFieldName = "active#4";
//         Accessor expected = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             // For primitive boolean the default getter is "isActive"
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "isActive", uniqueFieldName)).thenReturn(expected);
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             assertSame(expected, actual);
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "isActive", uniqueFieldName), times(1));
//         }
//     }

    /**
     * Defensive case – field.getName() returns {@code null}.
     * Expected behaviour is a {@link NullPointerException} (the method dereferences the name).
     */
//     @Test
//     void buildAccessor_throwsNPE_whenFieldNameIsNull() {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn(null);
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         String uniqueFieldName = "nullField#5";
//         assertThrows(NullPointerException.class, () -> factory.buildAccessor(field, nonStandardGetters, uniqueFieldName));
//     }

    /**
     * Boolean primitive field – default getter should follow the {@code isXxx} convention.
     */
//     @Test
//     void buildAccessor_usesIsPrefix_forPrimitiveBoolean() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("active");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         // primitive boolean
//         when(field.getType()).thenReturn(boolean.class);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         String uniqueFieldName = "active#bool";
//         Accessor expected = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "isActive", uniqueFieldName)).thenReturn(expected);
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             assertSame(expected, actual);
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "isActive", uniqueFieldName), times(1));
//         }
//     }

    /**
     * Boolean wrapper field – should use the regular {@code getXxx} form, not {@code isXxx}.
     */
//     @Test
//     void buildAccessor_usesGetPrefix_forBooleanWrapper() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("enabled");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         // wrapper type
//         when(field.getType()).thenReturn(Boolean.class);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         String uniqueFieldName = "enabled#boolWrapper";
//         Accessor expected = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "getEnabled", uniqueFieldName)).thenReturn(expected);
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             assertSame(expected, actual);
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "getEnabled", uniqueFieldName), times(1));
//         }
//     }

    /**
     * Passing {@code null} as the {@code field} argument should result in a {@link NullPointerException}.
     */
    @Test
    void buildAccessor_throwsNPE_whenFieldIsNull() {
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        assertThrows(NullPointerException.class, () -> factory.buildAccessor(null, nonStandardGetters, "anyName"));
    }

    /**
     * Passing {@code null} as the {@code nonStandardGetters} map should cause a {@link NullPointerException}
     * when the method attempts to look up a possible custom getter.
     */
//     @Test
//     void buildAccessor_throwsNPE_whenNonStandardGettersIsNull() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("value");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         assertThrows(NullPointerException.class, () -> factory.buildAccessor(field, null, "value#1"));
//     }

    /**
     * {@code uniqueFieldName} is {@code null}.  {@link Accessor#createMethodAccessor}
     * validates this argument and throws {@link IllegalArgumentException}.
     */
//     @Test
//     void buildAccessor_throwsIAE_whenUniqueFieldNameIsNull() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("count");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(eq(field), anyString(), isNull())).thenThrow(new IllegalArgumentException("uniqueFieldName is null"));
//             assertThrows(IllegalArgumentException.class, () -> factory.buildAccessor(field, nonStandardGetters, null));
//         }
//     }

    /**
     * Empty field name (zero‑length string) should be rejected by {@code createGetterName},
     * resulting in an {@link IllegalArgumentException}.
     */
//     @Test
//     void buildAccessor_throwsIAE_whenFieldNameIsEmpty() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         assertThrows(IllegalArgumentException.class, () -> factory.buildAccessor(field, nonStandardGetters, "emptyName#1"));
//     }

    /**
     * Non‑standard getters map contains a {@code null} inner map – accessing it should raise NPE.
     */
//     @Test
//     void buildAccessor_throwsNPE_whenInnerMapIsNull() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("value");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         // inner map is null
//         nonStandardGetters.put(SampleClass.class, null);
//         assertThrows(NullPointerException.class, () -> factory.buildAccessor(field, nonStandardGetters, "value#nullMap"));
//     }

    /**
     * Non‑standard getters map contains a {@code null} method name for the field.
     * The factory must treat this as “no mapping” and fall back to the default getter.
     */
//     @Test
//     void buildAccessor_fallsBackToDefault_whenMappedMethodIsNull() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("value");
//         when(field.getDeclaringClass()).thenReturn(SampleClass.class);
//         Map<String, String> inner = new HashMap<>();
//         // explicit null mapping
//         inner.put("value", null);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         nonStandardGetters.put(SampleClass.class, inner);
//         String uniqueFieldName = "value#nullMethod";
//         Accessor expected = mock(Accessor.class);
//         try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
//             accessorMock.when(() -> Accessor.createMethodAccessor(field, "getValue", uniqueFieldName)).thenReturn(expected);
//             Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
//             assertSame(expected, actual);
//             accessorMock.verify(() -> Accessor.createMethodAccessor(field, "getValue", uniqueFieldName), times(1));
//         }
//     }
}