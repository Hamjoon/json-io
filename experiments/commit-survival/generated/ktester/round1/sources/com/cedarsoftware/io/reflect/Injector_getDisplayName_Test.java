package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;

// @ExtendWith(MockitoExtension.class)
class Injector_getDisplayName_Test {

    private Injector injector;

    private String expectedDisplayName;

    /**
     * The field that will be injected into.
     */
    private final Field field;

    /**
     * A MethodHandle that can set the value of {@link #field}.
     */
    private final MethodHandle setterHandle;

    /**
     * A unique name used by the resolver – not relevant for the display‑name tests.
     */
    private final String uniqueFieldName;

    /**
     * The name that should be shown to the user (e.g. in error messages).
     */
    private String displayName;

    /**
     * Simple class used only to obtain a {@link Field} instance for the tests.
     */
    private static class Sample {

        public String sampleField;
    }

//     @BeforeEach
    void setupBeforeEach() throws IllegalAccessException, NoSuchFieldException {
        // 1️⃣ Obtain a reflective Field object.
        Field field = Sample.class.getDeclaredField("sampleField");
        // 2️⃣ Create a MethodHandle that can set the field – this is the handle required by the
        //    public Injector constructor.  Using MethodHandles.lookup() keeps the test free of any
        //    external libraries.
        MethodHandle setterHandle = MethodHandles.lookup().unreflectSetter(field);
        // 3️⃣ Define the unique field name and the display name we want to test.
        String uniqueFieldName = "uniqueSampleField";
        expectedDisplayName = "displayNameForSampleField";
        // 4️⃣ Instantiate the class under test via its public constructor.
        injector = new Injector(field, setterHandle, uniqueFieldName, expectedDisplayName);
    }

//     @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        injector = null;
    }

    /**
     * Helper that creates an {@link Injector} for {@link Sample#sampleField} and
     * overwrites its private {@code displayName} field with {@code newDisplayName}.
     */
    private static Injector createInjectorWithDisplayName(String newDisplayName) throws Exception {
        // Obtain the field we will inject into.
        Field field = Sample.class.getDeclaredField("sampleField");
        // Use the public factory that only needs the field and a unique name.
        // The exact value of the unique name is irrelevant for the getter tests.
        Injector injector = Injector.create(field, "uniqueSampleField");
        // Overwrite the private final field `displayName` via reflection.
        // This works for testing purposes even though the field is final.
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);
        displayNameField.set(injector, newDisplayName);
        return injector;
    }

//     private static Stream<Arguments> normalDisplayNameProvider() {
//         return Stream.of(Arguments.of("Non‑empty normal string", "User Name", "User Name"), Arguments.of("Empty string", "", ""), Arguments.of("Null value (possible via reflection)", null, null));
//     }

//     private static Stream<Arguments> specialDisplayNameProvider() {
//         String longString = "a".repeat(10_000);
//         return Stream.of(Arguments.of("Leading and trailing whitespace preserved", "   leading and trailing spaces   "), Arguments.of("Unicode characters (snowman and emoji)", "\u2603 Snowman \uD83D\uDE00"), Arguments.of("Newline and tab characters preserved", "Line1\nLine2\tTabbed"), Arguments.of("Escaped quotes and backslashes preserved", "Quotes \" and backslash \\\\"), Arguments.of("Very long string (10,000 characters) preserved", longString));
//     }

    /**
     * Factory method that creates an {@link Injector} using the field name as the
     * display name.
     *
     * @param field           the field to be injected
     * @param uniqueFieldName a unique identifier for the field (internal use)
     * @return a fully‑initialised {@link Injector}
     */
    public static Injector create(Field field, String uniqueFieldName) {
        try {
            MethodHandle setter = MethodHandles.lookup().unreflectSetter(field);
            // According to the test expectations the display name is the unique field name.
            return new Injector(field, setter, uniqueFieldName, uniqueFieldName);
        } catch (IllegalAccessException e) {
            // Wrap checked exception in an unchecked one – the library historically does this.
            throw new RuntimeException("Unable to create setter handle for field " + field, e);
        }
    }

    /**
     * Factory method that creates an {@link Injector} using a supplied method name
     * as the display name.
     *
     * @param field           the field to be injected
     * @param methodName      the method name that should be reported as the display name
     * @param uniqueFieldName a unique identifier for the field (internal use)
     * @return a fully‑initialised {@link Injector}
     */
    public static Injector create(Field field, String methodName, String uniqueFieldName) {
        try {
            MethodHandle setter = MethodHandles.lookup().unreflectSetter(field);
            // The display name is the method name, not the unique field name.
            return new Injector(field, setter, uniqueFieldName, methodName);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Unable to create setter handle for field " + field, e);
        }
    }

    /**
     * Returns the display name that was supplied either via the constructor or
     * one of the {@code create(...)} factory methods.
     *
     * @return the display name (may be {@code null})
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the field that this injector works on.
     */
    public Field getField() {
        return field;
    }

    /**
     * Returns the MethodHandle used to set the field value.
     */
    public MethodHandle getSetterHandle() {
        return setterHandle;
    }

    /**
     * Returns the unique name used internally by the resolver.
     */
    public String getUniqueFieldName() {
        return uniqueFieldName;
    }

