package com.skillswap.storage;

import com.skillswap.model.AccessRequest;
import com.skillswap.model.Course;
import com.skillswap.model.EnrollmentStatus;
import com.skillswap.model.Question;
import com.skillswap.model.QuizAttempt;
import com.skillswap.model.Role;
import com.skillswap.model.SkillSwapRequest;
import com.skillswap.model.SwapStatus;
import com.skillswap.model.User;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Container for persisted application state.
 */
public final class FileDataStore {
    private final Path storageFile;

    public FileDataStore(Path storageFile) {
        this.storageFile = storageFile;
    }

    public boolean exists() {
        return Files.exists(storageFile);
    }

    public synchronized void save(DataSnapshot snapshot) throws IOException {
        Path parent = storageFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Map<String, Object> root = toJsonMap(snapshot);
        String json = JsonCodec.stringify(root);
        Path tempFile = storageFile.resolveSibling(storageFile.getFileName() + ".tmp");
        Files.writeString(tempFile, json, StandardCharsets.UTF_8);
        Files.move(tempFile, storageFile, StandardCopyOption.REPLACE_EXISTING);
    }

    public synchronized DataSnapshot load() throws IOException {
        String raw = Files.readString(storageFile, StandardCharsets.UTF_8);
        Object parsed = JsonCodec.parse(raw);
        if (!(parsed instanceof Map<?, ?>)) {
            throw new IOException("Invalid database format in " + storageFile);
        }
        return fromJsonMap(asStringMap(parsed));
    }

    private Map<String, Object> toJsonMap(DataSnapshot snapshot) {
        Map<String, Object> root = new LinkedHashMap<>();

        List<Object> userList = new ArrayList<>();
        for (User u : snapshot.users.values()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("username", u.getUsername());
            m.put("passwordHash", u.getPasswordHash());
            m.put("passwordSalt", u.getPasswordSalt());
            m.put("email", u.getEmail());
            m.put("role", u.getRole().name());
            m.put("fullName", u.getFullName());
            m.put("bio", u.getBio());
            m.put("skillsOffered", new ArrayList<>(u.getSkillsOffered()));
            m.put("skillsWanted", new ArrayList<>(u.getSkillsWanted()));
            m.put("createdAt", u.getCreatedAt());
            userList.add(m);
        }
        root.put("users", userList);

        List<Object> courseList = new ArrayList<>();
        for (Course c : snapshot.courses.values()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", c.getName());
            m.put("category", c.getCategory());
            m.put("level", c.getLevel());
            m.put("description", c.getDescription());

            List<Object> qList = new ArrayList<>();
            for (Question q : c.getQuestions()) {
                Map<String, Object> qm = new LinkedHashMap<>();
                qm.put("prompt", q.getPrompt());
                qm.put("options", new ArrayList<>(q.getOptions()));
                qm.put("correctIndex", q.getCorrectIndex());
                qm.put("explanation", q.getExplanation());
                qList.add(qm);
            }
            m.put("questions", qList);
            courseList.add(m);
        }
        root.put("courses", courseList);

        List<Object> reqList = new ArrayList<>();
        for (AccessRequest req : snapshot.accessRequests) {
            Map<String, Object> rm = new LinkedHashMap<>();
            rm.put("learnerUsername", req.getLearnerUsername());
            rm.put("courseName", req.getCourseName());
            rm.put("status", req.getStatus().name());
            rm.put("requestedAt", req.getRequestedAt());
            rm.put("reviewedBy", req.getReviewedBy());
            rm.put("reviewedAt", req.getReviewedAt());
            reqList.add(rm);
        }
        root.put("accessRequests", reqList);

        Map<String, Object> mentorMap = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entry : snapshot.mentorCourses.entrySet()) {
            mentorMap.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        root.put("mentorCourses", mentorMap);

        List<Object> attemptsList = new ArrayList<>();
        for (QuizAttempt attempt : snapshot.quizAttempts) {
            Map<String, Object> am = new LinkedHashMap<>();
            am.put("username", attempt.getUsername());
            am.put("courseName", attempt.getCourseName());
            am.put("score", attempt.getScore());
            am.put("totalQuestions", attempt.getTotalQuestions());
            am.put("passed", attempt.isPassed());
            am.put("durationSeconds", attempt.getDurationSeconds());
            am.put("completedAt", attempt.getCompletedAt());
            attemptsList.add(am);
        }
        root.put("quizAttempts", attemptsList);

        List<Object> swapsList = new ArrayList<>();
        for (SkillSwapRequest swap : snapshot.skillSwaps) {
            Map<String, Object> sm = new LinkedHashMap<>();
            sm.put("id", swap.getId());
            sm.put("requesterUsername", swap.getRequesterUsername());
            sm.put("recipientUsername", swap.getRecipientUsername());
            sm.put("offeredSkill", swap.getOfferedSkill());
            sm.put("requestedSkill", swap.getRequestedSkill());
            sm.put("proposedSchedule", swap.getProposedSchedule());
            sm.put("message", swap.getMessage());
            sm.put("status", swap.getStatus().name());
            sm.put("rating", swap.getRating());
            sm.put("feedback", swap.getFeedback());
            sm.put("createdAt", swap.getCreatedAt());
            swapsList.add(sm);
        }
        root.put("skillSwaps", swapsList);

        return root;
    }

