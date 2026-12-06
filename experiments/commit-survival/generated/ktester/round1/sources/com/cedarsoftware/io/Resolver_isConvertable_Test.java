// import com.cedarsoftware.util.io.JsonObject;
// import com.cedarsoftware.util.io.Injector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Resolver_isConvertable_Test {

    @Mock
//     private ReadOptions mockReadOptions;

    @Mock
//     private ReferenceTracker mockReferenceTracker;

    @Mock
//     private Converter mockConverter;

    // the instance under test
//     private Resolver resolver;

    class Custom {
    }

    /**
     * Minimal concrete subclass of {@link Resolver}.
     */
//     private static class TestResolver extends Resolver {

//         TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // ----------------------------------------------------------------- //
        // Stub implementations of abstract members – they are never invoked
        // by the method under test.
        // ----------------------------------------------------------------- //
//         @Override
//         protected void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
//             // no‑op
//         }

//         @Override
//         protected void cleanup() {
//             // no‑op
//         }

//         @Override
//         protected Object createInstance(JsonObject jsonObj) {
//             return null;
//         }

//         @Override
//         protected Object createInstanceUsingClassFactory(Class<?> c, JsonObject jsonObj) {
//             return null;
//         }

//         @Override
//         protected Object createJavaFromJson(Object root) {
//             return null;
//         }

//         @Override
//         protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
//             return null;
//         }

//         @Override
//         protected void traverseArray(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         protected void traverseCollection(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         public void traverseFields(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         protected void traverseMap(JsonObject jsonObj) {
//             // no‑op
//         }
    }

    /**
     * Dummy user‑defined class that is not in the convertable set.
     */
    private static class NonConvertableClass {
    }

//     class Custom {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for every test method.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    private static Stream<Arguments> positiveCases() {
        return Stream.of(Arguments.of(Integer.class, true, "Primitive wrapper Integer is listed in convertableValues."), Arguments.of(int.class, true, "Primitive int type name is \"int\", which is in the set."), Arguments.of(Boolean.class, true, "Boolean wrapper is convertable."), Arguments.of(String.class, true, "String type is listed."), Arguments.of(Date.class, true, "java.util.Date is in the convertable set."), Arguments.of(LocalDate.class, true, "LocalDate is part of the allowed time types."), Arguments.of(BigDecimal.class, true, "BigDecimal is listed."), Arguments.of(URL.class, true, "URL is a convertable value."));
    }

    private static Stream<Arguments> additionalPositiveCases() {
        return Stream.of(Arguments.of(Character.class, true, "Character wrapper is listed in convertableValues."), Arguments.of(AtomicInteger.class, true, "AtomicInteger is explicitly listed."), Arguments.of(ZoneId.class, true, "ZoneId is part of the time related convertable types."), Arguments.of(Timestamp.class, true, "SQL Timestamp is listed."), Arguments.of(BigInteger.class, true, "BigInteger is in the convertable set."), Arguments.of(UUID.class, true, "UUID class is listed."), Arguments.of(Duration.class, true, "Duration is listed among time types."), Arguments.of(Instant.class, true, "Instant is a convertable time type."), Arguments.of(LocalDateTime.class, true, "LocalDateTime is listed."), Arguments.of(Year.class, true, "Year is part of the allowed types."));
    }

    private static Stream<Arguments> negativeCases() {
        return Stream.of(Arguments.of(ArrayList.class, false, "ArrayList is not in the convertable set."), Arguments.of(HashMap.class, false, "HashMap is not listed."), Arguments.of(Month.class, false, "Enum Month is not a convertable value."), Arguments.of(char.class, false, "Primitive char is deliberately excluded."), Arguments.of(int[].class, false, "Array type name \"[I\" is not in the set."), Arguments.of(Resolver_isConvertable_Test.NonConvertableClass.class, false, "User‑defined class not listed in convertableValues."));
    }

    @Test
    void isConvertable_returnsTrueForPrimitiveInt() {
        assertTrue(resolver.isConvertable(int.class), "int (primitive) should be considered convertable");
    }

    @Test
    void isConvertable_returnsTrueForWrapperInteger() {
        assertTrue(resolver.isConvertable(Integer.class), "java.lang.Integer should be considered convertable");
    }

    @Test
    void isConvertable_returnsTrueForAtomicInteger() {
        assertTrue(resolver.isConvertable(AtomicInteger.class), "java.util.concurrent.atomic.AtomicInteger should be considered convertable");
    }

    @Test
    void isConvertable_returnsTrueForString() {
        assertTrue(resolver.isConvertable(String.class), "java.lang.String should be considered convertable");
    }

    @Test
    void isConvertable_returnsFalseForNonConvertableType() {
        assertFalse(resolver.isConvertable(List.class), "java.util.List is not listed as a convertable type");
    }

    @Test
    void isConvertable_returnsFalseForCharPrimitive() {
        assertFalse(resolver.isConvertable(char.class), "char (primitive) is explicitly excluded from the convertable set");
    }

    @Test
    void isConvertable_returnsFalseForCustomClass() {
        class Custom {
        }
        assertFalse(resolver.isConvertable(Custom.class), "User‑defined classes should not be considered convertable");
    }

    /**
     * Positive test cases – all types that are listed in {@code convertableValues}
     * should return {@code true}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("positiveCases")
    void isConvertable_returnsTrueForPositiveCases(Class<?> type, boolean expected, String description) {
        assertEquals(expected, resolver.isConvertable(type), () -> "Expected " + expected + " for type " + type.getName() + ": " + description);
    }

    /**
     * Additional positive cases (the second JSON group).  Kept separate to
     * demonstrate handling of multiple groups.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalPositiveCases")
    void isConvertable_returnsTrueForAdditionalPositiveCases(Class<?> type, boolean expected, String description) {
        assertEquals(expected, resolver.isConvertable(type), description);
    }

    /**
     * Negative test cases – types not present in {@code convertableValues}
     * must return {@code false}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeCases")
    void isConvertable_returnsFalseForNegativeCases(Class<?> type, boolean expected, String description) {
        assertEquals(expected, resolver.isConvertable(type), description);
    }

    /**
     * Edge case: passing {@code null} should throw {@link NullPointerException}
     * because the implementation dereferences {@code type.getName()}.
     */
    @Test
    void isConvertable_nullParameter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolver.isConvertable(null), "Passing null should result in NullPointerException");
    }
}