//     @Test
//     @DisplayName("getDisplayName() returns the display name supplied to the constructor")
    void getDisplayName_returnsConstructorValue() {
        // GIVEN – injector is prepared in @BeforeEach
        // WHEN
        String actual = injector.getDisplayName();
        // THEN
//         assertEquals(expectedDisplayName, actual, "Injector.getDisplayName() should return the value passed to the constructor");
    }

//     @Test
//     @DisplayName("getDisplayName() correctly returns null when constructor receives null")
//     void getDisplayName_returnsNullWhenConstructorSuppliedNull() throws IllegalAccessException, NoSuchFieldException {
//         // GIVEN
//         Field field = Sample.class.getDeclaredField("sampleField");
//         MethodHandle setterHandle = MethodHandles.lookup().unreflectSetter(field);
//         Injector injectorWithNullDisplayName = new Injector(field, setterHandle, "uniqueField", null);
//         // WHEN
//         String actual = injectorWithNullDisplayName.getDisplayName();
//         // THEN
//         assertNull(actual, "Injector.getDisplayName() should return null if constructed with null");
//     }

//     @ParameterizedTest(name = "[{index}] displayName=\"{1}\" → expected=\"{2}\"")
//     @MethodSource("normalDisplayNameProvider")
//     void getDisplayName_normalCases(String description, String displayName, String expected) throws Exception {
//         // GIVEN an Injector whose displayName has been forced to `displayName`
//         Injector injector = createInjectorWithDisplayName(displayName);
//         // WHEN
//         String actual = injector.getDisplayName();
//         // THEN
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("specialDisplayNameProvider")
//     void getDisplayName_specialCases(String description, String displayName) throws Exception {
//         // GIVEN
//         Injector injector = createInjectorWithDisplayName(displayName);
//         // WHEN
//         String actual = injector.getDisplayName();
//         // THEN
//         assertEquals(displayName, actual, description);
//     }

//     @Test
//     @DisplayName("create(Field, uniqueFieldName) uses the field name as displayName")
//     void getDisplayName_fromCreateWithField() throws Exception {
//         // GIVEN
//         Field field = Sample.class.getDeclaredField("sampleField");
//         Injector injector = Injector.create(field, "myField");
//         // WHEN
//         String actual = injector.getDisplayName();
//         // THEN
//         assertEquals("myField", actual, "Injector created via create(Field, uniqueFieldName) should return the field name");
//     }

//     @Test
//     @DisplayName("create(Field, methodName, uniqueFieldName) uses the method name as displayName")
//     void getDisplayName_fromCreateWithMethod() throws Exception {
//         // GIVEN
//         Field field = Sample.class.getDeclaredField("sampleField");
//         Injector injector = Injector.create(field, "setValue", "unique");
//         // WHEN
//         String actual = injector.getDisplayName();
//         // THEN
//         assertEquals("setValue", actual, "Injector created via create(Field, methodName, uniqueFieldName) should return the method name");
//     }
}