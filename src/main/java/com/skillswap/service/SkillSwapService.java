package com.skillswap.service;

import com.skillswap.model.AccessRequest;
import com.skillswap.model.Course;
import com.skillswap.model.EnrollmentStatus;
import com.skillswap.model.Question;
import com.skillswap.model.QuizAttempt;
import com.skillswap.model.Role;
import com.skillswap.model.SkillSwapRequest;
import com.skillswap.model.SwapStatus;
import com.skillswap.model.User;
import com.skillswap.security.PasswordHasher;
import com.skillswap.security.ValidationUtils;
import com.skillswap.storage.FileDataStore;
import com.skillswap.storage.FileDataStore.DataSnapshot;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Central application service coordinating authentication, courses, quizzes, and skill swaps.
 */
public class SkillSwapService {
    private static final long RESET_TTL_MILLIS = 10 * 60 * 1000L;

    private final FileDataStore dataStore;
    private final DataSnapshot snapshot;
    private final Map<String, ResetToken> pendingResets = new HashMap<>();
    private final SecureRandom random = new SecureRandom();

    public SkillSwapService(FileDataStore dataStore) {
        this.dataStore = dataStore;
        this.snapshot = loadOrInitialize();
    }

    private DataSnapshot loadOrInitialize() {
        if (dataStore != null && dataStore.exists()) {
            try {
                DataSnapshot loaded = dataStore.load();
                if (!loaded.users.isEmpty()) {
                    return loaded;
                }
            } catch (IOException ignored) {
                // Fall back to fresh seed data if storage is unreadable
            }
        }
        DataSnapshot fresh = new DataSnapshot();
        SeedData.populate(fresh);
        persistQuietly(fresh);
        return fresh;
    }

    private void persist() {
        persistQuietly(snapshot);
    }

    private void persistQuietly(DataSnapshot target) {
        if (dataStore == null) {
            return;
        }
        try {
            dataStore.save(target);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to persist application state", e);
        }
    }

    // --- Authentication & Users ---

    public synchronized ServiceResult<User> registerUser(String username,
                                                         String password,
                                                         String email,
                                                         Role role,
                                                         String fullName,
                                                         List<String> skillsOffered,
                                                         List<String> skillsWanted) {
        String cleanUser = username == null ? "" : username.trim();
        String cleanEmail = email == null ? "" : email.trim();

        if (!ValidationUtils.isValidUsername(cleanUser)) {
            return ServiceResult.fail("Username must be 3-24 characters (letters, numbers, ., _, -).");
        }
        if (!ValidationUtils.isValidEmail(cleanEmail)) {
            return ServiceResult.fail("Please enter a valid email address.");
        }
        if (!ValidationUtils.isValidPassword(password)) {
            return ServiceResult.fail("Password must be at least 6 characters long.");
        }
        if (role == Role.ADMIN) {
            return ServiceResult.fail("Admin accounts cannot be self-registered.");
        }
        if (findUserIgnoreCase(cleanUser) != null) {
            return ServiceResult.fail("Username '" + cleanUser + "' is already taken.");
        }
        if (findUserByEmail(cleanEmail) != null) {
            return ServiceResult.fail("An account with that email already exists.");
        }

        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(password, salt);
        User user = new User(cleanUser, hash, salt, cleanEmail, role, fullName, "", skillsOffered, skillsWanted, null);
        snapshot.users.put(cleanUser, user);
        if (role == Role.MENTOR) {
            snapshot.mentorCourses.put(cleanUser, new LinkedHashSet<>());
        }
        persist();
        return ServiceResult.ok("Account created successfully!", user);
    }

    public synchronized ServiceResult<User> login(String usernameOrEmail, String password) {
        if (ValidationUtils.isBlank(usernameOrEmail) || password == null || password.isEmpty()) {
            return ServiceResult.fail("Username and password are required.");
        }
        String key = usernameOrEmail.trim();
        User user = findUserIgnoreCase(key);
        if (user == null) {
            user = findUserByEmail(key);
        }
        if (user == null || !PasswordHasher.verifyPassword(password, user.getPasswordHash(), user.getPasswordSalt())) {
            return ServiceResult.fail("Invalid username or password.");
        }
        return ServiceResult.ok("Welcome back, " + user.getFullName() + "!", user);
    }

