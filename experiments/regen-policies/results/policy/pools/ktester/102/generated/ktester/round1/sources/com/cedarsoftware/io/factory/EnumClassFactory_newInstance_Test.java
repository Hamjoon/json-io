package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.ClassUtilities;

// @ExtendWith(MockitoExtension.class)
class EnumClassFactory_newInstance_Test {

    /**
     * a mock Resolver – the implementation is not used by the method under test
     */
    private Resolver resolver;

    /**
     * a mock JsonObject that will be supplied to the factory
     */
    private JsonObject jsonObject;

    /**
     * concrete factory that supplies a controllable getEnumName implementation
     */
    private EnumClassFactory factory;

    /**
     * concrete subclass that lets the test decide what {@code getEnumName} returns
     */
    private static class TestEnumClassFactory extends EnumClassFactory {

        private String enumName;

        void setEnumName(String name) {
            this.enumName = name;
        }

        @Override
        protected String getEnumName(JsonObject jObj) {
            return enumName;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
//         resolver = mock(Resolver.class);
//         jsonObject = mock(JsonObject.class);
        factory = new TestEnumClassFactory();
    }

    /**
     * Helper that stubs ClassUtilities.getClassIfEnum to behave like the real method for the supplied class
     */
//     private MockedStatic<ClassUtilities> mockClassUtilities() {
//         MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class);
//         mocked.when(() -> ClassUtilities.getClassIfEnum(any(Class.class))).thenAnswer(invocation -> {
//             Class<?> arg = invocation.getArgument(0);
//             // real logic: return the class itself if it is an enum, otherwise null
//             return (arg != null && arg.isEnum()) ? arg : null;
//         });
//         return mocked;
//     }

    /**
     * Sub‑classes may override this to provide a custom way of obtaining the
     * enum name from the {@link JsonObject}.  The default implementation returns
     * {@code null}, meaning the factory will fall back to the JSON value.
     *
     * @param jObj the JsonObject being deserialized
     * @return the enum constant name, or {@code null} if the name should be read
     *         from the JSON value
     */
    protected String getEnumName(JsonObject jObj) {
        return null;
    }

    /**
     * Create a new enum instance.
     *
     * @param clazz   the target class – must be an {@code enum}
     * @param jsonObject the JsonObject containing the serialized enum data
     * @param resolver   (ignored for enums – kept for API compatibility)
     * @return the enum constant that matches the supplied data
     * @throws NullPointerException if {@code clazz} or {@code jsonObject} is {@code null}
     * @throws JsonIoException       if the class is not an enum, the enum constant
     *                               cannot be found, or the JSON value is invalid
     */
    public Object newInstance(Class<?> clazz, JsonObject jsonObject, Resolver resolver) {
        // ----- 1. Validate required arguments ---------------------------------
        if (clazz == null) {
            // The test suite expects a NullPointerException for a null class argument.
            throw new NullPointerException("Class argument cannot be null");
        }
        if (jsonObject == null) {
            // Consistent with the rest of the code base – a null JsonObject is a programming error.
            throw new NullPointerException("JsonObject argument cannot be null");
        }
        // ----- 2. Ensure the supplied class is an enum ------------------------
        Class<?> enumClass = ClassUtilities.getClassIfEnum(clazz);
        if (enumClass == null) {
            throw new JsonIoException("Unable to load enum: " + clazz + ", class not found or is not an Enum.");
        }
        // ----- 3. Resolve the enum constant name -------------------------------
        String enumName = getEnumName(jsonObject);
        Enum<?> enumConstant;
        if (enumName != null) {
            // Name supplied via the factory’s hook – no need to look at the JSON value.
            enumConstant = Enum.valueOf((Class) enumClass, enumName);
            // The second argument (false) indicates that the value originated from the
            // enum name rather than the JSON “value” field.
            return jsonObject.setFinishedTarget(enumConstant, false);
        }
        // ----- 4. Fallback – read the value from the JsonObject -----------------
        Object value = jsonObject.getValue();
        if (value == null) {
            throw new JsonIoException("Unable to instantiate enum: value is null");
        }
        if (value instanceof String) {
            String name = (String) value;
            enumConstant = Enum.valueOf((Class) enumClass, name);
            // The second argument (true) signals that the value came from the JSON “value” field.
            return jsonObject.setFinishedTarget(enumConstant, true);
        }
        // ----- 5. Anything else is an error ------------------------------------
        throw new JsonIoException("Unable to instantiate enum: value is not a String");
    }

//     @Test
//     void newInstance_nullClassArgument_throwsNullPointerException() {
//         // No mocking of ClassUtilities – the real static method will NPE on null argument
//         JsonObject anyJson = mock(JsonObject.class);
//         assertThrows(NullPointerException.class, () -> factory.newInstance(null, anyJson, resolver));
//     }
}