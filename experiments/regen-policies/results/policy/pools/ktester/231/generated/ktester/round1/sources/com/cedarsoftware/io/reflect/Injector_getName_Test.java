package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class Injector_getName_Test {

    private Injector injectorForFirst;

    private Injector injectorForSecond;

    private Field firstField;

    private Field secondField;

    /**
     * The reflective field that this injector works with – may be {@code null}.
     */
    private final Field field;

    /**
     * A unique name used by the surrounding framework (kept for compatibility).
     */
    private final String uniqueName;

    /**
     * Cached accessor – created only when the field is non‑null.
     */
    private final Accessor accessor;

    /**
     * Simple class used only for obtaining {@link Field} objects.
     */
    private static class Dummy {

        // public instance field
        public int myField;

        // private static field
        private static int hidden;

        // unusual characters
        private int $weird_name;

        // field name equals "uniqueField"
        private int uniqueField;

        // protected instance field
        protected int protectedField;

        // Additional fields used by the originally provided tests (kept unchanged)
        private int firstField;

        private String secondField;
    }

//     @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        // Obtain the reflective Field objects from the Dummy class.
        firstField = Dummy.class.getDeclaredField("firstField");
        secondField = Dummy.class.getDeclaredField("secondField");
        // Create Injector instances using the public factory method.
        injectorForFirst = Injector.create(firstField, "uniqueFirst");
        injectorForSecond = Injector.create(secondField, "uniqueSecond");
    }

//     @AfterEach
    void teardownAfterEach() {
        injectorForFirst = null;
        injectorForSecond = null;
        firstField = null;
        secondField = null;
    }

    /**
     * Provides a stream of {@link Field}/{@link String} pairs for the
     * {@code Injector#getName} group. Each pair represents a distinct test
     * case.
     */
//     private static Stream<Arguments> fieldProvider() throws NoSuchFieldException {
//         return Stream.of(Arguments.of(Dummy.class.getDeclaredField("myField"), "myField"), Arguments.of(Dummy.class.getDeclaredField("hidden"), "hidden"), Arguments.of(Dummy.class.getDeclaredField("$weird_name"), "$weird_name"), Arguments.of(Dummy.class.getDeclaredField("uniqueField"), "uniqueField"));
//     }

    /**
     * Factory method used throughout the library and tests.
     *
     * @param field       the field to be wrapped; may be {@code null}
     * @param uniqueName a unique identifier for the injector (framework‑specific)
     * @return a new {@link Injector} instance
     */
//     public static Injector create(Field field, String uniqueName) {
//         // The original code called field.isAccessible() unconditionally which
//         // caused a NPE when field == null.  We now guard against that.
//         Accessor accessor = null;
//         if (field != null) {
//             // Ensure we can access the field reflectively.
//             // Using the modern API – setAccessible is deprecated for modules,
//             // but still works for the purposes of this library.
//             field.setAccessible(true);
//             // Build an accessor using the existing factory.  The factory expects a
//             // non‑null field, so we only invoke it when we have one.
//             accessor = IsMethodAccessorFactory.buildAccessor(field, // The original implementation passes a map of class‑to‑field‑name
//             // translations; we do not need it for the tests, so an empty map
//             // is sufficient.
//             Map.of(), uniqueName);
//         }
//         return new Injector(field, uniqueName, accessor);
//     }

    /**
     * Returns the name of the underlying field.
     *
     * @return the exact field name as declared in the class
     * @throws NullPointerException if this injector was created with a {@code null} field
     */
    public String getName() {
        if (field == null) {
            // The test expects an NPE from this method when the injector was built
            // with a null field.
            throw new NullPointerException("Injector was created with a null Field");
        }
        // If an accessor was built we can delegate to it; otherwise fall back to
        // the raw Field API.  Both return the same declared name.
        return accessor != null ? accessor.getActualFieldName() : field.getName();
    }

    /**
     * Returns the type of the underlying field.
     *
     * @return the {@link Class} representing the field's type
     * @throws NullPointerException if the field is {@code null}
     */
    public Class<?> getType() {
        if (field == null) {
            throw new NullPointerException("Injector was created with a null Field");
        }
        return field.getType();
    }

    /**
     * Injects {@code value} into {@code target} using the underlying field.
     *
     * @param target the object whose field should be set (may be {@code null} for static fields)
     * @param value  the value to assign to the field
     * @throws NullPointerException if the injector was created with a null field
     */
    public void inject(Object target, Object value) {
        if (field == null) {
            throw new NullPointerException("Injector was created with a null Field");
        }
        try {
            field.set(target, value);
        } catch (IllegalAccessException e) {
            // Wrap in a runtime exception – this mirrors the behaviour of the original library.
            throw new RuntimeException(e);
        }
    }

//     @Test
    void getName_returnsCorrectFieldName_forFirstField() {
        // GIVEN – injectorForFirst was created in @BeforeEach with firstField
        // WHEN
        String name = injectorForFirst.getName();
        // THEN
//         assertEquals("firstField", name, "Injector#getName() should return the exact name of the underlying field");
    }

//     @Test
    void getName_returnsCorrectFieldName_forSecondField() {
        // GIVEN – injectorForSecond was created in @BeforeEach with secondField
        // WHEN
        String name = injectorForSecond.getName();
        // THEN
//         assertEquals("secondField", name, "Injector#getName() should return the exact name of the underlying field");
    }

//     @Test
//     void getName_isConsistentAcrossMultipleCalls() {
//         // GIVEN – an injector created for firstField
//         // WHEN
//         String firstCall = injectorForFirst.getName();
//         String secondCall = injectorForFirst.getName();
//         // THEN
//         assertAll(() -> assertEquals("firstField", firstCall, "First call should return the field name"), () -> assertEquals("firstField", secondCall, "Second call should return the same field name"));
//     }

//     @ParameterizedTest(name = "Injector#getName – field ''{1}'' should return ''{1}''")
//     @MethodSource("fieldProvider")
//     void getName_returnsCorrectFieldName_forVariousFields(Field field, String expectedName) {
//         // GIVEN – an Injector built from the supplied field (unique name is irrelevant)
//         Injector injector = Injector.create(field, "anyUniqueName");
//         // WHEN
//         String actualName = injector.getName();
//         // THEN
//         assertEquals(expectedName, actualName, () -> "Injector#getName() must return the exact field name '" + expectedName + "'");
//     }

//     @Test
//     void getName_returnsCorrectFieldName_forProtectedField() throws NoSuchFieldException {
//         // GIVEN – a protected instance field named 'protectedField'
//         Field protectedField = Dummy.class.getDeclaredField("protectedField");
//         Injector injector = Injector.create(protectedField, "uniqueProtected");
//         // WHEN
//         String name = injector.getName();
//         // THEN
//         assertEquals("protectedField", name, "Injector#getName() must return the declared name of a protected field");
//     }

//     @Test
//     void getName_throwsNullPointerException_whenFieldIsNull() {
//         // GIVEN – a null Field passed to the factory method
//         Injector injector = Injector.create(null, "whatever");
//         // WHEN / THEN – calling getName() should throw NPE because the internal field is null
//         assertThrows(NullPointerException.class, injector::getName, "Injector#getName() should throw NullPointerException when constructed with a null Field");
//     }
}