    public synchronized ServiceResult<String> initiatePasswordReset(String email) {
        if (!ValidationUtils.isValidEmail(email)) {
            return ServiceResult.fail("Please enter a valid email address.");
        }
        User user = findUserByEmail(email.trim());
        if (user == null) {
            return ServiceResult.fail("No account found with that email address.");
        }
        String code = String.format("%06d", random.nextInt(1_000_000));
        pendingResets.put(user.getEmail().toLowerCase(Locale.ROOT),
                new ResetToken(code, System.currentTimeMillis() + RESET_TTL_MILLIS));
        return ServiceResult.ok("Verification code generated for " + user.getUsername(), code);
    }

    public synchronized ServiceResult<Void> completePasswordReset(String email, String code, String newPassword) {
        if (ValidationUtils.isBlank(email) || ValidationUtils.isBlank(code)) {
            return ServiceResult.fail("Email and verification code are required.");
        }
        if (!ValidationUtils.isValidPassword(newPassword)) {
            return ServiceResult.fail("New password must be at least 6 characters long.");
        }
        String key = email.trim().toLowerCase(Locale.ROOT);
        ResetToken token = pendingResets.get(key);
        if (token == null || System.currentTimeMillis() > token.expiresAtMillis) {
            pendingResets.remove(key);
            return ServiceResult.fail("Verification code expired or not requested.");
        }
        if (!token.code.equals(code.trim())) {
            return ServiceResult.fail("Incorrect verification code.");
        }
        User user = findUserByEmail(email.trim());
        if (user == null) {
            return ServiceResult.fail("Account not found.");
        }
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(newPassword, salt);
        user.setPasswordCredentials(hash, salt);
        pendingResets.remove(key);
        persist();
        return ServiceResult.ok("Password reset successfully. You can now log in.");
    }

    public synchronized ServiceResult<User> updateProfile(String username,
                                                          String fullName,
                                                          String email,
                                                          String bio,
                                                          List<String> offered,
                                                          List<String> wanted,
                                                          String currentPassword,
                                                          String newPassword) {
        User user = snapshot.users.get(username);
        if (user == null) {
            return ServiceResult.fail("User not found.");
        }
        if (ValidationUtils.isBlank(fullName)) {
            return ServiceResult.fail("Full name cannot be empty.");
        }
        if (!ValidationUtils.isValidEmail(email)) {
            return ServiceResult.fail("Please enter a valid email address.");
        }
        User existingWithEmail = findUserByEmail(email.trim());
        if (existingWithEmail != null && !existingWithEmail.getUsername().equals(username)) {
            return ServiceResult.fail("That email is already used by another account.");
        }

        if (newPassword != null && !newPassword.isEmpty()) {
            if (currentPassword == null || !PasswordHasher.verifyPassword(currentPassword, user.getPasswordHash(), user.getPasswordSalt())) {
                return ServiceResult.fail("Current password is incorrect.");
            }
            if (!ValidationUtils.isValidPassword(newPassword)) {
                return ServiceResult.fail("New password must be at least 6 characters.");
            }
            String salt = PasswordHasher.generateSalt();
            user.setPasswordCredentials(PasswordHasher.hashPassword(newPassword, salt), salt);
        }

        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setBio(bio);
        user.setSkillsOffered(offered);
        user.setSkillsWanted(wanted);
        persist();
        return ServiceResult.ok("Profile updated successfully.", user);
    }

    public synchronized ServiceResult<Void> updateUserRole(String adminUsername, String targetUsername, Role newRole) {
        User admin = snapshot.users.get(adminUsername);
        if (admin == null || admin.getRole() != Role.ADMIN) {
            return ServiceResult.fail("Only administrators can change user roles.");
        }
        User target = snapshot.users.get(targetUsername);
        if (target == null) {
            return ServiceResult.fail("Target user not found.");
        }
        if (target.getUsername().equals("admin")) {
            return ServiceResult.fail("Primary admin role cannot be modified.");
        }
        target.setRole(newRole);
        if (newRole == Role.MENTOR) {
            snapshot.mentorCourses.computeIfAbsent(targetUsername, k -> new LinkedHashSet<>());
        }
        persist();
        return ServiceResult.ok("Updated " + targetUsername + " role to " + newRole.getDisplayName());
    }

