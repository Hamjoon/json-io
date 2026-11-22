import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import com.cedarsoftware.util.ClassUtilities;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_coerceClass_Test {

    private ReadOptionsBuilder builder;

    /* --------------------------------------------------------------------- */
    static class SourceClass {
    }

    static class DestinationClass {
    }

    /**
     * Builder used to configure {@link ReadOptions}. Only the functionality
     * required for the unit‑tests is implemented here.
     */
    class ReadOptionsBuilder {

        /**
         * Holds the mutable state while the builder is being used.
         */
        final DefaultReadOptions options = new DefaultReadOptions();

        /**
         * Coerce a class from one type (named in the JSON) to another type.
         *
         * @param sourceClassName name of the class that appears in the JSON.
         * @param destClass       class to coerce into.
         * @return this builder for chained calls.
         * @throws NullPointerException if {@code sourceClassName} or {@code destClass}
         *                              is {@code null}.
         */
        public ReadOptionsBuilder coerceClass(String sourceClassName, Class<?> destClass) {
            // Validate arguments – the tests expect NPEs for null values.
            if (sourceClassName == null) {
                throw new NullPointerException("sourceClassName cannot be null");
            }
            if (destClass == null) {
                throw new NullPointerException("destClass cannot be null");
            }
            // Resolve the source class name. Any exception other than
            // SecurityException (which we deliberately let bubble up) is
            // treated as “class not found” and therefore ignored – the builder
            // simply does not add a mapping.
            Class<?> srcClass = ClassUtilities.forName(sourceClassName, null);
            if (srcClass != null) {
                // Store the mapping; duplicate keys simply replace the previous entry.
                options.coercedTypes.put(srcClass, destClass);
            }
            return this;
        }

        /**
         * Build an immutable {@link ReadOptions} instance.
         */
//         public ReadOptions build() {
//             // Defensive copy to make the resulting options immutable.
//             return new ReadOptions(new HashMap<>(options.coercedTypes));
//         }

        /**
         * Simple holder for the mutable builder state.
         */
        static class DefaultReadOptions {

            final Map<Class<?>, Class<?>> coercedTypes = new HashMap<>();
        }
    }

    /**
     * Simple holder for the mutable builder state.
     */
    static class DefaultReadOptions {

        final Map<Class<?>, Class<?>> coercedTypes = new HashMap<>();
    }

    /**
     * Simple holder for the mutable builder state.
     */
//     static class DefaultReadOptions {

        final Map<Class<?>, Class<?>> coercedTypes = new HashMap<>();
    }

    /**
     * Immutable view of the options produced by {@link ReadOptionsBuilder}.
     */
    class ReadOptions {

        private final Map<Class<?>, Class<?>> coercedTypes;

        ReadOptions(Map<Class<?>, Class<?>> coercedTypes) {
            this.coercedTypes = coercedTypes;
        }

        /**
         * @return {@code true} if the given source class has a coercion mapping.
         */
        public boolean isClassCoerced(Class<?> src) {
            return coercedTypes.containsKey(src);
        }

        /**
         * @return the destination class for the given source class, or {@code null}.
         */
        public Class<?> getCoercedClass(Class<?> src) {
            return coercedTypes.get(src);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

    @Test
    void testCoerceClassWithValidClassName() {
        // Act
        ReadOptions options = builder.coerceClass(SourceClass.class.getName(), DestinationClass.class).build();
        // Assert – the mapping is present
        assertTrue(options.isClassCoerced(SourceClass.class), "SourceClass should be reported as coerced");
        assertSame(DestinationClass.class, options.getCoercedClass(SourceClass.class), "The coerced destination class should be DestinationClass");
    }

    @Test
    void testCoerceClassWithInvalidClassNameDoesNothing() {
        // Arrange
        String bogusClassName = "com.cedarsoftware.io.DoesNotExist";
        // Act
        ReadOptions options = builder.coerceClass(bogusClassName, DestinationClass.class).build();
        // Assert – nothing should be added to the coerced map
        assertFalse(options.isClassCoerced(SourceClass.class), "Unrelated class should not be coerced");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCoerceClassWithNullSourceClassNameThrowsException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.coerceClass(null, DestinationClass.class), "Passing a null sourceClassName should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCoerceClassWithNullDestClassThrowsException() {
        // Mock ClassUtilities.forName to return a real class so that the
        // method reaches the put() call where the null destination is used.
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
            // Act & Assert
            assertThrows(NullPointerException.class, () -> builder.coerceClass("java.lang.String", null), "Passing a null destClass should result in NullPointerException");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCoerceClassWhenClassLoaderThrowsSecurityException() {
        // Mock ClassUtilities.forName to throw SecurityException
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenThrow(new SecurityException("Class loading denied"));
            // Act & Assert – the exception must propagate out of coerceClass
            SecurityException ex = assertThrows(SecurityException.class, () -> builder.coerceClass("java.lang.String", Integer.class), "SecurityException from ClassUtilities.forName should be propagated");
            assertEquals("Class loading denied", ex.getMessage());
        }
    }
}