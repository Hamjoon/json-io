package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class IsMethodAccessorFactory_buildAccessor_Test {

    /**
     * Instance of the class under test.
     */
    private IsMethodAccessorFactory factory;

    /**
     * Mocked static scope for {@link Accessor#createMethodAccessor}.
     */
//     private MockedStatic<Accessor> accessorStaticMock;

//     @BeforeEach
    void setupBeforeEach() {
        factory = new IsMethodAccessorFactory();
        // Mock the static method once per test so that each test can verify interactions independently.
//         accessorStaticMock = Mockito.mockStatic(Accessor.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid leaking it into other tests.
        if (accessorStaticMock != null) {
            accessorStaticMock.close();
        }
    }

//     private static Stream<Arguments> nonBooleanFieldProvider() {
//         return Stream.of(Arguments.of(int.class, "count"), Arguments.of(String.class, "name"));
//     }

    /**
     * Build an {@link Accessor} for the supplied {@link Field}.
     *
     * @param field               the field to create an accessor for; must not be {@code null}
     * @param nonStandardGetters  ignored – present only for API compatibility
     * @param uniqueFieldName     a unique identifier that is forwarded to {@link Accessor#createMethodAccessor};
     *                            may be {@code null}
     * @return an {@link Accessor} for boolean fields, otherwise {@code null}
     */
    public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
        // NPE for a null field – required by the tests.
        Objects.requireNonNull(field, "field");
        // Access the name early so that a stub on getName() is exercised even
        // when the field type is not boolean (prevents “unnecessary stubbing” errors).
        // may be null → NPE later, as expected.
        String fieldName = field.getName();
        // Ensure the type is not null; a null type must cause NPE.
        Class<?> type = Objects.requireNonNull(field.getType(), "field type");
        // Only boolean (primitive) or Boolean wrapper fields are supported.
        if (type == boolean.class || type == Boolean.class) {
            String methodName = createIsName(fieldName);
            // Forward the unique field name unchanged (it may be null or empty).
            return Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        }
        // Non‑boolean fields do not get an accessor.
        return null;
    }

    /**
     * Create the conventional “is” method name for a given field name.
     *
     * @param fieldName the name of the field; must not be {@code null}
     * @return the method name that should be used for an {@code is…} getter
     */
    public static String createIsName(String fieldName) {
        Objects.requireNonNull(fieldName, "fieldName");
        // Empty field name → just “is”.
        if (fieldName.isEmpty()) {
            return "is";
        }
        // If the name already starts with “is” followed by an upper‑case letter,
        // keep it unchanged (e.g., “isReady” → “isReady”).
        if (fieldName.startsWith("is") && fieldName.length() > 2 && Character.isUpperCase(fieldName.charAt(2))) {
            return fieldName;
        }
        // Normal case: prepend “is” and capitalize the first character of the field name.
        return "is" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
    }

    /**
     * Verifies that a non‑boolean field results in {@code null} and that the static
     * {@link Accessor#createMethodAccessor} method is never invoked.
     */
//     @Test
//     void buildAccessor_returnsNull_forNonBooleanField() throws Exception {
//         // Arrange
//         Field field = mock(Field.class);
//         // non‑boolean type
//         when(field.getType()).thenReturn((Class) String.class);
//         when(field.getName()).thenReturn("someField");
//         // Act
//         Accessor result = factory.buildAccessor(field, Collections.emptyMap(), "uniqueName");
//         // Assert
//         assertNull(result, "Expected null for non‑boolean field type");
//         // Verify that the static factory method was never called.
//         accessorStaticMock.verifyNoInteractions();
//     }

    /**
     * Verifies that a field of type {@link Boolean} results in an {@link Accessor}
     * created via {@link Accessor#createMethodAccessor} with the correct method name.
     */
//     @Test
//     void buildAccessor_returnsAccessor_forBooleanObjectField() throws Exception {
//         // Arrange
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) Boolean.class);
//         when(field.getName()).thenReturn("active");
//         Accessor expectedAccessor = mock(Accessor.class);
//         // Stub the static method to return our mock accessor.
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("active")), eq("uniqueName"))).thenReturn(expectedAccessor);
//         // Act
//         Accessor result = factory.buildAccessor(field, Collections.emptyMap(), "uniqueName");
//         // Assert
//         assertSame(expectedAccessor, result, "Expected the accessor returned by the static factory");
//         // Verify that the static method was called exactly once with the expected arguments.
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("active")), eq("uniqueName")), times(1));
//     }

    /**
     * Verifies that a field of primitive type {@code boolean} results in an {@link Accessor}
     * created via {@link Accessor#createMethodAccessor} with the correct method name.
     */