    public synchronized ServiceResult<Void> deleteUser(String adminUsername, String targetUsername) {
        User admin = snapshot.users.get(adminUsername);
        if (admin == null || admin.getRole() != Role.ADMIN) {
            return ServiceResult.fail("Only administrators can delete users.");
        }
        if (targetUsername.equals(adminUsername) || targetUsername.equals("admin")) {
            return ServiceResult.fail("Cannot delete active or primary admin account.");
        }
        if (snapshot.users.remove(targetUsername) == null) {
            return ServiceResult.fail("User not found.");
        }
        snapshot.mentorCourses.remove(targetUsername);
        snapshot.accessRequests.removeIf(r -> r.getLearnerUsername().equals(targetUsername));
        snapshot.skillSwaps.removeIf(s ->
                s.getRequesterUsername().equals(targetUsername) || s.getRecipientUsername().equals(targetUsername));
        persist();
        return ServiceResult.ok("Removed user " + targetUsername + ".");
    }

    public synchronized List<User> getAllUsers() {
        return new ArrayList<>(snapshot.users.values());
    }

    public synchronized User getUser(String username) {
        return snapshot.users.get(username);
    }

    // --- Courses & Questions ---

    public synchronized List<Course> getAllCourses() {
        return new ArrayList<>(snapshot.courses.values());
    }

    public synchronized Course getCourse(String courseName) {
        return snapshot.courses.get(courseName);
    }

    public synchronized List<String> getCourseCategories() {
        Set<String> categories = new LinkedHashSet<>();
        for (Course c : snapshot.courses.values()) {
            categories.add(c.getCategory());
        }
        return new ArrayList<>(categories);
    }

    public synchronized ServiceResult<Course> createCourse(String actorUsername,
                                                           String name,
                                                           String category,
                                                           String level,
                                                           String description) {
        User actor = snapshot.users.get(actorUsername);
        if (actor == null || (actor.getRole() != Role.MENTOR && actor.getRole() != Role.ADMIN)) {
            return ServiceResult.fail("Only mentors and administrators can create courses.");
        }
        if (ValidationUtils.isBlank(name) || ValidationUtils.isBlank(description)) {
            return ServiceResult.fail("Course name and description are required.");
        }
        String cleanName = name.trim();
        for (String existing : snapshot.courses.keySet()) {
            if (existing.equalsIgnoreCase(cleanName)) {
                return ServiceResult.fail("A course named '" + existing + "' already exists.");
            }
        }
        Course course = new Course(cleanName, category, level, description);
        snapshot.courses.put(course.getName(), course);
        if (actor.getRole() == Role.MENTOR) {
            snapshot.mentorCourses.computeIfAbsent(actorUsername, k -> new LinkedHashSet<>()).add(course.getName());
        }
        persist();
        return ServiceResult.ok("Course '" + course.getName() + "' created.", course);
    }

    public synchronized ServiceResult<Question> addQuestionToCourse(String actorUsername,
                                                                  String courseName,
                                                                  String prompt,
                                                                  List<String> options,
                                                                  int correctIndex,
                                                                  String explanation) {
        User actor = snapshot.users.get(actorUsername);
        if (actor == null || (actor.getRole() != Role.MENTOR && actor.getRole() != Role.ADMIN)) {
            return ServiceResult.fail("Only mentors and administrators can add quiz questions.");
        }
        Course course = snapshot.courses.get(courseName);
        if (course == null) {
            return ServiceResult.fail("Course not found.");
        }
        try {
            Question question = new Question(prompt, options, correctIndex, explanation);
            course.addQuestion(question);
            persist();
            return ServiceResult.ok("Question added to " + courseName + ".", question);
        } catch (IllegalArgumentException e) {
            return ServiceResult.fail(e.getMessage());
        }
    }

    // --- Mentor Assignments & Enrollments ---

