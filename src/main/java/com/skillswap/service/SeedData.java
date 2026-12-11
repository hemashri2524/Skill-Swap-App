package com.skillswap.service;

import com.skillswap.model.AccessRequest;
import com.skillswap.model.Course;
import com.skillswap.model.EnrollmentStatus;
import com.skillswap.model.Question;
import com.skillswap.model.Role;
import com.skillswap.model.SkillSwapRequest;
import com.skillswap.model.User;
import com.skillswap.security.PasswordHasher;
import com.skillswap.storage.FileDataStore.DataSnapshot;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Populates initial users, courses, and sample swap activity on first launch.
 */
public final class SeedData {
    private SeedData() {
    }

    public static void populate(DataSnapshot snapshot) {
        snapshot.users.clear();
        snapshot.courses.clear();
        snapshot.accessRequests.clear();
        snapshot.mentorCourses.clear();
        snapshot.quizAttempts.clear();
        snapshot.skillSwaps.clear();

        User admin = createUser(
                "admin",
                "admin123",
                "admin@skillswap.com",
                Role.ADMIN,
                "Platform Administrator",
                "Maintains courses, verifies access requests, and oversees the community.",
                Arrays.asList("Platform Operations", "Java"),
                Arrays.asList("DevOps")
        );
        User mentorAlex = createUser(
                "mentor_alex",
                "mentor123",
                "alex@skillswap.com",
                Role.MENTOR,
                "Alex Rivera",
                "Backend engineer mentoring Java and SQL, looking to pick up UI/UX and Python automation.",
                Arrays.asList("Java", "SQL & Databases", "System Design"),
                Arrays.asList("Python", "UI Design")
        );
        User mentorPriya = createUser(
                "mentor_priya",
                "mentor123",
                "priya@skillswap.com",
                Role.MENTOR,
                "Priya Nair",
                "Full-stack developer passionate about clean web apps and Git workflows.",
                Arrays.asList("Web Development", "Git & DevOps", "TypeScript"),
                Arrays.asList("Java", "SQL & Databases")
        );
        User learnerSam = createUser(
                "learner_sam",
                "learner123",
                "sam@skillswap.com",
                Role.LEARNER,
                "Sam Chen",
                "Data analyst building Python scripts and eager to swap skills in Java and Web Development.",
                Arrays.asList("Python", "Data Visualization", "UI Design"),
                Arrays.asList("Java", "Web Development", "SQL & Databases")
        );

        snapshot.users.put(admin.getUsername(), admin);
        snapshot.users.put(mentorAlex.getUsername(), mentorAlex);
        snapshot.users.put(mentorPriya.getUsername(), mentorPriya);
        snapshot.users.put(learnerSam.getUsername(), learnerSam);

        addDefaultCourses(snapshot);

        Set<String> alexCourses = new LinkedHashSet<>(Arrays.asList("Java", "SQL & Databases"));
        Set<String> priyaCourses = new LinkedHashSet<>(Arrays.asList("Web Development", "Git & DevOps"));
        snapshot.mentorCourses.put("mentor_alex", alexCourses);
        snapshot.mentorCourses.put("mentor_priya", priyaCourses);

        AccessRequest approvedPython = new AccessRequest("learner_sam", "Python");
        approvedPython.setStatus(EnrollmentStatus.APPROVED, "admin");
        snapshot.accessRequests.add(approvedPython);
        snapshot.accessRequests.add(new AccessRequest("learner_sam", "Java"));

        snapshot.skillSwaps.add(new SkillSwapRequest(
                "learner_sam",
                "mentor_alex",
                "Python",
                "Java",
                "Sat 10:00 AM - 11:00 AM",
                "Happy to walk through Python data scripts in exchange for Java OOP coaching!"
        ));
    }

    private static User createUser(String username,
                                   String password,
                                   String email,
                                   Role role,
                                   String fullName,
                                   String bio,
                                   List<String> offered,
                                   List<String> wanted) {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(password, salt);
        return new User(username, hash, salt, email, role, fullName, bio, offered, wanted, null);
    }

