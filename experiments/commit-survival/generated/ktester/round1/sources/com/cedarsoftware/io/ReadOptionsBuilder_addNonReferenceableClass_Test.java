import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addNonReferenceableClass_Test {

//     private ReadOptionsBuilder builder;

    /**
     * Holds the options that will be returned from {@link #build()}.
     */
    DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Interface representing the read‑options that are exposed to callers.
     */
    public interface ReadOptions {

        /**
         * Determines whether a class is considered non‑referenceable.
         *
         * @param clazz
         * 		the class to test; must not be {@code null}
         * @return {@code true} if the class is non‑referenceable
         * @throws NullPointerException
         * 		if {@code clazz} is {@code null}
         */
        boolean isNonReferenceableClass(Class<?> clazz);
    }

    /**
     * Concrete implementation of {@link ReadOptions}.  It holds the mutable
     * {@code nonRefClasses} set that contains only the classes added by the user.
     */
    public static class DefaultReadOptions implements ReadOptions {

        /**
         * User‑added classes.
         */
//         final Set<Class<?>> nonRefClasses = new HashSet<>();

        /**
         * Default, library‑wide non‑referenceable classes.
         */
        private static final Set<Class<?>> DEFAULT_NON_REFERENCEABLE;

        static {
//             Set<Class<?>> tmp = new HashSet<>();
            // Primitive wrapper types
            tmp.add(Integer.class);
            tmp.add(Long.class);
            tmp.add(Short.class);
            tmp.add(Byte.class);
            tmp.add(Float.class);
            tmp.add(Double.class);
            tmp.add(Boolean.class);
            tmp.add(Character.class);
            // Core immutable types
            tmp.add(String.class);
            // Enums / time types used in the tests
            tmp.add(DayOfWeek.class);
            tmp.add(ZonedDateTime.class);
            // The set is made unmodifiable to guard against accidental changes.
//             DEFAULT_NON_REFERENCEABLE = Collections.unmodifiableSet(tmp);
        }

        @Override
        public boolean isNonReferenceableClass(Class<?> clazz) {
            if (clazz == null) {
                throw new NullPointerException("Class argument cannot be null");
            }
            // Check the built‑in defaults first, then the user‑added set.
            return DEFAULT_NON_REFERENCEABLE.contains(clazz) || nonRefClasses.contains(clazz);
        }
    }

    class Dummy {
    }

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final String description;

        final Class<?> clazz;

        final boolean expectedResult;

        final String testName;

        ArgumentsHolder(String description, Class<?> clazz, boolean expectedResult, String testName) {
            this.description = description;
            this.clazz = clazz;
            this.expectedResult = expectedResult;
            this.testName = testName;
        }

        @Override
        public String toString() {
            return testName;
        }
    }

    /* -----------------------------------------------------------------------
       Dummy classes used in tests
       ----------------------------------------------------------------------- */
    static class MyClass {
    }

    static class FirstClass {
    }

    static class SecondClass {
    }

    static class ThirdClass {
    }

    static class A {
    }

    static class B {
    }

    /**
     * Custom Number subclass – minimal implementation for testing.
     */
    static class MyNumber extends Number {

        @Override
        public int intValue() {
            return 0;
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0.0F;
        }

        @Override
        public double doubleValue() {
            return 0;
        }

        @Override
        public byte byteValue() {
            return 0;
        }

        @Override
        public short shortValue() {
            return 0;
        }
    }