    public synchronized ServiceResult<Void> assignMentorToCourse(String mentorUsername, String courseName) {
        User user = snapshot.users.get(mentorUsername);
        if (user == null || user.getRole() != Role.MENTOR) {
            return ServiceResult.fail("Only mentors can claim mentoring courses.");
        }
        if (!snapshot.courses.containsKey(courseName)) {
            return ServiceResult.fail("Course does not exist.");
        }
        snapshot.mentorCourses.computeIfAbsent(mentorUsername, k -> new LinkedHashSet<>()).add(courseName);
        persist();
        return ServiceResult.ok("You are now mentoring " + courseName + ".");
    }

    public synchronized ServiceResult<Void> removeMentorFromCourse(String mentorUsername, String courseName) {
        Set<String> courses = snapshot.mentorCourses.get(mentorUsername);
        if (courses != null && courses.remove(courseName)) {
            persist();
            return ServiceResult.ok("Stopped mentoring " + courseName + ".");
        }
        return ServiceResult.fail("You are not currently mentoring " + courseName + ".");
    }

    public synchronized List<String> getMentorCourses(String mentorUsername) {
        Set<String> courses = snapshot.mentorCourses.get(mentorUsername);
        return courses == null ? Collections.emptyList() : new ArrayList<>(courses);
    }

    public synchronized EnrollmentStatus getCourseStatusForLearner(String learnerUsername, String courseName) {
        AccessRequest latest = findLatestRequest(learnerUsername, courseName);
        return latest == null ? null : latest.getStatus();
    }

    public synchronized List<Course> getEnrolledCourses(String learnerUsername) {
        List<Course> enrolled = new ArrayList<>();
        for (Course course : snapshot.courses.values()) {
            if (getCourseStatusForLearner(learnerUsername, course.getName()) == EnrollmentStatus.APPROVED) {
                enrolled.add(course);
            }
        }
        return enrolled;
    }

    public synchronized ServiceResult<AccessRequest> requestCourseAccess(String learnerUsername, String courseName) {
        if (!snapshot.courses.containsKey(courseName)) {
            return ServiceResult.fail("Course does not exist.");
        }
        AccessRequest existing = findLatestRequest(learnerUsername, courseName);
        if (existing != null) {
            if (existing.getStatus() == EnrollmentStatus.APPROVED) {
                return ServiceResult.fail("You are already enrolled in " + courseName + ".");
            }
            if (existing.getStatus() == EnrollmentStatus.PENDING) {
                return ServiceResult.fail("Access request for " + courseName + " is already pending approval.");
            }
            snapshot.accessRequests.remove(existing);
        }
        AccessRequest request = new AccessRequest(learnerUsername, courseName);
        snapshot.accessRequests.add(request);
        persist();
        return ServiceResult.ok("Access request sent for " + courseName + ".", request);
    }

    public synchronized List<AccessRequest> getPendingAccessRequests() {
        List<AccessRequest> pending = new ArrayList<>();
        for (AccessRequest req : snapshot.accessRequests) {
            if (req.getStatus() == EnrollmentStatus.PENDING) {
                pending.add(req);
            }
        }
        return pending;
    }

    public synchronized List<AccessRequest> getPendingRequestsForMentor(String mentorUsername) {
        List<String> mentored = getMentorCourses(mentorUsername);
        List<AccessRequest> pending = new ArrayList<>();
        for (AccessRequest req : snapshot.accessRequests) {
            if (req.getStatus() == EnrollmentStatus.PENDING && mentored.contains(req.getCourseName())) {
                pending.add(req);
            }
        }
        return pending;
    }

    public synchronized ServiceResult<Void> reviewAccessRequest(String reviewerUsername,
                                                               String learnerUsername,
                                                               String courseName,
                                                               boolean approve) {
        User reviewer = snapshot.users.get(reviewerUsername);
        if (reviewer == null || (reviewer.getRole() != Role.ADMIN && reviewer.getRole() != Role.MENTOR)) {
            return ServiceResult.fail("Only mentors or admins can review requests.");
        }
        if (reviewer.getRole() == Role.MENTOR && !getMentorCourses(reviewerUsername).contains(courseName)) {
            return ServiceResult.fail("Mentors can only review requests for their assigned courses.");
        }
        AccessRequest req = findLatestRequest(learnerUsername, courseName);
        if (req == null || req.getStatus() != EnrollmentStatus.PENDING) {
            return ServiceResult.fail("Pending access request not found.");
        }
        req.setStatus(approve ? EnrollmentStatus.APPROVED : EnrollmentStatus.REJECTED, reviewerUsername);
        persist();
        return ServiceResult.ok((approve ? "Approved" : "Rejected") + " " + learnerUsername + " for " + courseName + ".");
    }

