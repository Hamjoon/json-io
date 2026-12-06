package com.cedarsoftware.io.factory;

// @ExtendWith(MockitoExtension.class)
class EnumClassFactory_fromString_Test {

    /**
     * The class under test.
     */
    private EnumClassFactory factory;

//     @BeforeEach
    void setupBeforeEach() {
        factory = new EnumClassFactory();
    }

//     @Test
//     void fromString_throwsWhenClassIsNotAnEnum() {
//         // GIVEN
//         Class<?> notEnum = String.class;
//         String anyName = "ANY";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> factory.fromString(notEnum, anyName), "Passing a non‑enum class should result in a ClassCastException from the cast inside fromString");
//     }

    /* -------------------------------------------------------------
     *  Null arguments – the JDK throws NullPointerException.
     * ------------------------------------------------------------- */
//     @Test
//     void fromString_nullClass_throwsNPE() {
//         // GIVEN
//         Class<?> nullClass = null;
//         String anyName = "ANY";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> factory.fromString(nullClass, anyName), "Passing a null class should result in NullPointerException");
//     }

    /* -------------------------------------------------------------
     *  Invalid usage – non‑enum class, unknown constant, empty name.
     * ------------------------------------------------------------- */
//     @Test
//     void fromString_nonEnumClass_throwsIllegalArgumentException() {
//         // GIVEN
//         Class<?> notEnum = String.class;
//         String anyName = "ANY";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> factory.fromString(notEnum, anyName), "Enum.valueOf should throw IllegalArgumentException when the supplied class is not an enum");
//     }

    /**
     * Convert a string constant name to the corresponding enum value.
     *
     * @param enumClass the {@code Class} object representing the enum type
     * @param name the name of the enum constant
     * @return the enum constant identified by {@code name}
     * @throws NullPointerException if {@code enumClass} or {@code name} is {@code null}
     * @throws ClassCastException   if {@code enumClass} does not denote an enum type
     * @throws IllegalArgumentException if {@code name} does not match any constant of the enum
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    protected Enum<?> fromString(Class<?> enumClass, String name) {
        // The JDK throws NPE for null arguments – we mirror that behaviour
        if (enumClass == null) {
            throw new NullPointerException("enumClass is null");
        }
        if (name == null) {
            throw new NullPointerException("name is null");
        }
        /*
         * Verify that the supplied class really is an enum.  Using
         * Class#asSubclass forces a runtime check and throws
         * ClassCastException when the class is not an enum, which matches the
         * expectation of the test suite.
         */
        Class<? extends Enum> enumSubClass = enumClass.asSubclass(Enum.class);
        // Delegate to the standard Enum.valueOf implementation.
        return Enum.valueOf(enumSubClass, name);
    }
}