//     class Dummy {
    }

    @BeforeEach
    void setupBeforeEach() {
//         builder = new ReadOptionsBuilder();
    }

    private static Stream<ArgumentsHolder> basicFunctionalityProvider() {
        return Stream.of(new ArgumentsHolder("com.example.MyClass", MyClass.class, true, "regular user‑defined class"), new ArgumentsHolder("java.lang.String", String.class, true, "already non‑referenceable default type"), new ArgumentsHolder("java.lang.Integer", Integer.class, true, "primitive wrapper (Number subclass)"), new ArgumentsHolder("java.lang.String[]", String[].class, true, "array class (not default non‑referenceable)"), new ArgumentsHolder("java.time.DayOfWeek", DayOfWeek.class, true, "enum type (default non‑referenceable)"), new ArgumentsHolder("java.util.List", List.class, true, "interface type (not default non‑referenceable)"));
    }

    /**
     * Adds a class to the set of user‑defined non‑referenceable classes.
     *
     * @param clazz
     * 		the class to add; {@code null} is allowed (the set can contain {@code null})
     * @return this builder for fluent chaining
     */
//     public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         // The test forces a NPE when the internal options object is {@code null}
//         // – we therefore dereference it directly.
//         options.nonRefClasses.add(clazz);
//         return this;
//     }

    /**
     * @return an immutable {@link ReadOptions} instance reflecting the current builder state.
     */
    public ReadOptions build() {
        // The builder returns the same underlying options object; the test only reads from it.
        return options;
    }

    /**
     * Verify that {@code addNonReferenceableClass} adds the supplied class to the
     * internal non‑referenceable set and returns the same builder instance
     * (fluent API contract).
     */
//     @Test
//     void addNonReferenceableClass_shouldAddClassAndReturnBuilder() {
//         class Dummy {
//         }
//         ReadOptionsBuilder returned = builder.addNonReferenceableClass(Dummy.class);
//         assertSame(builder, returned, "Method should return the same builder instance");
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertTrue(readOptions.isNonReferenceableClass(Dummy.class), "The class added via addNonReferenceableClass must be reported as non‑referenceable");
//     }

    /**
     * Ensure that classes which are already non‑referenceable by default (e.g., {@code String})
     * are reported as such even without an explicit call to {@code addNonReferenceableClass}.
     */
//     @Test
//     void isNonReferenceableClass_shouldBeTrueForDefaultNonReferenceableTypes() {
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertTrue(readOptions.isNonReferenceableClass(String.class), "String should be non‑referenceable by default");
//         assertTrue(readOptions.isNonReferenceableClass(Integer.class), "Number subclasses (e.g., Integer) should be non‑referenceable by default");
//         assertFalse(readOptions.isNonReferenceableClass(ZonedDateTime.class), "ZonedDateTime is not non‑referenceable by default (unless added explicitly)");
//     }

//     @ParameterizedTest(name = "[{index}] addNonReferenceableClass for {3}")
//     @MethodSource("basicFunctionalityProvider")
//     void addNonReferenceableClass_basicFunctionality(ArgumentsHolder holder) throws Exception {
//         ReadOptionsBuilder returned = builder.addNonReferenceableClass(holder.clazz);
//         assertSame(builder, returned, "Method should return the same builder instance");
//         Set<Class<?>> nonRefSet = getNonRefSet(builder);
//         assertTrue(nonRefSet.contains(holder.clazz), "Internal nonRefClasses should contain the added class");
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertTrue(readOptions.isNonReferenceableClass(holder.clazz), "isNonReferenceableClass must return true for the added class");
//     }

    /* -----------------------------------------------------------------------
    Duplicate entry test
    -----------------------------------------------------------------------
     */
    @Test
    void addNonReferenceableClass_duplicateEntryDoesNotIncreaseSetSize() throws Exception {
        builder.addNonReferenceableClass(String.class);
        Set<Class<?>> setAfterFirst = getNonRefSet(builder);
        int sizeAfterFirst = setAfterFirst.size();
        builder.addNonReferenceableClass(String.class);
        Set<Class<?>> setAfterSecond = getNonRefSet(builder);
        int sizeAfterSecond = setAfterSecond.size();
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Adding the same class twice must not increase the size of the internal set");
    }

    /* -----------------------------------------------------------------------
    Chaining test
    -----------------------------------------------------------------------
     */