    // --- Quiz Attempts ---

    public synchronized QuizAttempt recordQuizAttempt(String username,
                                                        String courseName,
                                                        int score,
                                                        int totalQuestions,
                                                        long durationSeconds) {
        QuizAttempt attempt = new QuizAttempt(username, courseName, score, totalQuestions, durationSeconds);
        snapshot.quizAttempts.add(attempt);
        persist();
        return attempt;
    }

    public synchronized List<QuizAttempt> getQuizAttemptsForUser(String username) {
        List<QuizAttempt> list = new ArrayList<>();
        for (QuizAttempt attempt : snapshot.quizAttempts) {
            if (attempt.getUsername().equals(username)) {
                list.add(attempt);
            }
        }
        Collections.reverse(list);
        return list;
    }

    public synchronized QuizAttempt getBestAttemptForCourse(String username, String courseName) {
        QuizAttempt best = null;
        for (QuizAttempt attempt : snapshot.quizAttempts) {
            if (attempt.getUsername().equals(username) && attempt.getCourseName().equals(courseName)) {
                if (best == null || attempt.getPercentage() > best.getPercentage()) {
                    best = attempt;
                }
            }
        }
        return best;
    }

    // --- Skill Swap Hub ---

    public synchronized List<PeerMatch> findPeerMatches(String username, String skillFilter) {
        User current = snapshot.users.get(username);
        if (current == null) {
            return Collections.emptyList();
        }
        String normalizedFilter = skillFilter == null ? "" : skillFilter.trim().toLowerCase(Locale.ROOT);
        List<PeerMatch> matches = new ArrayList<>();

        for (User candidate : snapshot.users.values()) {
            if (candidate.getUsername().equals(username)) {
                continue;
            }
            if (!normalizedFilter.isEmpty() && !matchesFilter(candidate, normalizedFilter)) {
                continue;
            }

            List<String> theyOfferYouWant = intersectIgnoreCase(candidate.getSkillsOffered(), current.getSkillsWanted());
            List<String> youOfferTheyWant = intersectIgnoreCase(current.getSkillsOffered(), candidate.getSkillsWanted());

            int score = (theyOfferYouWant.size() * 35) + (youOfferTheyWant.size() * 35);
            if (!theyOfferYouWant.isEmpty() && !youOfferTheyWant.isEmpty()) {
                score += 30;
            }
            score = Math.min(100, score);

            double avgRating = getUserAverageRating(candidate.getUsername());
            int completed = getCompletedSwapCount(candidate.getUsername());
            matches.add(new PeerMatch(candidate, theyOfferYouWant, youOfferTheyWant, score, avgRating, completed));
        }

        matches.sort(
                Comparator.comparingInt(PeerMatch::getMatchScore).reversed()
                        .thenComparing(Comparator.comparingDouble(PeerMatch::getAverageRating).reversed())
                        .thenComparing(m -> m.getPartner().getFullName(), String.CASE_INSENSITIVE_ORDER)
        );
        return matches;
    }

    public synchronized ServiceResult<SkillSwapRequest> proposeSwap(String requesterUsername,
                                                                    String recipientUsername,
                                                                    String offeredSkill,
                                                                    String requestedSkill,
                                                                    String proposedSchedule,
                                                                    String message) {
        if (requesterUsername.equals(recipientUsername)) {
            return ServiceResult.fail("You cannot propose a skill swap with yourself.");
        }
        if (snapshot.users.get(requesterUsername) == null || snapshot.users.get(recipientUsername) == null) {
            return ServiceResult.fail("Both swap participants must exist.");
        }
        if (ValidationUtils.isBlank(offeredSkill) || ValidationUtils.isBlank(requestedSkill)) {
            return ServiceResult.fail("Both offered skill and requested skill are required.");
        }
        if (ValidationUtils.isBlank(proposedSchedule)) {
            return ServiceResult.fail("Please propose a schedule/time slot.");
        }
        SkillSwapRequest swap = new SkillSwapRequest(
                requesterUsername,
                recipientUsername,
                offeredSkill.trim(),
                requestedSkill.trim(),
                proposedSchedule.trim(),
                message
        );
        snapshot.skillSwaps.add(swap);
        persist();
        return ServiceResult.ok("Skill swap proposal sent to " + recipientUsername + ".", swap);
    }

