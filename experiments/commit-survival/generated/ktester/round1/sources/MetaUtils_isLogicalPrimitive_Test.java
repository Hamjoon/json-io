package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MetaUtils_isLogicalPrimitive_Test {

    private static Stream<Class<?>> negativeClassProvider() {
        return // java.time types – not Date subclasses
        // java.time types – not Date subclasses
        Stream.// java.time types – not Date subclasses
        of(// java.time types – not Date subclasses
        Object.class, // java.time types – not Date subclasses
        List.class, // java.time types – not Date subclasses
        Map.class, // Calendar does NOT extend java.util.Date
        Set.class, // Calendar does NOT extend java.util.Date
        LocalDate.class, // Calendar does NOT extend java.util.Date
        LocalDateTime.class, // Calendar does NOT extend java.util.Date
        OffsetDateTime.class, // Calendar does NOT extend java.util.Date
        ZonedDateTime.class, // Wrapper types that are NOT Number subclasses
        Instant.class, // Wrapper types that are NOT Number subclasses
        Calendar.class, // EnumSet is a concrete class, not an enum type itself
        TimeZone.class, // EnumSet is a concrete class, not an enum type itself
        Boolean.class, // Array type
        Character.class, // Void class (java.lang.Void) is a regular class, not primitive
        EnumSet.class, // AtomicReference (does not extend Number)
        int[].class, Void.class, java.util.concurrent.atomic.AtomicReference.class);
    }

    @Test
    void primitiveTypesAreLogicalPrimitives() {
        assertTrue(MetaUtils.isLogicalPrimitive(boolean.class));
        assertTrue(MetaUtils.isLogicalPrimitive(byte.class));
        assertTrue(MetaUtils.isLogicalPrimitive(char.class));
        assertTrue(MetaUtils.isLogicalPrimitive(short.class));
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(long.class));
        assertTrue(MetaUtils.isLogicalPrimitive(float.class));
        assertTrue(MetaUtils.isLogicalPrimitive(double.class));
        // void is also considered a primitive by Class.isPrimitive()
        assertTrue(MetaUtils.isLogicalPrimitive(void.class));
    }

    @Test
    void stringIsLogicalPrimitive() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
    }

    @Test
    void numberSubclassesAreLogicalPrimitives() {
        assertTrue(MetaUtils.isLogicalPrimitive(Byte.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Short.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Long.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Float.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Double.class));
        assertTrue(MetaUtils.isLogicalPrimitive(BigInteger.class));
        assertTrue(MetaUtils.isLogicalPrimitive(BigDecimal.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Number.class));
        // AtomicInteger/AtomicLong extend Number
        assertTrue(MetaUtils.isLogicalPrimitive(AtomicInteger.class));
        assertTrue(MetaUtils.isLogicalPrimitive(AtomicLong.class));
    }

    @Test
    void dateAndTimeTypesAreLogicalPrimitives() {
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(java.sql.Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Timestamp.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Instant.class));
        assertTrue(MetaUtils.isLogicalPrimitive(LocalDate.class));
        assertTrue(MetaUtils.isLogicalPrimitive(LocalDateTime.class));
        assertTrue(MetaUtils.isLogicalPrimitive(OffsetDateTime.class));
        assertTrue(MetaUtils.isLogicalPrimitive(ZonedDateTime.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Calendar.class));
        assertTrue(MetaUtils.isLogicalPrimitive(TimeZone.class));
    }

//     @Test
//     void enumIsLogicalPrimitive() {
//         assertTrue(MetaUtils.isLogicalPrimitive(TestEnum.class));
//     }

    @Test
    void classObjectIsLogicalPrimitive() {
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
    }

    @Test
    void nonLogicalTypesReturnFalse() {
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Map.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Set.class));
        // void is not considered a primitive here
        assertFalse(MetaUtils.isLogicalPrimitive(void.class));
    }

    @Test
    void nullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MetaUtils.isLogicalPrimitive(null));
    }
}