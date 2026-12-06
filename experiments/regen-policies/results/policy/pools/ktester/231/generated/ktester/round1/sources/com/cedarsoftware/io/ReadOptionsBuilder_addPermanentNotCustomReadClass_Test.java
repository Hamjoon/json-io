package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.time.LocalTime;
import java.time.LocalDate;
import java.time.ZoneId;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNotCustomReadClass_Test {

    /**
     * Holds a reference to the private static set so we can clean it after each test.
     */
    private static Set<Class<?>> baseNotCustomReadSet;

    /**
     * Simple class used only for this test.
     */
    static class TestNotCustomReadClass {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field that stores the permanent not‑custom‑read classes.
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NOT_CUSTOM_READ");
        field.setAccessible(true);
        // The field is static, so pass null for the instance.
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) field.get(null);
        baseNotCustomReadSet = set;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – remove any test classes that may linger.
        baseNotCustomReadSet.remove(TestNotCustomReadClass.class);
        baseNotCustomReadSet.remove(String.class);
        baseNotCustomReadSet.remove(Integer.class);
        baseNotCustomReadSet.remove(int.class);
        baseNotCustomReadSet.remove(String[].class);
        baseNotCustomReadSet.remove(List.class);
        baseNotCustomReadSet.remove(AbstractList.class);
        baseNotCustomReadSet.remove(LocalDate.class);
        baseNotCustomReadSet.remove(LocalTime.class);
        baseNotCustomReadSet.remove(ZoneId.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any residue from the test so other tests are not polluted.
        baseNotCustomReadSet.remove(TestNotCustomReadClass.class);
        baseNotCustomReadSet.remove(String.class);
        baseNotCustomReadSet.remove(Integer.class);
        baseNotCustomReadSet.remove(int.class);
        baseNotCustomReadSet.remove(String[].class);
        baseNotCustomReadSet.remove(List.class);
        baseNotCustomReadSet.remove(AbstractList.class);
        baseNotCustomReadSet.remove(LocalDate.class);
        baseNotCustomReadSet.remove(LocalTime.class);
        baseNotCustomReadSet.remove(ZoneId.class);
    }

    private static Stream<Arguments> basicClassesProvider() {
        return Stream.of(Arguments.of(String.class, "java.lang.String"), Arguments.of(Integer.class, "java.lang.Integer"));
    }

    @Test
    void testAddPermanentNotCustomReadClass() {
        // Verify the class is not considered a not‑custom‑read class before registration.
        ReadOptions before = new ReadOptionsBuilder().build();
        assertFalse(before.isNotCustomReaderClass(TestNotCustomReadClass.class), "Class should not be registered as not‑custom before the static call.");
        // Register the class permanently.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(TestNotCustomReadClass.class);
        // Build a new options instance and verify the registration took effect.
        ReadOptions after = new ReadOptionsBuilder().build();
        assertTrue(after.isNotCustomReaderClass(TestNotCustomReadClass.class), "Class should be registered as not‑custom after the static call.");
    }

    @ParameterizedTest(name = "addPermanentNotCustomReadClass adds {1}")
    @MethodSource("basicClassesProvider")
    void testAddPermanentNotCustomReadClass_Basic(Class<?> clazz, String description) {
        // Verify the class is not present before registration.
        ReadOptions before = new ReadOptionsBuilder().build();
        assertFalse(before.isNotCustomReaderClass(clazz), "Class should not be registered before the static call.");
        // Register the class.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(clazz);
        // Verify the set now contains the class.
        ReadOptions after = new ReadOptionsBuilder().build();
        assertTrue(after.isNotCustomReaderClass(clazz), "Class should be registered after the static call.");
        // Ensure the internal set actually contains the class.
        assertTrue(baseNotCustomReadSet.contains(clazz), "Internal BASE_NOT_CUSTOM_READ should contain " + description);
    }

    @Test
    void testAddPermanentNotCustomReadClass_NullArgument() {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNotCustomReadClass(null), "Passing null should throw NullPointerException");
    }

    @Test
    void testAddPermanentNotCustomReadClass_DuplicateAddition() {
        // First addition
        ReadOptionsBuilder.addPermanentNotCustomReadClass(String.class);
        int sizeAfterFirst = baseNotCustomReadSet.size();
        // Duplicate addition
        ReadOptionsBuilder.addPermanentNotCustomReadClass(String.class);
        int sizeAfterSecond = baseNotCustomReadSet.size();
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Adding the same class twice must not increase the set size");
        assertTrue(baseNotCustomReadSet.contains(String.class), "Set must still contain the class after duplicate addition");
    }

    @Test
    void testAddPermanentNotCustomReadClass_PrimitiveClass() {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(int.class);
        assertTrue(baseNotCustomReadSet.contains(int.class), "BASE_NOT_CUSTOM_READ should contain int.class");
        assertTrue(new ReadOptionsBuilder().build().isNotCustomReaderClass(int.class), "ReadOptions should recognise int.class as not‑custom");
    }

    @Test
    void testAddPermanentNotCustomReadClass_ArrayClass() {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(String[].class);
        assertTrue(baseNotCustomReadSet.contains(String[].class), "BASE_NOT_CUSTOM_READ should contain java.lang.String[].class");
    }

    @Test
    void testAddPermanentNotCustomReadClass_InterfaceClass() {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(List.class);
        assertTrue(baseNotCustomReadSet.contains(List.class), "BASE_NOT_CUSTOM_READ should contain java.util.List.class");
    }

    @Test
    void testAddPermanentNotCustomReadClass_AbstractClass() {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(AbstractList.class);
        assertTrue(baseNotCustomReadSet.contains(AbstractList.class), "BASE_NOT_CUSTOM_READ should contain java.util.AbstractList.class");
    }

    @Test
    void testAddPermanentNotCustomReadClass_ConcurrentAdditions() throws Exception {
        // Classes to be added concurrently.
        List<Class<?>> classes = Arrays.asList(java.time.LocalDate.class, java.time.LocalTime.class, java.time.ZoneId.class);
        // Use a CountDownLatch to start all threads at the same time.
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(classes.size());
        for (Class<?> c : classes) {
            new Thread(() -> {
                try {
                    // wait for the signal
                    startLatch.await();
                    ReadOptionsBuilder.addPermanentNotCustomReadClass(c);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }
        // Release all threads.
        startLatch.countDown();
        // Wait for all threads to finish (with a timeout to avoid hanging tests).
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        // Verify every class is present exactly once.
        for (Class<?> c : classes) {
            assertTrue(baseNotCustomReadSet.contains(c), "BASE_NOT_CUSTOM_READ should contain " + c.getName());
        }
        // Also verify via a freshly built ReadOptions instance.
        ReadOptions ro = new ReadOptionsBuilder().build();
        for (Class<?> c : classes) {
            assertTrue(ro.isNotCustomReaderClass(c), "ReadOptions should report " + c.getName() + " as not‑custom");
        }
    }

    @Test
    void testAddPermanentNotCustomReadClass_SimpleVerification() {
        // Verify the class is not considered a not‑custom‑read class before registration.
        ReadOptions before = new ReadOptionsBuilder().build();
        assertFalse(before.isNotCustomReaderClass(TestNotCustomReadClass.class), "Class should not be registered as not‑custom before the static call.");
        // Register the class permanently.
        ReadOptionsBuilder.addPermanentNotCustomReadClass(TestNotCustomReadClass.class);
        // Build a new options instance and verify the registration took effect.
        ReadOptions after = new ReadOptionsBuilder().build();
        assertTrue(after.isNotCustomReaderClass(TestNotCustomReadClass.class), "Class should be registered as not‑custom after the static call.");
    }
}