    public synchronized ServiceResult<Void> respondToSwap(String actorUsername, String swapId, boolean accept) {
        SkillSwapRequest swap = findSwapById(swapId);
        if (swap == null) {
            return ServiceResult.fail("Swap request not found.");
        }
        if (!swap.getRecipientUsername().equals(actorUsername)) {
            return ServiceResult.fail("Only the recipient can accept or decline this swap.");
        }
        if (swap.getStatus() != SwapStatus.PENDING) {
            return ServiceResult.fail("Only pending swaps can be accepted or declined.");
        }
        swap.setStatus(accept ? SwapStatus.ACCEPTED : SwapStatus.DECLINED);
        persist();
        return ServiceResult.ok(accept ? "Skill swap accepted!" : "Skill swap declined.");
    }

    public synchronized ServiceResult<Void> cancelSwap(String actorUsername, String swapId) {
        SkillSwapRequest swap = findSwapById(swapId);
        if (swap == null) {
            return ServiceResult.fail("Swap request not found.");
        }
        if (!swap.getRequesterUsername().equals(actorUsername)) {
            return ServiceResult.fail("Only the requester can cancel this proposal.");
        }
        if (swap.getStatus() != SwapStatus.PENDING && swap.getStatus() != SwapStatus.ACCEPTED) {
            return ServiceResult.fail("This swap can no longer be cancelled.");
        }
        swap.setStatus(SwapStatus.CANCELLED);
        persist();
        return ServiceResult.ok("Skill swap cancelled.");
    }

    public synchronized ServiceResult<Void> completeAndRateSwap(String actorUsername,
                                                                String swapId,
                                                                int rating,
                                                                String feedback) {
        SkillSwapRequest swap = findSwapById(swapId);
        if (swap == null) {
            return ServiceResult.fail("Swap request not found.");
        }
        if (!swap.getRequesterUsername().equals(actorUsername)
                && !swap.getRecipientUsername().equals(actorUsername)) {
            return ServiceResult.fail("Only swap participants can complete this swap.");
        }
        if (swap.getStatus() != SwapStatus.ACCEPTED) {
            return ServiceResult.fail("Swap must be accepted before marking it completed.");
        }
        if (rating < 1 || rating > 5) {
            return ServiceResult.fail("Rating must be between 1 and 5.");
        }
        swap.setStatus(SwapStatus.COMPLETED);
        swap.setRating(rating);
        swap.setFeedback(feedback);
        persist();
        return ServiceResult.ok("Swap marked completed and rated " + rating + "/5.");
    }

    public synchronized List<SkillSwapRequest> getSwapsForUser(String username) {
        List<SkillSwapRequest> list = new ArrayList<>();
        for (SkillSwapRequest swap : snapshot.skillSwaps) {
            if (swap.getRequesterUsername().equals(username) || swap.getRecipientUsername().equals(username)) {
                list.add(swap);
            }
        }
        Collections.reverse(list);
        return list;
    }

    public synchronized List<SkillSwapRequest> getAllSwaps() {
        List<SkillSwapRequest> list = new ArrayList<>(snapshot.skillSwaps);
        Collections.reverse(list);
        return list;
    }

    public synchronized double getUserAverageRating(String username) {
        int sum = 0;
        int count = 0;
        for (SkillSwapRequest swap : snapshot.skillSwaps) {
            if (swap.getStatus() == SwapStatus.COMPLETED && swap.getRating() > 0) {
                if (swap.getRequesterUsername().equals(username) || swap.getRecipientUsername().equals(username)) {
                    sum += swap.getRating();
                    count++;
                }
            }
        }
        return count == 0 ? 0.0 : (double) sum / count;
    }