    private DataSnapshot fromJsonMap(Map<String, Object> root) {
        DataSnapshot snapshot = new DataSnapshot();

        for (Object item : asList(root.get("users"))) {
            Map<String, Object> m = asStringMap(item);
            User u = new User(
                    asString(m.get("username")),
                    asString(m.get("passwordHash")),
                    asString(m.get("passwordSalt")),
                    asString(m.get("email")),
                    Role.fromString(asString(m.get("role"))),
                    asString(m.get("fullName")),
                    asString(m.get("bio")),
                    asStringList(m.get("skillsOffered")),
                    asStringList(m.get("skillsWanted")),
                    asString(m.get("createdAt"))
            );
            snapshot.users.put(u.getUsername(), u);
        }

        for (Object item : asList(root.get("courses"))) {
            Map<String, Object> m = asStringMap(item);
            Course c = new Course(
                    asString(m.get("name")),
                    asString(m.get("category")),
                    asString(m.get("level")),
                    asString(m.get("description"))
            );
            for (Object qItem : asList(m.get("questions"))) {
                Map<String, Object> qm = asStringMap(qItem);
                c.addQuestion(new Question(
                        asString(qm.get("prompt")),
                        asStringList(qm.get("options")),
                        asInt(qm.get("correctIndex")),
                        asString(qm.get("explanation"))
                ));
            }
            snapshot.courses.put(c.getName(), c);
        }

        for (Object item : asList(root.get("accessRequests"))) {
            Map<String, Object> rm = asStringMap(item);
            snapshot.accessRequests.add(new AccessRequest(
                    asString(rm.get("learnerUsername")),
                    asString(rm.get("courseName")),
                    EnrollmentStatus.fromString(asString(rm.get("status"))),
                    asString(rm.get("requestedAt")),
                    asString(rm.get("reviewedBy")),
                    asString(rm.get("reviewedAt"))
            ));
        }

        Map<String, Object> mentorMap = asStringMap(root.get("mentorCourses"));
        for (Map.Entry<String, Object> entry : mentorMap.entrySet()) {
            snapshot.mentorCourses.put(entry.getKey(), new LinkedHashSet<>(asStringList(entry.getValue())));
        }

        for (Object item : asList(root.get("quizAttempts"))) {
            Map<String, Object> am = asStringMap(item);
            snapshot.quizAttempts.add(new QuizAttempt(
                    asString(am.get("username")),
                    asString(am.get("courseName")),
                    asInt(am.get("score")),
                    asInt(am.get("totalQuestions")),
                    asBoolean(am.get("passed")),
                    asLong(am.get("durationSeconds")),
                    asString(am.get("completedAt"))
            ));
        }

        for (Object item : asList(root.get("skillSwaps"))) {
            Map<String, Object> sm = asStringMap(item);
            snapshot.skillSwaps.add(new SkillSwapRequest(
                    asString(sm.get("id")),
                    asString(sm.get("requesterUsername")),
                    asString(sm.get("recipientUsername")),
                    asString(sm.get("offeredSkill")),
                    asString(sm.get("requestedSkill")),
                    asString(sm.get("proposedSchedule")),
                    asString(sm.get("message")),
                    SwapStatus.fromString(asString(sm.get("status"))),
                    asInt(sm.get("rating")),
                    asString(sm.get("feedback")),
                    asString(sm.get("createdAt"))
            ));
        }

        return snapshot;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asStringMap(Object obj) {
        if (obj instanceof Map<?, ?>) {
            return (Map<String, Object>) obj;
        }
        return new LinkedHashMap<>();
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object obj) {
        if (obj instanceof List<?>) {
            return (List<Object>) obj;
        }
        return new ArrayList<>();
    }

    private static List<String> asStringList(Object obj) {
        List<String> out = new ArrayList<>();
        for (Object item : asList(obj)) {
            if (item != null) {
                out.add(item.toString());
            }
        }
        return out;
    }

    private static String asString(Object obj) {
        return obj == null ? "" : obj.toString();
    }

    private static int asInt(Object obj) {
        return obj instanceof Number ? ((Number) obj).intValue() : 0;
    }

    private static long asLong(Object obj) {
        return obj instanceof Number ? ((Number) obj).longValue() : 0L;
    }

    private static boolean asBoolean(Object obj) {
        return obj instanceof Boolean && (Boolean) obj;
    }

    /**
     * In-memory snapshot of all persistent data collections.
     */
    public static final class DataSnapshot {
        public final Map<String, User> users = new LinkedHashMap<>();
        public final Map<String, Course> courses = new LinkedHashMap<>();
        public final List<AccessRequest> accessRequests = new ArrayList<>();
        public final Map<String, Set<String>> mentorCourses = new LinkedHashMap<>();
        public final List<QuizAttempt> quizAttempts = new ArrayList<>();
        public final List<SkillSwapRequest> skillSwaps = new ArrayList<>();
    }
}