    private static void addDefaultCourses(DataSnapshot snapshot) {
        Course java = new Course("Java", "Programming", "Beginner",
                "Learn Java programming from core syntax and OOP principles to collections.");
        java.addQuestion(new Question("What is the file extension for Java source files?",
                Arrays.asList("A. .java", "B. .class", "C. .jar", "D. .jvm"), 0,
                "Java source code is saved in .java files before javac compiles them to .class bytecode."));
        java.addQuestion(new Question("Which method serves as the entry point of a standard Java application?",
                Arrays.asList("A. start()", "B. main(String[] args)", "C. run()", "D. init()"), 1,
                "The JVM invokes public static void main(String[] args) to launch an application."));
        java.addQuestion(new Question("What does JVM stand for?",
                Arrays.asList("A. Java Virtual Machine", "B. Java Variable Manager", "C. Java Visual Module", "D. Joint Virtual Memory"), 0,
                "The Java Virtual Machine executes compiled Java bytecode across platforms."));
        java.addQuestion(new Question("Which collection guarantees no duplicate elements?",
                Arrays.asList("A. ArrayList", "B. LinkedList", "C. Set", "D. Queue"), 2,
                "Implementations of java.util.Set enforce uniqueness among elements."));
        java.addQuestion(new Question("Which OOP concept allows a subclass to provide a specific implementation of a parent method?",
                Arrays.asList("A. Encapsulation", "B. Polymorphism / Overriding", "C. Serialization", "D. Composition"), 1,
                "Method overriding enables runtime polymorphism when calling methods through a base reference."));

        Course python = new Course("Python", "Programming", "Beginner",
                "Master Python fundamentals, functions, data structures, and runtime behavior.");
        python.addQuestion(new Question("What is the standard extension for Python source files?",
                Arrays.asList("A. .py", "B. .python", "C. .pt", "D. .pyc"), 0,
                "Python source scripts use the .py extension."));
        python.addQuestion(new Question("Which keyword defines a function in Python?",
                Arrays.asList("A. function", "B. def", "C. func", "D. define"), 1,
                "Functions in Python are declared using the def keyword."));
        python.addQuestion(new Question("Which character begins a single-line comment in Python?",
                Arrays.asList("A. //", "B. #", "C. /*", "D. --"), 1,
                "Python uses # for single-line comments."));
        python.addQuestion(new Question("What is a lambda expression in Python?",
                Arrays.asList("A. A named class", "B. An anonymous inline function", "C. A package manager", "D. A loop construct"), 1,
                "lambda creates small anonymous functions with a single expression."));
        python.addQuestion(new Question("What does GIL stand for in CPython?",
                Arrays.asList("A. Global Import Loader", "B. Global Interpreter Lock", "C. General Interface Layer", "D. Graph Index Lookup"), 1,
                "The Global Interpreter Lock synchronizes execution of Python bytecode threads in CPython."));

        Course webDev = new Course("Web Development", "Frontend", "Beginner",
                "Build accessible, responsive websites with semantic HTML, modern CSS, and JavaScript.");
        webDev.addQuestion(new Question("What does HTML stand for?",
                Arrays.asList("A. HyperText Markup Language", "B. Home Tool Markup Language", "C. Hyperlink Text Management Language", "D. High Transfer Markup Layer"), 0,
                "HTML stands for HyperText Markup Language."));
        webDev.addQuestion(new Question("Which CSS property changes an element's background color?",
                Arrays.asList("A. bgcolor", "B. color", "C. background-color", "D. fill-color"), 2,
                "background-color controls the background fill of a CSS box."));
        webDev.addQuestion(new Question("What does DOM stand for?",
                Arrays.asList("A. Document Object Model", "B. Data Object Mapper", "C. Display Output Manager", "D. Dynamic Object Memory"), 0,
                "The Document Object Model represents the page structure as a tree of objects."));
        webDev.addQuestion(new Question("Which JavaScript method selects an element by its id attribute?",
                Arrays.asList("A. getElement()", "B. document.getElementById()", "C. selectById()", "D. findNode()"), 1,
                "document.getElementById() returns the element matching the specified id."));
        webDev.addQuestion(new Question("Which CSS layout module is designed for two-dimensional rows and columns?",
                Arrays.asList("A. CSS Grid", "B. Float", "C. Inline-Block", "D. Z-Index"), 0,
                "CSS Grid supports simultaneous row and column layout tracks."));

        Course sql = new Course("SQL & Databases", "Data", "Intermediate",
                "Design normalized schemas and write expressive relational queries and joins.");
        sql.addQuestion(new Question("Which SQL clause filters rows before grouping?",
                Arrays.asList("A. WHERE", "B. HAVING", "C. ORDER BY", "D. LIMIT"), 0,
                "WHERE filters individual rows before GROUP BY aggregation."));
        sql.addQuestion(new Question("Which join returns only rows with matching keys in both tables?",
                Arrays.asList("A. LEFT JOIN", "B. RIGHT JOIN", "C. INNER JOIN", "D. CROSS JOIN"), 2,
                "INNER JOIN emits rows only where the join predicate matches in both tables."));
        sql.addQuestion(new Question("What uniquely identifies each row in a relational table?",
                Arrays.asList("A. Foreign Key", "B. Primary Key", "C. View", "D. Trigger"), 1,
                "A Primary Key uniquely identifies every record and cannot be NULL."));
        sql.addQuestion(new Question("Which aggregate function counts non-null values?",
                Arrays.asList("A. SUM()", "B. COUNT()", "C. TOTAL()", "D. SIZE()"), 1,
                "COUNT(column) counts all non-null values in the specified column."));
        sql.addQuestion(new Question("Which SQL command removes a table and its schema permanently?",
                Arrays.asList("A. DELETE TABLE", "B. REMOVE TABLE", "C. DROP TABLE", "D. TRUNCATE"), 2,
                "DROP TABLE removes both the data and table definition."));

        Course gitDevOps = new Course("Git & DevOps", "Tooling", "Intermediate",
                "Collaborate cleanly with Git branching, rebasing, pull requests, and CI basics.");
        gitDevOps.addQuestion(new Question("Which Git command creates and switches to a new branch?",
                Arrays.asList("A. git branch -move", "B. git checkout -b <name>", "C. git clone <name>", "D. git merge <name>"), 1,
                "git checkout -b (or git switch -c) creates and checks out a new branch."));
        gitDevOps.addQuestion(new Question("What does git status display?",
                Arrays.asList("A. Remote server uptime", "B. Working tree and staging area state", "C. Commit diff history", "D. Stash contents"), 1,
                "git status reports tracked/untracked changes and staged files."));
        gitDevOps.addQuestion(new Question("Which command downloads remote commits without merging them into your branch?",
                Arrays.asList("A. git pull", "B. git fetch", "C. git push", "D. git reset"), 1,
                "git fetch updates remote-tracking refs without modifying your working branch."));
        gitDevOps.addQuestion(new Question("What is the purpose of a .gitignore file?",
                Arrays.asList("A. Encrypt commits", "B. Specify untracked files Git should ignore", "C. Delete old branches", "D. Store credentials"), 1,
                ".gitignore lists filename patterns that Git should not track."));
        gitDevOps.addQuestion(new Question("What does CI stand for in DevOps?",
                Arrays.asList("A. Continuous Integration", "B. Code Inspection", "C. Container Index", "D. Central Infrastructure"), 0,
                "Continuous Integration automates building and testing every code change."));

        snapshot.courses.put(java.getName(), java);
        snapshot.courses.put(python.getName(), python);
        snapshot.courses.put(webDev.getName(), webDev);
        snapshot.courses.put(sql.getName(), sql);
        snapshot.courses.put(gitDevOps.getName(), gitDevOps);
    }
}