    public synchronized int getCompletedSwapCount(String username) {
        int count = 0;
        for (SkillSwapRequest swap : snapshot.skillSwaps) {
            if (swap.getStatus() == SwapStatus.COMPLETED
                    && (swap.getRequesterUsername().equals(username) || swap.getRecipientUsername().equals(username))) {
                count++;
            }
        }
        return count;
    }

    // --- Analytics ---

    public synchronized PlatformStats getPlatformStats() {
        int totalUsers = snapshot.users.size();
        int totalCourses = snapshot.courses.size();
        int pendingRequests = getPendingAccessRequests().size();
        int totalSwaps = snapshot.skillSwaps.size();
        int completedSwaps = 0;
        for (SkillSwapRequest s : snapshot.skillSwaps) {
            if (s.getStatus() == SwapStatus.COMPLETED) {
                completedSwaps++;
            }
        }
        int totalQuizzes = snapshot.quizAttempts.size();
        int passedQuizzes = 0;
        for (QuizAttempt a : snapshot.quizAttempts) {
            if (a.isPassed()) {
                passedQuizzes++;
            }
        }
        double passRate = totalQuizzes == 0 ? 0.0 : (passedQuizzes * 100.0) / totalQuizzes;
        return new PlatformStats(totalUsers, totalCourses, pendingRequests, totalSwaps, completedSwaps, totalQuizzes, passRate);
    }

    // --- Helpers ---

    private User findUserIgnoreCase(String username) {
        for (User u : snapshot.users.values()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    private User findUserByEmail(String email) {
        for (User u : snapshot.users.values()) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    private AccessRequest findLatestRequest(String learnerUsername, String courseName) {
        for (int i = snapshot.accessRequests.size() - 1; i >= 0; i--) {
            AccessRequest req = snapshot.accessRequests.get(i);
            if (req.getLearnerUsername().equals(learnerUsername) && req.getCourseName().equals(courseName)) {
                return req;
            }
        }
        return null;
    }

    private SkillSwapRequest findSwapById(String swapId) {
        for (SkillSwapRequest swap : snapshot.skillSwaps) {
            if (swap.getId().equals(swapId)) {
                return swap;
            }
        }
        return null;
    }

    private static boolean matchesFilter(User candidate, String filter) {
        if (candidate.getUsername().toLowerCase(Locale.ROOT).contains(filter)
                || candidate.getFullName().toLowerCase(Locale.ROOT).contains(filter)) {
            return true;
        }
        for (String skill : candidate.getSkillsOffered()) {
            if (skill.toLowerCase(Locale.ROOT).contains(filter)) {
                return true;
            }
        }
        for (String skill : candidate.getSkillsWanted()) {
            if (skill.toLowerCase(Locale.ROOT).contains(filter)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> intersectIgnoreCase(List<String> source, List<String> target) {
        List<String> matches = new ArrayList<>();
        for (String s : source) {
            for (String t : target) {
                if (s.equalsIgnoreCase(t) || s.toLowerCase(Locale.ROOT).contains(t.toLowerCase(Locale.ROOT))
                        || t.toLowerCase(Locale.ROOT).contains(s.toLowerCase(Locale.ROOT))) {
                    matches.add(s);
                    break;
                }
            }
        }
        return matches;
    }

    private static final class ResetToken {
        final String code;
        final long expiresAtMillis;

        ResetToken(String code, long expiresAtMillis) {
            this.code = code;
            this.expiresAtMillis = expiresAtMillis;
        }
    }

    public static final class PlatformStats {
        public final int totalUsers;
        public final int totalCourses;
        public final int pendingAccessRequests;
        public final int totalSwaps;
        public final int completedSwaps;
        public final int totalQuizAttempts;
        public final double quizPassRate;

        public PlatformStats(int totalUsers,
                             int totalCourses,
                             int pendingAccessRequests,
                             int totalSwaps,
                             int completedSwaps,
                             int totalQuizAttempts,
                             double quizPassRate) {
            this.totalUsers = totalUsers;
            this.totalCourses = totalCourses;
            this.pendingAccessRequests = pendingAccessRequests;
            this.totalSwaps = totalSwaps;
            this.completedSwaps = completedSwaps;
            this.totalQuizAttempts = totalQuizAttempts;
            this.quizPassRate = quizPassRate;
        }
    }
}