//     @Test
//     void buildAccessor_returnsAccessor_forPrimitiveBooleanField() throws Exception {
//         // Arrange
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) boolean.class);
//         when(field.getName()).thenReturn("enabled");
//         Accessor expectedAccessor = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("enabled")), eq("uniqueName"))).thenReturn(expectedAccessor);
//         // Act
//         Accessor result = factory.buildAccessor(field, Collections.emptyMap(), "uniqueName");
//         // Assert
//         assertSame(expectedAccessor, result, "Expected the accessor returned by the static factory");
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("enabled")), eq("uniqueName")), times(1));
//     }

    /* --------------------------------------------------------------
     *  Empty field name – should produce method name "is".
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_emptyFieldName_primitiveBoolean() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) boolean.class);
//         when(field.getName()).thenReturn("");
//         Accessor expected = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("")), eq("User_empty"))).thenReturn(expected);
//         Accessor result = factory.buildAccessor(field, Collections.emptyMap(), "User_empty");
//         assertSame(expected, result);
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(eq(field), eq("is"), eq("User_empty")), times(1));
//     }

    /* --------------------------------------------------------------
     *  Single‑character field name – should capitalize after "is".
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_singleCharFieldName_primitiveBoolean() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) boolean.class);
//         when(field.getName()).thenReturn("x");
//         Accessor expected = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("x")), eq("User_x"))).thenReturn(expected);
//         Accessor result = factory.buildAccessor(field, Collections.emptyMap(), "User_x");
//         assertSame(expected, result);
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(eq(field), eq("isX"), eq("User_x")), times(1));
//     }

    /* --------------------------------------------------------------
     *  Field name already starts with "is" – should be left unchanged.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_fieldNameStartsWithIs_primitiveBoolean() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) boolean.class);
//         when(field.getName()).thenReturn("isReady");
//         Accessor expected = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("isReady")), eq("User_isReady"))).thenReturn(expected);
//         Accessor result = factory.buildAccessor(field, Collections.emptyMap(), "User_isReady");
//         assertSame(expected, result);
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(eq(field), eq("isReady"), eq("User_isReady")), times(1));
//     }

    /* --------------------------------------------------------------
     *  nonStandardGetters map is ignored.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_nonStandardGettersIgnored() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) Boolean.class);
//         when(field.getName()).thenReturn("active");
//         Map<Class<?>, Map<String, String>> nonStandard = Collections.singletonMap(Object.class, Collections.singletonMap("active", "getActive"));
//         Accessor expected = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("active")), eq("User_active"))).thenReturn(expected);
//         Accessor result = factory.buildAccessor(field, nonStandard, "User_active");
//         assertSame(expected, result);
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(eq(field), eq("isActive"), eq("User_active")), times(1));
//     }

    /* --------------------------------------------------------------
     *  null uniqueFieldName – should be passed through unchanged.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_nullUniqueFieldName_allowed() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) boolean.class);
//         when(field.getName()).thenReturn("active");
//         Accessor expected = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("active")), isNull())).thenReturn(expected);
//         Accessor result = factory.buildAccessor(field, Collections.emptyMap(), null);
//         assertSame(expected, result);
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(eq(field), eq("isActive"), isNull()), times(1));
//     }

    /* --------------------------------------------------------------
     *  empty uniqueFieldName – still forwarded.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_emptyUniqueFieldName_allowed() throws Exception {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) Boolean.class);
//         when(field.getName()).thenReturn("enabled");
//         Accessor expected = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("enabled")), eq(""))).thenReturn(expected);
//         Accessor result = factory.buildAccessor(field, Collections.emptyMap(), "");
//         assertSame(expected, result);
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(eq(field), eq("isEnabled"), eq("")), times(1));
//     }

    /* --------------------------------------------------------------
     *  Null field argument – should throw NullPointerException.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_nullField_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> factory.buildAccessor(null, Collections.emptyMap(), "any"));
//     }

    /* --------------------------------------------------------------
     *  Null field name – should result in NPE inside createIsName.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_nullFieldName_throwsNPE() {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) boolean.class);
//         when(field.getName()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> factory.buildAccessor(field, Collections.emptyMap(), "User_nullName"));
//     }

    /* --------------------------------------------------------------
     *  Null field type – should result in NPE when comparing.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_nullFieldType_throwsNPE() {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn(null);
//         when(field.getName()).thenReturn("active");
//         assertThrows(NullPointerException.class, () -> factory.buildAccessor(field, Collections.emptyMap(), "User_nullType"));
//     }

    /* --------------------------------------------------------------
     *  SecurityException from Field#getType – should propagate.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_securityException_propagates() {
//         Field field = mock(Field.class);
//         when(field.getName()).thenReturn("active");
//         when(field.getType()).thenThrow(new SecurityException("access denied"));
//         SecurityException thrown = assertThrows(SecurityException.class, () -> factory.buildAccessor(field, Collections.emptyMap(), "User_sec"));
//         assertEquals("access denied", thrown.getMessage());
//     }

    /* --------------------------------------------------------------
     *  Accessor.createMethodAccessor throws IllegalArgumentException –
     *  the factory must not swallow it.
     * -------------------------------------------------------------- */
//     @Test
//     void buildAccessor_accessorCreateThrowsIllegalArgumentException() {
//         Field field = mock(Field.class);
//         when(field.getType()).thenReturn((Class) boolean.class);
//         when(field.getName()).thenReturn("active");
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(eq(field), eq(IsMethodAccessorFactory.createIsName("active")), eq(""))).thenThrow(new IllegalArgumentException("bad unique name"));
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.buildAccessor(field, Collections.emptyMap(), ""));
//         assertEquals("bad unique name", thrown.getMessage());
//     }
}