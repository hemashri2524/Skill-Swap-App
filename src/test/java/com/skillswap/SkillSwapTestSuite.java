package com.skillswap;

import com.skillswap.model.Course;
import com.skillswap.model.EnrollmentStatus;
import com.skillswap.model.QuizAttempt;
import com.skillswap.model.Role;
import com.skillswap.model.SkillSwapRequest;
import com.skillswap.model.SwapStatus;
import com.skillswap.model.User;
import com.skillswap.security.PasswordHasher;
import com.skillswap.security.ValidationUtils;
import com.skillswap.service.PeerMatch;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import com.skillswap.storage.FileDataStore;
import com.skillswap.storage.JsonCodec;
import com.skillswap.ui.AdminDashboard;
import com.skillswap.ui.ForgotPasswordFrame;
import com.skillswap.ui.LearnerDashboard;
import com.skillswap.ui.LoginFrame;
import com.skillswap.ui.MentorDashboard;
import com.skillswap.ui.QuizFrame;
import com.skillswap.ui.RegisterFrame;
import com.skillswap.ui.Theme;
import com.skillswap.ui.WelcomeFrame;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.SwingUtilities;

/**
 * Self-contained unit and integration test suite for Skill Swap core services and persistence.
 */
public class SkillSwapTestSuite {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        run("PasswordHasher hashes and verifies securely", SkillSwapTestSuite::testPasswordHasher);
        run("ValidationUtils validates usernames, emails, passwords, and CSV skills", SkillSwapTestSuite::testValidation);
        run("JsonCodec round-trips nested objects, lists, numbers, booleans, and escapes", SkillSwapTestSuite::testJsonCodec);
        run("Registration, login, duplicate prevention, and profile update", SkillSwapTestSuite::testAuthAndProfile);
        run("Two-step password reset requires valid verification code", SkillSwapTestSuite::testPasswordReset);
        run("Course creation, question authoring, and access request lifecycle", SkillSwapTestSuite::testCoursesAndAccessRequests);
        run("Quiz attempts record pass/fail and best score", SkillSwapTestSuite::testQuizAttempts);
        run("Skill Swap matching, proposal, acceptance, completion, and rating", SkillSwapTestSuite::testSkillSwapLifecycle);
        run("FileDataStore persists and reloads all state across service restarts", SkillSwapTestSuite::testPersistenceRoundTrip);
        run("Swing UI frames construct cleanly without errors", SkillSwapTestSuite::testUiSmokeConstruction);

        System.out.println("\nTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testPasswordHasher() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword("secret123", salt);
        assertTrue(PasswordHasher.verifyPassword("secret123", hash, salt), "Valid password should verify");
        assertTrue(!PasswordHasher.verifyPassword("wrong", hash, salt), "Wrong password must fail");
        assertTrue(!PasswordHasher.verifyPassword("secret123", hash, PasswordHasher.generateSalt()), "Different salt must fail");
    }

    private static void testValidation() {
        assertTrue(ValidationUtils.isValidUsername("alex_dev-1"), "Valid username rejected");
        assertTrue(!ValidationUtils.isValidUsername("a"), "Too short username accepted");
        assertTrue(!ValidationUtils.isValidUsername("bad user!"), "Invalid characters accepted");
        assertTrue(ValidationUtils.isValidEmail("user@example.com"), "Valid email rejected");
        assertTrue(!ValidationUtils.isValidEmail("not-an-email"), "Invalid email accepted");
        assertTrue(ValidationUtils.isValidPassword("abc123"), "Valid password rejected");
        assertTrue(!ValidationUtils.isValidPassword("123"), "Short password accepted");
        List<String> skills = ValidationUtils.parseSkillsCsv(" Java, Python , Java,  SQL ");
        assertEquals(3, skills.size(), "Duplicate/whitespace skills not normalized");
    }

