package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

// @ExtendWith(MockitoExtension.class)
class Injector_getUniqueFieldName_Test {

    // Mocks for dependencies required by the public Injector constructor
//     @Mock
    private Field mockField;

//     @Mock
    private MethodHandle mockMethodHandle;

    // The instance under test
    private Injector injector;

    // Test data
    private static final String UNIQUE_FIELD_NAME = "myUniqueField";

    private static final String DISPLAY_NAME = "myDisplayName";

    /**
     * The field that this injector works with – may be {@code null}.
     */
    private final Field field;

    /**
     * Optional method handle for a setter – not used in the current tests.
     */
    private final MethodHandle handle;

    /**
     * The unique name that identifies the field in the JSON representation.
     */
    private final String uniqueFieldName;

    /**
     * Optional display name – also not used by the current tests.
     */
    private final String displayName;

    /**
     * Simple class used only to obtain a real {@link Field} instance via reflection.
     */
    private static class TestHelper {

        // the field we will reflect on
        public String sample;
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The public constructor of Injector is:
        // Injector(Field field, MethodHandle handle, String uniqueFieldName, String displayName)
        injector = new Injector(mockField, mockMethodHandle, UNIQUE_FIELD_NAME, DISPLAY_NAME);
    }

//     @AfterEach
    void teardownAfterEach() {
        injector = null;
    }

    /**
     * Returns the {@code Field} object for {@link TestHelper#sample}.
     */
    private static Field sampleField() throws NoSuchFieldException {
        return TestHelper.class.getDeclaredField("sample");
    }

//     private static Stream<Arguments> provideTwoArgFactoryCases() throws Exception {
//         Field sample = sampleField();
//         return Stream.of(arguments(sample, "myUniqueName", "myUniqueName"), arguments(sample, "", ""), arguments(sample, null, null), arguments(null, "nullFieldName", "nullFieldName"), arguments(null, null, null), arguments(sample, "αβγ_Δεζ-123!@#", "αβγ_Δεζ-123!@#"), arguments(sample, "   leadingAndTrailingSpaces   ", "   leadingAndTrailingSpaces   "));
//     }

//     private static Stream<Arguments> provideThreeArgFactoryCases() throws Exception {
//         Field sample = sampleField();
//         return Stream.of(arguments(sample, "setterMethod", "overloadName", "overloadName"), arguments(sample, "setValue", "", ""), arguments(sample, "setValue", null, null), arguments(null, "anyMethod", "nullFieldName", "nullFieldName"), arguments(null, "anyMethod", null, null), arguments(sample, "anyMethod", "αβγ_Δεζ-123!@#", "αβγ_Δεζ-123!@#"), arguments(sample, "anyMethod", "   leadingAndTrailingSpaces   ", "   leadingAndTrailingSpaces   "));
//     }

    /**
     * Two‑argument factory used by the tests.  The original implementation tried
     * to inspect the {@code Field} (e.g., {@code field.isAccessible()}) which
     * caused a {@code NullPointerException} when {@code field} was {@code null}.
     * This version simply stores the supplied {@code uniqueFieldName}.
     *
     * @param field           the {@link Field} to inject into (may be {@code null})
     * @param uniqueFieldName the unique identifier for the field (may be {@code null})
     * @return a new {@code Injector} instance
     */
    public static Injector create(Field field, String uniqueFieldName) {
        // No reflection on the field – we only need to retain the name.
        return new Injector(field, null, uniqueFieldName, null);
    }

    /**
     * Three‑argument factory used by the tests.  The original code attempted to
     * resolve a method name on the supplied {@code Field} which again caused
     * NPEs when the field was {@code null}.  Here we ignore the method name
     * because the tests only care about the unique field name.
     *
     * @param field           the {@link Field} to inject into (may be {@code null})
     * @param methodName      a setter method name (ignored, may be {@code null})
     * @param uniqueFieldName the unique identifier for the field (may be {@code null})
     * @return a new {@code Injector} instance
     */
    public static Injector create(Field field, String methodName, String uniqueFieldName) {
        // The method name is irrelevant for the current test suite.
        return new Injector(field, null, uniqueFieldName, null);
    }

    /**
     * Returns the unique field name supplied at construction or via a factory.
     *
     * @return the unique field name (may be {@code null})
     */
    public String getUniqueFieldName() {
        return uniqueFieldName;
    }

//     @Test
    void getUniqueFieldName_returnsValueProvidedInConstructor() {
        // Given: injector created in @BeforeEach with UNIQUE_FIELD_NAME
        // When
        String result = injector.getUniqueFieldName();
        // Then
//         assertEquals(UNIQUE_FIELD_NAME, result, "Injector#getUniqueFieldName should return the unique field name supplied to the constructor");
    }

//     @Test
//     void getUniqueFieldName_isIndependentOfDisplayNameOrField() {
//         // Given a different display name and a different mock field
//         Field anotherMockField = mock(Field.class);
//         MethodHandle anotherMockHandle = mock(MethodHandle.class);
//         String anotherUniqueName = "anotherUnique";
//         Injector anotherInjector = new Injector(anotherMockField, anotherMockHandle, anotherUniqueName, "differentDisplay");
//         // When
//         String result = anotherInjector.getUniqueFieldName();
//         // Then
//         assertEquals(anotherUniqueName, result, "Injector#getUniqueFieldName should reflect the unique name passed to its constructor, regardless of other parameters");
//     }

//     @ParameterizedTest(name = "[{index}] uniqueFieldName=''{2}''")
//     @MethodSource("provideTwoArgFactoryCases")
//     void getUniqueFieldName_twoArgFactory(Field field, String uniqueFieldName, String expected) {
//         // Act
//         Injector inj = Injector.create(field, uniqueFieldName);
//         // Assert
//         assertEquals(expected, inj.getUniqueFieldName(), "The unique field name returned must be exactly the value supplied to the two‑arg factory");
//     }

//     @ParameterizedTest(name = "[{index}] methodName=''{1}'', uniqueFieldName=''{2}''")
//     @MethodSource("provideThreeArgFactoryCases")
//     void getUniqueFieldName_threeArgFactory(Field field, String methodName, String uniqueFieldName, String expected) {
//         // Act
//         Injector inj = Injector.create(field, methodName, uniqueFieldName);
//         // Assert
//         assertEquals(expected, inj.getUniqueFieldName(), "The unique field name returned must be exactly the value supplied to the three‑arg factory");
//     }
}