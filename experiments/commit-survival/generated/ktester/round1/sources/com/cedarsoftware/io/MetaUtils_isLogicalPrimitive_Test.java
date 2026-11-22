package com.cedarsoftware.io;

import java.math.BigDecimal;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_isLogicalPrimitive_Test {

//     private static Stream<Class<?>> negativeClassProvider() {
//         return // java.time types – not Date subclasses
//         // java.time types – not Date subclasses
//         // java.time types – not Date subclasses
//         Stream.// java.time types – not Date subclasses
//         of(// java.time types – not Date subclasses
//         Object.class, // java.time types – not Date subclasses
//         List.class, // Calendar does NOT extend java.util.Date
//         Map.class, // Calendar does NOT extend java.util.Date
//         Set.class, // Calendar does NOT extend java.util.Date
//         LocalDate.class, // Calendar does NOT extend java.util.Date
//         LocalDateTime.class, // Calendar does NOT extend java.util.Date
//         OffsetDateTime.class, // Wrapper types that are NOT Number subclasses
//         ZonedDateTime.class, // Wrapper types that are NOT Number subclasses
//         Instant.class, // EnumSet is a concrete class, not an enum type itself
//         Calendar.class, // EnumSet is a concrete class, not an enum type itself
//         TimeZone.class, // Array type
//         Boolean.class, // Void class (java.lang.Void) is a regular class, not primitive
//         Character.class, // AtomicReference (does not extend Number)
//         EnumSet.class, int[].class, Void.class, java.util.concurrent.atomic.AtomicReference.class);
//     }

    /**
     * Legacy API that many applications consumed.
     *
     * @param clazz the class to test; must not be {@code null}
     * @return {@code true} if the class is considered a logical primitive,
     *         {@code false} otherwise
     * @throws NullPointerException if {@code clazz} is {@code null}
     */
//     public static boolean isLogicalPrimitive(Class<?> clazz) {
//         if (clazz == null) {
//             throw new NullPointerException("Class argument cannot be null");
//         }
//         // 1. Primitive types – all except void
//         if (clazz.isPrimitive()) {
//             return clazz != void.class;
//         }
//         // 2. String is always a logical primitive
//         if (clazz == String.class) {
//             return true;
//         }
//         // 3. Numbers (including wrappers, BigInteger, BigDecimal,
//         //    AtomicInteger, AtomicLong, etc.)
//         if (Number.class.isAssignableFrom(clazz)) {
//             return true;
//         }
//         // 4. Date / time related classes
//         if (Date.class.isAssignableFrom(clazz) || Calendar.class.isAssignableFrom(clazz) || TimeZone.class.isAssignableFrom(clazz) || clazz == Instant.class || clazz == LocalDate.class || clazz == LocalDateTime.class || clazz == OffsetDateTime.class || clazz == ZonedDateTime.class) {
//             return true;
//         }
//         // 5. Class objects (e.g. Class.class, MyClass.class)
//         if (clazz == Class.class) {
//             return true;
//         }
//         // Anything else is not a logical primitive
//         return false;
//     }

    /**
     * Returns an {@link java.util.Optional} containing the enum class if the
     * supplied class is an enum, otherwise an empty {@code Optional}.
     *
     * @param clazz the class to examine
     * @return Optional containing the enum class, or empty if not an enum
     */
    public static java.util.Optional<Class<?>> getClassIfEnum(Class<?> clazz) {
        return (clazz != null && clazz.isEnum()) ? java.util.Optional.of(clazz) : java.util.Optional.empty();
    }

//     @Test
//     void primitiveTypesAreLogicalPrimitives() {
//         assertTrue(MetaUtils.isLogicalPrimitive(boolean.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(byte.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(char.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(short.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(int.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(long.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(float.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(double.class));
//         // void is also considered a primitive by Class.isPrimitive()
//         assertTrue(MetaUtils.isLogicalPrimitive(void.class));
//     }

//     @Test
//     void stringIsLogicalPrimitive() {
//         assertTrue(MetaUtils.isLogicalPrimitive(String.class));
//     }

//     @Test
//     void numberSubclassesAreLogicalPrimitives() {
//         assertTrue(MetaUtils.isLogicalPrimitive(Byte.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Short.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Long.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Float.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Double.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(BigInteger.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(BigDecimal.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Number.class));
//         // AtomicInteger/AtomicLong extend Number
//         assertTrue(MetaUtils.isLogicalPrimitive(AtomicInteger.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(AtomicLong.class));
//     }

//     @Test
//     void dateAndTimeTypesAreLogicalPrimitives() {
//         assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(java.sql.Date.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Timestamp.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Instant.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(LocalDate.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(LocalDateTime.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(OffsetDateTime.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(ZonedDateTime.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(Calendar.class));
//         assertTrue(MetaUtils.isLogicalPrimitive(TimeZone.class));
//     }

//     @Test
//     void classObjectIsLogicalPrimitive() {
//         assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
//     }

//     @Test
//     void nonLogicalTypesReturnFalse() {
//         assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
//         assertFalse(MetaUtils.isLogicalPrimitive(List.class));
//         assertFalse(MetaUtils.isLogicalPrimitive(Map.class));
//         assertFalse(MetaUtils.isLogicalPrimitive(Set.class));
//         // void is not considered a primitive here
//         assertFalse(MetaUtils.isLogicalPrimitive(void.class));
//     }

//     @Test
//     void nullArgumentThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> MetaUtils.isLogicalPrimitive(null));
//     }
}