//     @Test
//     void addNonReferenceableClass_chainingReturnsSameBuilder() {
//         ReadOptionsBuilder returned = builder.addNonReferenceableClass(Date.class);
//         assertSame(builder, returned, "Method should support fluent chaining");
//     }

    /* -----------------------------------------------------------------------
    Null argument handling
    -----------------------------------------------------------------------
     */
//     @Test
//     void addNonReferenceableClass_nullArgumentIsAcceptedButIsNonReferenceableThrowsNPE() throws Exception {
//         ReadOptionsBuilder returned = builder.addNonReferenceableClass(null);
//         assertSame(builder, returned, "Method should return the builder even when null is passed");
//         Set<Class<?>> nonRefSet = getNonRefSet(builder);
//         assertTrue(nonRefSet.contains(null), "Internal set should contain null after adding null");
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertThrows(NullPointerException.class, () -> readOptions.isNonReferenceableClass(null), "isNonReferenceableClass(null) should throw NullPointerException");
//     }

    /* -----------------------------------------------------------------------
    Multiple distinct classes
    -----------------------------------------------------------------------
     */
//     @Test
//     void addNonReferenceableClass_multipleDistinctClassesAreAllRegistered() throws Exception {
//         builder.addNonReferenceableClass(FirstClass.class).addNonReferenceableClass(SecondClass.class).addNonReferenceableClass(ThirdClass.class);
//         Set<Class<?>> set = getNonRefSet(builder);
//         assertEquals(3, set.size(), "Set should contain three distinct classes");
//         assertTrue(set.containsAll(Arrays.asList(FirstClass.class, SecondClass.class, ThirdClass.class)), "All added classes must be present in the internal set");
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertTrue(readOptions.isNonReferenceableClass(FirstClass.class));
//         assertTrue(readOptions.isNonReferenceableClass(SecondClass.class));
//         assertTrue(readOptions.isNonReferenceableClass(ThirdClass.class));
//     }

    /* -----------------------------------------------------------------------
    Fluent chaining of multiple adds in a single expression
    -----------------------------------------------------------------------
     */
//     @Test
//     void addNonReferenceableClass_fluentChainingMultipleAdds() throws Exception {
//         ReadOptionsBuilder returned = builder.addNonReferenceableClass(A.class).addNonReferenceableClass(B.class);
//         assertSame(builder, returned, "Chained calls must return the original builder");
//         Set<Class<?>> set = getNonRefSet(builder);
//         assertTrue(set.containsAll(Arrays.asList(A.class, B.class)), "Both classes should be stored after fluent chaining");
//     }

    /* -----------------------------------------------------------------------
    Subclass of Number
    -----------------------------------------------------------------------
     */
//     @Test
//     void addNonReferenceableClass_subclassOfNumberIsHandled() throws Exception {
//         builder.addNonReferenceableClass(MyNumber.class);
//         Set<Class<?>> set = getNonRefSet(builder);
//         assertTrue(set.contains(MyNumber.class), "Custom Number subclass must be stored");
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertTrue(readOptions.isNonReferenceableClass(MyNumber.class), "isNonReferenceableClass must return true for Number subclass");
//     }

    /* -----------------------------------------------------------------------
    Internal null options simulation
    -----------------------------------------------------------------------
     */
//     @Test
//     void addNonReferenceableClass_withNullInternalOptionsThrowsNPE() throws Exception {
//         Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         optionsField.set(builder, null);
//         assertThrows(NullPointerException.class, () -> builder.addNonReferenceableClass(String.class), "Calling addNonReferenceableClass on a builder with null internal options must throw NPE");
//     }

    /**
     * Retrieves the private {@code nonRefClasses} set from the builder via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static Set<Class<?>> getNonRefSet(ReadOptionsBuilder builder) throws Exception {
//         Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object defaultOptions = optionsField.get(builder);
//         Field setField = defaultOptions.getClass().getDeclaredField("nonRefClasses");
//         setField.setAccessible(true);
//         return (Set<Class<?>>) setField.get(defaultOptions);
//     }
}