    @SuppressWarnings("unchecked")
    private static void testJsonCodec() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", "Skill \"Swap\"\nLine2");
        payload.put("count", 42L);
        payload.put("rating", 4.5);
        payload.put("active", true);
        payload.put("tags", Arrays.asList("Java", "Python"));
        payload.put("empty", null);

        String json = JsonCodec.stringify(payload);
        Map<String, Object> parsed = (Map<String, Object>) JsonCodec.parse(json);
        assertEquals("Skill \"Swap\"\nLine2", parsed.get("name"), "Escaped string mismatch");
        assertEquals(42L, parsed.get("count"), "Number mismatch");
        assertEquals(Boolean.TRUE, parsed.get("active"), "Boolean mismatch");
        assertEquals(null, parsed.get("empty"), "Null mismatch");
        assertEquals(2, ((List<?>) parsed.get("tags")).size(), "List size mismatch");
    }

    private static void testAuthAndProfile() {
        SkillSwapService service = new SkillSwapService(null);
        ServiceResult<User> reg = service.registerUser(
                "alice_k", "pass123", "alice@example.com", Role.LEARNER, "Alice Kim",
                Arrays.asList("Rust", "Go"), Arrays.asList("Java"));
        assertTrue(reg.isSuccess(), "Registration failed: " + reg.getMessage());

        ServiceResult<User> dupUser = service.registerUser(
                "alice_k", "pass123", "other@example.com", Role.LEARNER, "Alice",
                Collections.emptyList(), Collections.emptyList());
        assertTrue(!dupUser.isSuccess(), "Duplicate username should fail");

        ServiceResult<User> selfAdmin = service.registerUser(
                "evil", "pass123", "evil@example.com", Role.ADMIN, "Evil",
                Collections.emptyList(), Collections.emptyList());
        assertTrue(!selfAdmin.isSuccess(), "Self-registration as admin must fail");

        ServiceResult<User> login = service.login("alice@example.com", "pass123");
        assertTrue(login.isSuccess(), "Login by email failed");

        ServiceResult<User> badPassUpdate = service.updateProfile(
                "alice_k", "Alice Kim", "alice@example.com", "Bio",
                Arrays.asList("Rust"), Arrays.asList("Java"), "wrongpass", "newpass123");
        assertTrue(!badPassUpdate.isSuccess(), "Profile password change should fail with wrong current password");

        ServiceResult<User> goodUpdate = service.updateProfile(
                "alice_k", "Alice K.", "alice@example.com", "Systems engineer",
                Arrays.asList("Rust"), Arrays.asList("Java"), "pass123", "newpass123");
        assertTrue(goodUpdate.isSuccess(), "Profile update failed: " + goodUpdate.getMessage());
        assertTrue(service.login("alice_k", "newpass123").isSuccess(), "New password should work after update");
    }

    private static void testPasswordReset() {
        SkillSwapService service = new SkillSwapService(null);
        ServiceResult<String> init = service.initiatePasswordReset("sam@skillswap.com");
        assertTrue(init.isSuccess(), "Password reset initiation failed");
        String code = init.getData();

        ServiceResult<Void> wrongCode = service.completePasswordReset("sam@skillswap.com", "000000", "newpass123");
        assertTrue(!wrongCode.isSuccess(), "Wrong verification code should be rejected");

        ServiceResult<Void> validReset = service.completePasswordReset("sam@skillswap.com", code, "newpass123");
        assertTrue(validReset.isSuccess(), "Valid verification code should reset password");
        assertTrue(service.login("learner_sam", "newpass123").isSuccess(), "Reset password should authenticate");
    }

    private static void testCoursesAndAccessRequests() {
        SkillSwapService service = new SkillSwapService(null);
        ServiceResult<Course> created = service.createCourse(
                "mentor_alex", "Kotlin", "Programming", "Intermediate", "Modern JVM language");
        assertTrue(created.isSuccess(), "Mentor should be able to create course");

        ServiceResult<Course> learnerCreate = service.createCourse(
                "learner_sam", "Blocked", "General", "Beginner", "Should fail");
        assertTrue(!learnerCreate.isSuccess(), "Learner must not create courses");

        assertTrue(service.addQuestionToCourse(
                "mentor_alex", "Kotlin", "Which keyword declares an immutable variable?",
                Arrays.asList("A. var", "B. val", "C. let", "D. const"), 1, "val is read-only").isSuccess(),
                "Adding question failed");

        assertTrue(service.requestCourseAccess("learner_sam", "Kotlin").isSuccess(), "Requesting access failed");
        assertEquals(EnrollmentStatus.PENDING,
                service.getCourseStatusForLearner("learner_sam", "Kotlin"), "Status should be PENDING");

        assertTrue(service.reviewAccessRequest("mentor_alex", "learner_sam", "Kotlin", true).isSuccess(),
                "Mentor approval for mentored course failed");
        assertEquals(EnrollmentStatus.APPROVED,
                service.getCourseStatusForLearner("learner_sam", "Kotlin"), "Status should be APPROVED");

        assertTrue(service.requestCourseAccess("learner_sam", "Git & DevOps").isSuccess(), "Second request failed");
        assertTrue(service.reviewAccessRequest("admin", "learner_sam", "Git & DevOps", false).isSuccess(),
                "Admin rejection failed");
        assertEquals(EnrollmentStatus.REJECTED,
                service.getCourseStatusForLearner("learner_sam", "Git & DevOps"), "Status should be REJECTED");
    }

    private static void testQuizAttempts() {
        SkillSwapService service = new SkillSwapService(null);
        QuizAttempt fail = service.recordQuizAttempt("learner_sam", "Python", 2, 5, 45);
        assertTrue(!fail.isPassed(), "40% should fail");
        QuizAttempt pass = service.recordQuizAttempt("learner_sam", "Python", 4, 5, 38);
        assertTrue(pass.isPassed(), "80% should pass");

        QuizAttempt best = service.getBestAttemptForCourse("learner_sam", "Python");
        assertEquals(4, best.getScore(), "Best attempt should have score 4");
        assertEquals(2, service.getQuizAttemptsForUser("learner_sam").size(), "Attempt history count mismatch");
    }

    private static void testSkillSwapLifecycle() {
        SkillSwapService service = new SkillSwapService(null);
        List<PeerMatch> matches = service.findPeerMatches("learner_sam", "");
        assertTrue(!matches.isEmpty(), "Expected peer matches for learner_sam");
        assertEquals("mentor_alex", matches.get(0).getPartner().getUsername(),
                "mentor_alex should rank top mutual match for learner_sam");
        assertTrue(matches.get(0).isMutualMatch(), "Top match should be mutual");

        ServiceResult<SkillSwapRequest> proposed = service.proposeSwap(
                "learner_sam", "mentor_priya", "UI Design", "Web Development", "Sun 4 PM", "Let's swap!");
        assertTrue(proposed.isSuccess(), "Swap proposal failed");
        String swapId = proposed.getData().getId();

        assertTrue(!service.respondToSwap("learner_sam", swapId, true).isSuccess(),
                "Requester should not accept own swap");
        assertTrue(service.respondToSwap("mentor_priya", swapId, true).isSuccess(),
                "Recipient should accept swap");
        assertTrue(service.completeAndRateSwap("learner_sam", swapId, 5, "Great session!").isSuccess(),
                "Completing accepted swap failed");

        SkillSwapRequest updated = service.getSwapsForUser("learner_sam").stream()
                .filter(s -> s.getId().equals(swapId)).findFirst().orElseThrow();
        assertEquals(SwapStatus.COMPLETED, updated.getStatus(), "Swap should be COMPLETED");
        assertEquals(5, updated.getRating(), "Rating should be 5");
    }

    private static void testPersistenceRoundTrip() throws Exception {
        Path tempDir = Files.createTempDirectory("skillswap-test");
        Path dbFile = tempDir.resolve("db.json");
        try {
            SkillSwapService first = new SkillSwapService(new FileDataStore(dbFile));
            first.registerUser("bob_t", "secret123", "bob@example.com", Role.LEARNER, "Bob Taylor",
                    Arrays.asList("Docker"), Arrays.asList("Java"));
            first.recordQuizAttempt("bob_t", "Java", 5, 5, 22);

            SkillSwapService reloaded = new SkillSwapService(new FileDataStore(dbFile));
            assertTrue(reloaded.login("bob_t", "secret123").isSuccess(), "Reloaded user should authenticate");
            assertEquals(1, reloaded.getQuizAttemptsForUser("bob_t").size(), "Reloaded quiz attempt missing");
        } finally {
            Files.deleteIfExists(dbFile);
            Files.deleteIfExists(tempDir);
        }
    }

    private static void testUiSmokeConstruction() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        SkillSwapService service = new SkillSwapService(null);
        SwingUtilities.invokeAndWait(() -> {
            Theme.applyGlobalDefaults();
            WelcomeFrame welcome = new WelcomeFrame(service);
            LoginFrame login = new LoginFrame(service);
            RegisterFrame register = new RegisterFrame(service);
            ForgotPasswordFrame forgot = new ForgotPasswordFrame(service);
            LearnerDashboard learner = new LearnerDashboard(service, service.getUser("learner_sam"));
            MentorDashboard mentor = new MentorDashboard(service, service.getUser("mentor_alex"));
            AdminDashboard admin = new AdminDashboard(service, service.getUser("admin"));
            QuizFrame quiz = new QuizFrame(service, service.getUser("learner_sam"), service.getCourse("Python"), null);

            welcome.dispose();
            login.dispose();
            register.dispose();
            forgot.dispose();
            learner.dispose();
            mentor.dispose();
            admin.dispose();
            quiz.dispose();
        });
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void run(String name, ThrowingRunnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.err.println("[FAIL] " + name + " -> " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }
}
