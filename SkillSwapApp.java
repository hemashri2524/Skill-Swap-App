import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

public class SkillSwapApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                WelcomeFrame frame = new WelcomeFrame();
                frame.setVisible(true);
            }
        });
    }
}

class User {
    private String username;
    private String password;
    private String email;
    private String role;
    private String fullName;

    public User(String username, String password, String email, String role) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.fullName = username;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}

class Question {
    private String question;
    private String[] options;
    private int correctAnswer;

    public Question(String question, String[] options, int correctAnswer) {
        this.question = question;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public String getQuestion() {
        return question;
    }

    public String[] getOptions() {
        return options;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }
}

class Course {
    private String name;
    private String description;
    private ArrayList questions;

    public Course(String name, String description) {
        this.name = name;
        this.description = description;
        this.questions = new ArrayList();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void addQuestion(Question q) {
        questions.add(q);
    }

    public ArrayList getQuestions() {
        return questions;
    }
}

class Database {
    private static HashMap users = new HashMap();
    private static HashMap courses = new HashMap();
    private static ArrayList accessRequests = new ArrayList();
    private static HashMap enrollments = new HashMap();
    private static HashMap mentorCourses = new HashMap();

    static {
        users.put("admin", new User("admin", "admin123", "admin@skillswap.com", "admin"));
        initializeCourses();
    }

    private static void initializeCourses() {
        Course java = new Course("Java", "Learn Java programming from basics to advanced concepts");
        java.addQuestion(new Question("What is the extension of Java files?",
                new String[] { "A. .java", "B. .class", "C. .jar", "D. .jv" }, 0));
        java.addQuestion(new Question("Which method is the entry point?",
                new String[] { "A. start()", "B. main()", "C. run()", "D. begin()" }, 1));
        java.addQuestion(new Question("What does JVM stand for?",
                new String[] { "A. Java Virtual Machine", "B. Java Variable Method", "C. Java Visual Manager",
                        "D. None" },
                0));
        java.addQuestion(new Question("What is polymorphism?",
                new String[] { "A. Multiple forms", "B. Inheritance", "C. Encapsulation", "D. Abstraction" }, 0));
        java.addQuestion(new Question("Which collection does not allow duplicates?",
                new String[] { "A. List", "B. Set", "C. Map", "D. Queue" }, 1));

        Course python = new Course("Python", "Master Python programming with hands-on examples");
        python.addQuestion(new Question("What is the correct extension for Python files?",
                new String[] { "A. .py", "B. .python", "C. .pt", "D. .pyt" }, 0));
        python.addQuestion(new Question("Which keyword is used to define a function?",
                new String[] { "A. function", "B. def", "C. func", "D. define" }, 1));
        python.addQuestion(new Question("What is used for single-line comments?",
                new String[] { "A. //", "B. #", "C. /*", "D. --" }, 1));
        python.addQuestion(new Question("What is a lambda function?",
                new String[] { "A. Named function", "B. Anonymous function", "C. Class method", "D. Module" }, 1));
        python.addQuestion(new Question("What is the GIL?",
                new String[] { "A. Global Import Lock", "B. Global Interpreter Lock", "C. General Interface",
                        "D. Nothing" },
                1));

        Course webDev = new Course("Web Development", "Build modern websites with HTML, CSS, and JavaScript");
        webDev.addQuestion(new Question("What does HTML stand for?",
                new String[] { "A. Hyper Text Markup Language", "B. Home Tool Markup Language",
                        "C. Hyperlinks and Text Markup Language", "D. None" },
                0));
        webDev.addQuestion(new Question("Which property is used to change background color in CSS?",
                new String[] { "A. bgcolor", "B. color", "C. background-color", "D. bg-color" }, 2));
        webDev.addQuestion(new Question("What does DOM stand for?",
                new String[] { "A. Document Object Model", "B. Data Object Model", "C. Display Object Management",
                        "D. None" },
                0));
        webDev.addQuestion(new Question("Which method is used to select an element by ID?",
                new String[] { "A. getElement()", "B. getElementById()", "C. selectById()", "D. findElement()" }, 1));
        webDev.addQuestion(new Question("What is CSS used for?",
                new String[] { "A. Styling", "B. Programming", "C. Database", "D. Networking" }, 0));

        courses.put("Java", java);
        courses.put("Python", python);
        courses.put("Web Development", webDev);
    }

    public static boolean registerUser(String username, String password, String email, String role) {
        if (users.containsKey(username)) {
            return false;
        }
        users.put(username, new User(username, password, email, role));
        enrollments.put(username, new ArrayList());

        // If mentor, initialize their course list
        if (role.equals("mentor")) {
            mentorCourses.put(username, new ArrayList());
        }

        return true;
    }

    public static User loginUser(String username, String password) {
        User user = (User) users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public static User getUserByEmail(String email) {
        Iterator it = users.values().iterator();
        while (it.hasNext()) {
            User user = (User) it.next();
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }

    public static HashMap getCourses() {
        return courses;
    }

    public static void requestAccess(String username, String courseName) {
        String request = username + ":" + courseName;
        if (!accessRequests.contains(request)) {
            accessRequests.add(request);
        }
    }

    public static ArrayList getAccessRequests() {
        return accessRequests;
    }

    public static void approveAccess(String username, String courseName) {
        ArrayList userCourses = (ArrayList) enrollments.get(username);
        if (userCourses != null && !userCourses.contains(courseName)) {
            userCourses.add(courseName);
        }
        String request = username + ":" + courseName;
        accessRequests.remove(request);
    }

    public static ArrayList getEnrolledCourses(String username) {
        ArrayList courses = (ArrayList) enrollments.get(username);
        if (courses == null) {
            return new ArrayList();
        }
        return courses;
    }

    public static HashMap getAllUsers() {
        return users;
    }

    public static User getUser(String username) {
        return (User) users.get(username);
    }

    public static void assignCourseToMentor(String mentorUsername, String courseName) {
        ArrayList mentorCourseList = (ArrayList) mentorCourses.get(mentorUsername);
        if (mentorCourseList != null && !mentorCourseList.contains(courseName)) {
            mentorCourseList.add(courseName);
        }
    }

    public static ArrayList getMentorCourses(String mentorUsername) {
        ArrayList courseList = (ArrayList) mentorCourses.get(mentorUsername);
        if (courseList == null) {
            return new ArrayList();
        }
        return courseList;
    }

    public static ArrayList getRequestsForMentor(String mentorUsername) {
        ArrayList mentorCourseList = getMentorCourses(mentorUsername);
        ArrayList relevantRequests = new ArrayList();

        for (int i = 0; i < accessRequests.size(); i++) {
            String request = (String) accessRequests.get(i);
            String[] parts = request.split(":");
            if (parts.length == 2) {
                String courseName = parts[1];
                if (mentorCourseList.contains(courseName)) {
                    relevantRequests.add(request);
                }
            }
        }

        return relevantRequests;
    }
}

class WelcomeFrame extends JFrame {
    public WelcomeFrame() {
        setTitle("Skill Swap - Welcome");
        setSize(600, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JLabel titleLabel = new JLabel("Welcome to Skill Swap");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 200, 255));
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Learn and Share Skills Together");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        panel.add(subtitleLabel, gbc);

        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setFont(new Font("Arial", Font.BOLD, 18));
        loginBtn.setPreferredSize(new Dimension(250, 60));
        loginBtn.setBackground(new Color(0, 150, 255));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorder(BorderFactory.createLineBorder(new Color(0, 200, 255), 2));
        gbc.gridy = 2;
        panel.add(loginBtn, gbc);

        JButton registerBtn = new JButton("REGISTER");
        registerBtn.setFont(new Font("Arial", Font.BOLD, 18));
        registerBtn.setPreferredSize(new Dimension(250, 60));
        registerBtn.setBackground(new Color(0, 200, 100));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 150), 2));
        gbc.gridy = 3;
        panel.add(registerBtn, gbc);

        JButton forgotBtn = new JButton("FORGOT PASSWORD?");
        forgotBtn.setFont(new Font("Arial", Font.BOLD, 16));
        forgotBtn.setPreferredSize(new Dimension(250, 50));
        forgotBtn.setBackground(new Color(255, 150, 0));
        forgotBtn.setForeground(Color.WHITE);
        forgotBtn.setFocusPainted(false);
        forgotBtn.setBorder(BorderFactory.createLineBorder(new Color(255, 200, 0), 2));
        gbc.gridy = 4;
        panel.add(forgotBtn, gbc);

        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        registerBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new RegisterFrame().setVisible(true);
                dispose();
            }
        });

        forgotBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ForgotPasswordFrame().setVisible(true);
                dispose();
            }
        });

        add(panel);
    }
}

class ForgotPasswordFrame extends JFrame {
    public ForgotPasswordFrame() {
        setTitle("Forgot Password");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Password Recovery");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 200, 255));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        JLabel infoLabel = new JLabel("Enter your email to recover password");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        infoLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        panel.add(infoLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(emailLabel, gbc);

        final JTextField emailField = new JTextField(20);
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        emailField.setBackground(new Color(40, 40, 40));
        emailField.setForeground(Color.WHITE);
        emailField.setCaretColor(Color.WHITE);
        emailField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        JButton recoverBtn = new JButton("RECOVER PASSWORD");
        recoverBtn.setFont(new Font("Arial", Font.BOLD, 16));
        recoverBtn.setPreferredSize(new Dimension(250, 50));
        recoverBtn.setBackground(new Color(255, 150, 0));
        recoverBtn.setForeground(Color.WHITE);
        recoverBtn.setFocusPainted(false);
        recoverBtn.setBorder(BorderFactory.createLineBorder(new Color(255, 200, 0), 2));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(recoverBtn, gbc);

        JButton backBtn = new JButton("BACK TO WELCOME");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setPreferredSize(new Dimension(250, 45));
        backBtn.setBackground(new Color(100, 100, 100));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 2));
        gbc.gridy = 4;
        panel.add(backBtn, gbc);

        recoverBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String email = emailField.getText().trim();
                if (email.isEmpty()) {
                    JOptionPane.showMessageDialog(ForgotPasswordFrame.this, "Please enter your email!");
                    return;
                }

                User user = Database.getUserByEmail(email);
                if (user != null) {
                    String newPass = JOptionPane.showInputDialog(ForgotPasswordFrame.this,
                            "Account found: " + user.getUsername() + "\nEnter new password:");
                    if (newPass != null && !newPass.isEmpty()) {
                        user.setPassword(newPass);
                        JOptionPane.showMessageDialog(ForgotPasswordFrame.this, "Password reset successful!");
                        new LoginFrame().setVisible(true);
                        dispose();
                    }
                } else {
                    JOptionPane.showMessageDialog(ForgotPasswordFrame.this, "No account found with this email!");
                }
            }
        });

        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new WelcomeFrame().setVisible(true);
                dispose();
            }
        });

        add(panel);
    }
}

class RegisterFrame extends JFrame {
    public RegisterFrame() {
        setTitle("Register - Skill Swap");
        setSize(600, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 200, 255));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(userLabel, gbc);

        final JTextField usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setBackground(new Color(40, 40, 40));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.WHITE);
        usernameField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(emailLabel, gbc);

        final JTextField emailField = new JTextField(20);
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        emailField.setBackground(new Color(40, 40, 40));
        emailField.setForeground(Color.WHITE);
        emailField.setCaretColor(Color.WHITE);
        emailField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(passLabel, gbc);

        final JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBackground(new Color(40, 40, 40));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setForeground(Color.WHITE);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(roleLabel, gbc);

        String[] roles = { "Learner", "Mentor" };
        final JComboBox roleCombo = new JComboBox(roles);
        roleCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        roleCombo.setBackground(new Color(40, 40, 40));
        roleCombo.setForeground(Color.WHITE);
        gbc.gridx = 1;
        panel.add(roleCombo, gbc);

        JButton registerBtn = new JButton("REGISTER");
        registerBtn.setFont(new Font("Arial", Font.BOLD, 16));
        registerBtn.setPreferredSize(new Dimension(250, 50));
        registerBtn.setBackground(new Color(0, 200, 100));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 150), 2));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(registerBtn, gbc);

        JButton backBtn = new JButton("BACK TO WELCOME");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setPreferredSize(new Dimension(250, 45));
        backBtn.setBackground(new Color(100, 100, 100));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 2));
        gbc.gridy = 6;
        panel.add(backBtn, gbc);

        registerBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String email = emailField.getText();
                String password = new String(passwordField.getPassword());
                String role = roleCombo.getSelectedItem().toString().toLowerCase();

                if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(RegisterFrame.this, "All fields are required!");
                    return;
                }

                if (Database.registerUser(username, password, email, role)) {
                    JOptionPane.showMessageDialog(RegisterFrame.this, "Registration successful! Please login.");
                    new LoginFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(RegisterFrame.this, "Username already exists!");
                }
            }
        });

        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new WelcomeFrame().setVisible(true);
                dispose();
            }
        });

        add(panel);
    }
}

class LoginFrame extends JFrame {
    public LoginFrame() {
        setTitle("Login - Skill Swap");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Login to Skill Swap");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 200, 255));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(userLabel, gbc);

        final JTextField usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setBackground(new Color(40, 40, 40));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.WHITE);
        usernameField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(passLabel, gbc);

        final JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBackground(new Color(40, 40, 40));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setFont(new Font("Arial", Font.BOLD, 16));
        loginBtn.setPreferredSize(new Dimension(250, 50));
        loginBtn.setBackground(new Color(0, 150, 255));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorder(BorderFactory.createLineBorder(new Color(0, 200, 255), 2));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        JButton backBtn = new JButton("BACK TO WELCOME");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setPreferredSize(new Dimension(250, 45));
        backBtn.setBackground(new Color(100, 100, 100));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 2));
        gbc.gridy = 4;
        panel.add(backBtn, gbc);

        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());

                User user = Database.loginUser(username, password);
                if (user != null) {
                    if (user.getRole().equals("learner")) {
                        new LearnerDashboard(user).setVisible(true);
                    } else if (user.getRole().equals("mentor")) {
                        new MentorDashboard(user).setVisible(true);
                    } else if (user.getRole().equals("admin")) {
                        new AdminDashboard(user).setVisible(true);
                    }
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Invalid credentials!");
                }
            }
        });

        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new WelcomeFrame().setVisible(true);
                dispose();
            }
        });

        add(panel);
    }
}

class ProfileFrame extends JFrame {
    private User user;

    public ProfileFrame(User user) {
        this.user = user;
        setTitle("My Profile");
        setSize(600, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Profile Settings");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 200, 255));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(nameLabel, gbc);

        final JTextField nameField = new JTextField(20);
        nameField.setText(user.getFullName());
        nameField.setFont(new Font("Arial", Font.PLAIN, 14));
        nameField.setBackground(new Color(40, 40, 40));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        nameField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(userLabel, gbc);

        JTextField usernameField = new JTextField(20);
        usernameField.setText(user.getUsername());
        usernameField.setEditable(false);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setBackground(new Color(60, 60, 60));
        usernameField.setForeground(new Color(180, 180, 180));
        usernameField.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100), 2));
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(emailLabel, gbc);

        final JTextField emailField = new JTextField(20);
        emailField.setText(user.getEmail());
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        emailField.setBackground(new Color(40, 40, 40));
        emailField.setForeground(Color.WHITE);
        emailField.setCaretColor(Color.WHITE);
        emailField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setForeground(Color.WHITE);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(roleLabel, gbc);

        JTextField roleField = new JTextField(20);
        roleField.setText(user.getRole().toUpperCase());
        roleField.setEditable(false);
        roleField.setFont(new Font("Arial", Font.PLAIN, 14));
        roleField.setBackground(new Color(60, 60, 60));
        roleField.setForeground(new Color(180, 180, 180));
        roleField.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100), 2));
        gbc.gridx = 1;
        panel.add(roleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        JLabel passLabel = new JLabel("New Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(passLabel, gbc);

        final JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBackground(new Color(40, 40, 40));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JLabel passHintLabel = new JLabel("(Leave blank to keep current password)");
        passHintLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        passHintLabel.setForeground(new Color(150, 150, 150));
        gbc.gridx = 1;
        gbc.gridy = 6;
        panel.add(passHintLabel, gbc);

        JButton saveBtn = new JButton("SAVE CHANGES");
        saveBtn.setFont(new Font("Arial", Font.BOLD, 16));
        saveBtn.setPreferredSize(new Dimension(250, 50));
        saveBtn.setBackground(new Color(0, 200, 100));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 150), 2));
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        panel.add(saveBtn, gbc);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(Color.BLACK);

        JButton closeBtn = new JButton("CLOSE");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 14));
        closeBtn.setPreferredSize(new Dimension(120, 45));
        closeBtn.setBackground(new Color(100, 100, 100));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 2));
        buttonPanel.add(closeBtn);

        final JButton logoutBtn = new JButton("LOGOUT");
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        logoutBtn.setPreferredSize(new Dimension(120, 45));
        logoutBtn.setBackground(new Color(255, 50, 50));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createLineBorder(new Color(255, 100, 100), 2));
        buttonPanel.add(logoutBtn);

        gbc.gridy = 8;
        panel.add(buttonPanel, gbc);

        saveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String newName = nameField.getText().trim();
                String newEmail = emailField.getText().trim();
                String newPassword = new String(passwordField.getPassword());

                if (newName.isEmpty() || newEmail.isEmpty()) {
                    JOptionPane.showMessageDialog(ProfileFrame.this, "Name and Email cannot be empty!");
                    return;
                }

                user.setFullName(newName);
                user.setEmail(newEmail);

                if (!newPassword.isEmpty()) {
                    user.setPassword(newPassword);
                    JOptionPane.showMessageDialog(ProfileFrame.this, "Profile and password updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(ProfileFrame.this, "Profile updated successfully!");
                }

                dispose();
            }
        });

        closeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        logoutBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(ProfileFrame.this,
                        "Are you sure you want to logout?",
                        "Confirm Logout",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    // Close all open windows and return to welcome
                    Window[] windows = Window.getWindows();
                    for (int i = 0; i < windows.length; i++) {
                        windows[i].dispose();
                    }
                    new WelcomeFrame().setVisible(true);
                }
            }
        });

        add(panel);
    }
}

class LearnerDashboard extends JFrame {
    private User user;

    public LearnerDashboard(User user) {
        this.user = user;
        setTitle("Learner Dashboard - " + user.getUsername());
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(15, 15, 15));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getFullName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(0, 200, 255));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton profileBtn = new JButton("MY PROFILE");
        profileBtn.setBackground(new Color(255, 150, 0));
        profileBtn.setForeground(Color.WHITE);
        profileBtn.setFocusPainted(false);
        profileBtn.setFont(new Font("Arial", Font.BOLD, 12));
        profileBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ProfileFrame(user).setVisible(true);
            }
        });
        topPanel.add(profileBtn, BorderLayout.EAST);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.BLACK);
        tabbedPane.setForeground(Color.WHITE);

        tabbedPane.addTab("Available Courses", createCoursesPanel());
        tabbedPane.addTab("My Courses", createMyCoursesPanel());

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Browse & Request Course Access");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 200, 255));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel coursesPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        coursesPanel.setBackground(new Color(20, 20, 20));

        HashMap courses = Database.getCourses();
        ArrayList enrolledCourses = Database.getEnrolledCourses(user.getUsername());

        Iterator it = courses.keySet().iterator();
        while (it.hasNext()) {
            final String courseName = (String) it.next();
            final Course course = (Course) courses.get(courseName);

            JPanel courseCard = new JPanel(new BorderLayout(8, 8));
            courseCard.setBorder(BorderFactory.createLineBorder(new Color(0, 150, 255), 2));
            courseCard.setBackground(new Color(30, 30, 30));

            JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
            infoPanel.setBackground(new Color(30, 30, 30));

            JLabel nameLabel = new JLabel(courseName);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
            nameLabel.setForeground(Color.WHITE);
            infoPanel.add(nameLabel);

            JLabel descLabel = new JLabel("<html>" + course.getDescription() + "</html>");
            descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            descLabel.setForeground(new Color(200, 200, 200));
            infoPanel.add(descLabel);

            JLabel questionsLabel = new JLabel("Total Questions: " + course.getQuestions().size());
            questionsLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            questionsLabel.setForeground(new Color(150, 150, 150));
            infoPanel.add(questionsLabel);

            courseCard.add(infoPanel, BorderLayout.CENTER);

            if (enrolledCourses.contains(courseName)) {
                JButton enrolledBtn = new JButton("✓ ENROLLED");
                enrolledBtn.setBackground(new Color(0, 200, 100));
                enrolledBtn.setForeground(Color.WHITE);
                enrolledBtn.setEnabled(false);
                enrolledBtn.setFont(new Font("Arial", Font.BOLD, 14));
                enrolledBtn.setPreferredSize(new Dimension(180, 45));
                courseCard.add(enrolledBtn, BorderLayout.SOUTH);
            } else {
                JButton requestBtn = new JButton("REQUEST ACCESS");
                requestBtn.setBackground(new Color(0, 150, 255));
                requestBtn.setForeground(Color.WHITE);
                requestBtn.setFocusPainted(false);
                requestBtn.setFont(new Font("Arial", Font.BOLD, 14));
                requestBtn.setPreferredSize(new Dimension(180, 45));
                requestBtn.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        Database.requestAccess(user.getUsername(), courseName);
                        JOptionPane.showMessageDialog(LearnerDashboard.this,
                                "Access request sent for " + courseName + "!\nPlease wait for approval.");
                        dispose();
                        new LearnerDashboard(user).setVisible(true);
                    }
                });
                courseCard.add(requestBtn, BorderLayout.SOUTH);
            }

            coursesPanel.add(courseCard);
        }

        JScrollPane scrollPane = new JScrollPane(coursesPanel);
        scrollPane.getViewport().setBackground(new Color(20, 20, 20));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMyCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("My Enrolled Courses");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 200, 255));
        panel.add(titleLabel, BorderLayout.NORTH);

        ArrayList enrolledCourses = Database.getEnrolledCourses(user.getUsername());

        if (enrolledCourses.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(20, 20, 20));

            JLabel emptyLabel = new JLabel(
                    "<html><center>No courses enrolled yet.<br>Request access from Available Courses tab.</center></html>");
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            emptyLabel.setForeground(Color.WHITE);
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyPanel.add(emptyLabel);

            panel.add(emptyPanel, BorderLayout.CENTER);
        } else {
            JPanel coursesPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            coursesPanel.setBackground(new Color(20, 20, 20));

            HashMap allCourses = Database.getCourses();

            for (int i = 0; i < enrolledCourses.size(); i++) {
                final String courseName = (String) enrolledCourses.get(i);
                final Course course = (Course) allCourses.get(courseName);

                JPanel courseCard = new JPanel(new BorderLayout(15, 10));
                courseCard.setBorder(BorderFactory.createLineBorder(new Color(0, 200, 100), 2));
                courseCard.setBackground(new Color(30, 30, 30));
                courseCard.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0, 200, 100), 2),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)));

                JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
                infoPanel.setBackground(new Color(30, 30, 30));

                JLabel nameLabel = new JLabel(courseName);
                nameLabel.setFont(new Font("Arial", Font.BOLD, 20));
                nameLabel.setForeground(Color.WHITE);
                infoPanel.add(nameLabel);

                if (course != null) {
                    JLabel descLabel = new JLabel("<html>" + course.getDescription() + "</html>");
                    descLabel.setFont(new Font("Arial", Font.PLAIN, 13));
                    descLabel.setForeground(new Color(200, 200, 200));
                    infoPanel.add(descLabel);

                    JLabel questionsLabel = new JLabel("Questions: " + course.getQuestions().size());
                    questionsLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                    questionsLabel.setForeground(new Color(150, 150, 150));
                    infoPanel.add(questionsLabel);
                }

                courseCard.add(infoPanel, BorderLayout.CENTER);

                JButton startBtn = new JButton("START LEARNING");
                startBtn.setBackground(new Color(0, 200, 100));
                startBtn.setForeground(Color.WHITE);
                startBtn.setFocusPainted(false);
                startBtn.setFont(new Font("Arial", Font.BOLD, 16));
                startBtn.setPreferredSize(new Dimension(180, 45));
                startBtn.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        new QuizFrame(user, courseName).setVisible(true);
                    }
                });
                courseCard.add(startBtn, BorderLayout.EAST);

                coursesPanel.add(courseCard);
            }

            JScrollPane scrollPane = new JScrollPane(coursesPanel);
            scrollPane.getViewport().setBackground(new Color(20, 20, 20));
            panel.add(scrollPane, BorderLayout.CENTER);
        }

        return panel;
    }
}

class MentorDashboard extends JFrame {
    private User user;

    public MentorDashboard(User user) {
        this.user = user;
        setTitle("Mentor Dashboard - " + user.getUsername());
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(15, 15, 15));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getFullName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(0, 200, 255));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton profileBtn = new JButton("MY PROFILE");
        profileBtn.setBackground(new Color(255, 150, 0));
        profileBtn.setForeground(Color.WHITE);
        profileBtn.setFocusPainted(false);
        profileBtn.setFont(new Font("Arial", Font.BOLD, 12));
        profileBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ProfileFrame(user).setVisible(true);
            }
        });
        topPanel.add(profileBtn, BorderLayout.EAST);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.BLACK);
        tabbedPane.setForeground(Color.WHITE);

        tabbedPane.addTab("My Courses", createMyCoursesPanel());
        tabbedPane.addTab("All Courses", createAllCoursesPanel());
        tabbedPane.addTab("Access Requests", createRequestsPanel());

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createMyCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Courses You're Mentoring");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 200, 255));
        panel.add(titleLabel, BorderLayout.NORTH);

        ArrayList mentorCoursesList = Database.getMentorCourses(user.getUsername());

        if (mentorCoursesList.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(20, 20, 20));

            JLabel emptyLabel = new JLabel(
                    "<html><center>You haven't selected any courses to mentor yet.<br>Go to 'All Courses' tab to select courses.</center></html>");
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            emptyLabel.setForeground(Color.WHITE);
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyPanel.add(emptyLabel);

            panel.add(emptyPanel, BorderLayout.CENTER);
        } else {
            JPanel coursesPanel = new JPanel(new GridLayout(0, 2, 15, 15));
            coursesPanel.setBackground(new Color(20, 20, 20));

            HashMap allCourses = Database.getCourses();

            for (int i = 0; i < mentorCoursesList.size(); i++) {
                String courseName = (String) mentorCoursesList.get(i);
                Course course = (Course) allCourses.get(courseName);

                if (course != null) {
                    JPanel courseCard = new JPanel(new BorderLayout(8, 8));
                    courseCard.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(0, 200, 100), 2),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)));
                    courseCard.setBackground(new Color(30, 30, 30));

                    JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
                    infoPanel.setBackground(new Color(30, 30, 30));

                    JLabel nameLabel = new JLabel(courseName);
                    nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
                    nameLabel.setForeground(Color.WHITE);
                    infoPanel.add(nameLabel);

                    JLabel descLabel = new JLabel("<html>" + course.getDescription() + "</html>");
                    descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                    descLabel.setForeground(new Color(200, 200, 200));
                    infoPanel.add(descLabel);

                    JLabel questionsLabel = new JLabel("Questions: " + course.getQuestions().size());
                    questionsLabel.setForeground(new Color(150, 150, 150));
                    questionsLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                    infoPanel.add(questionsLabel);

                    courseCard.add(infoPanel, BorderLayout.CENTER);

                    JLabel statusLabel = new JLabel("✓ MENTORING");
                    statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
                    statusLabel.setForeground(new Color(0, 255, 100));
                    statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    courseCard.add(statusLabel, BorderLayout.SOUTH);

                    coursesPanel.add(courseCard);
                }
            }

            JScrollPane scrollPane = new JScrollPane(coursesPanel);
            scrollPane.getViewport().setBackground(new Color(20, 20, 20));
            panel.add(scrollPane, BorderLayout.CENTER);
        }

        return panel;
    }

    private JPanel createAllCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Select Courses to Mentor");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 200, 255));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel coursesPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        coursesPanel.setBackground(new Color(20, 20, 20));

        HashMap courses = Database.getCourses();
        final ArrayList mentorCoursesList = Database.getMentorCourses(user.getUsername());

        Iterator it = courses.keySet().iterator();
        while (it.hasNext()) {
            final String courseName = (String) it.next();
            final Course course = (Course) courses.get(courseName);

            JPanel courseCard = new JPanel(new BorderLayout(8, 8));
            courseCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 150, 0), 2),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)));
            courseCard.setBackground(new Color(30, 30, 30));

            JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
            infoPanel.setBackground(new Color(30, 30, 30));

            JLabel nameLabel = new JLabel(courseName);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
            nameLabel.setForeground(Color.WHITE);
            infoPanel.add(nameLabel);

            JLabel descLabel = new JLabel("<html>" + course.getDescription() + "</html>");
            descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            descLabel.setForeground(new Color(200, 200, 200));
            infoPanel.add(descLabel);

            JLabel questionsLabel = new JLabel("Questions: " + course.getQuestions().size());
            questionsLabel.setForeground(new Color(150, 150, 150));
            questionsLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            infoPanel.add(questionsLabel);

            courseCard.add(infoPanel, BorderLayout.CENTER);

            if (mentorCoursesList.contains(courseName)) {
                JButton selectedBtn = new JButton("✓ SELECTED");
                selectedBtn.setBackground(new Color(0, 200, 100));
                selectedBtn.setForeground(Color.WHITE);
                selectedBtn.setEnabled(false);
                selectedBtn.setFont(new Font("Arial", Font.BOLD, 14));
                selectedBtn.setPreferredSize(new Dimension(180, 45));
                courseCard.add(selectedBtn, BorderLayout.SOUTH);
            } else {
                JButton selectBtn = new JButton("SELECT TO MENTOR");
                selectBtn.setBackground(new Color(255, 150, 0));
                selectBtn.setForeground(Color.WHITE);
                selectBtn.setFocusPainted(false);
                selectBtn.setFont(new Font("Arial", Font.BOLD, 14));
                selectBtn.setPreferredSize(new Dimension(180, 45));
                selectBtn.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        Database.assignCourseToMentor(user.getUsername(), courseName);
                        JOptionPane.showMessageDialog(MentorDashboard.this,
                                "You are now mentoring " + courseName
                                        + "!\nYou can now approve access requests for this course.");
                        dispose();
                        new MentorDashboard(user).setVisible(true);
                    }
                });
                courseCard.add(selectBtn, BorderLayout.SOUTH);
            }

            coursesPanel.add(courseCard);
        }

        JScrollPane scrollPane = new JScrollPane(coursesPanel);
        scrollPane.getViewport().setBackground(new Color(20, 20, 20));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Course Access Requests (Your Courses Only)");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 200, 255));
        panel.add(titleLabel, BorderLayout.NORTH);

        final ArrayList requests = Database.getRequestsForMentor(user.getUsername());
        final DefaultListModel listModel = new DefaultListModel();

        if (requests.isEmpty()) {
            listModel.addElement("No pending requests for your courses");
        } else {
            for (int i = 0; i < requests.size(); i++) {
                String request = (String) requests.get(i);
                String[] parts = request.split(":");
                if (parts.length == 2) {
                    listModel.addElement("User: " + parts[0] + " → Course: " + parts[1]);
                }
            }
        }

        final JList requestList = new JList(listModel);
        requestList.setFont(new Font("Arial", Font.PLAIN, 16));
        requestList.setBackground(new Color(30, 30, 30));
        requestList.setForeground(Color.WHITE);
        requestList.setSelectionBackground(new Color(0, 150, 255));

        JScrollPane scrollPane = new JScrollPane(requestList);
        scrollPane.getViewport().setBackground(new Color(20, 20, 20));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(20, 20, 20));

        JButton approveBtn = new JButton("APPROVE SELECTED");
        approveBtn.setBackground(new Color(0, 200, 100));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setFocusPainted(false);
        approveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        approveBtn.setPreferredSize(new Dimension(200, 50));
        approveBtn.setEnabled(!requests.isEmpty());
        approveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = requestList.getSelectedIndex();
                if (selectedIndex >= 0 && selectedIndex < requests.size()) {
                    String selected = (String) requests.get(selectedIndex);
                    String[] parts = selected.split(":");
                    if (parts.length == 2) {
                        Database.approveAccess(parts[0], parts[1]);
                        JOptionPane.showMessageDialog(MentorDashboard.this,
                                "Access approved for " + parts[0] + " to course " + parts[1] + "!");
                        dispose();
                        new MentorDashboard(user).setVisible(true);
                    }
                } else {
                    JOptionPane.showMessageDialog(MentorDashboard.this, "Please select a request to approve!");
                }
            }
        });
        buttonPanel.add(approveBtn);

        JLabel hintLabel = new JLabel("Tip: Select courses from 'All Courses' tab to see requests");
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        hintLabel.setForeground(new Color(150, 150, 150));
        buttonPanel.add(hintLabel);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }
}

class AdminDashboard extends JFrame {
    private User user;

    public AdminDashboard(User user) {
        this.user = user;
        setTitle("Admin Dashboard - " + user.getUsername());
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(15, 15, 15));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel welcomeLabel = new JLabel("Welcome, Administrator!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(0, 200, 255));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton profileBtn = new JButton("MY PROFILE");
        profileBtn.setBackground(new Color(255, 150, 0));
        profileBtn.setForeground(Color.WHITE);
        profileBtn.setFocusPainted(false);
        profileBtn.setFont(new Font("Arial", Font.BOLD, 12));
        profileBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ProfileFrame(user).setVisible(true);
            }
        });
        topPanel.add(profileBtn, BorderLayout.EAST);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.BLACK);
        tabbedPane.setForeground(Color.WHITE);

        tabbedPane.addTab("Access Requests", createRequestsPanel());
        tabbedPane.addTab("All Users", createUsersPanel());
        tabbedPane.addTab("All Courses", createCoursesPanel());

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Pending Course Access Requests");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 200, 255));
        panel.add(titleLabel, BorderLayout.NORTH);

        final ArrayList requests = Database.getAccessRequests();
        final DefaultListModel listModel = new DefaultListModel();

        if (requests.isEmpty()) {
            listModel.addElement("No pending requests");
        } else {
            for (int i = 0; i < requests.size(); i++) {
                String request = (String) requests.get(i);
                String[] parts = request.split(":");
                if (parts.length == 2) {
                    listModel.addElement("User: " + parts[0] + " → Course: " + parts[1]);
                }
            }
        }

        final JList requestList = new JList(listModel);
        requestList.setFont(new Font("Arial", Font.PLAIN, 16));
        requestList.setBackground(new Color(30, 30, 30));
        requestList.setForeground(Color.WHITE);
        requestList.setSelectionBackground(new Color(0, 150, 255));

        JScrollPane scrollPane = new JScrollPane(requestList);
        scrollPane.getViewport().setBackground(new Color(20, 20, 20));
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton approveBtn = new JButton("APPROVE SELECTED");
        approveBtn.setBackground(new Color(0, 200, 100));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setFocusPainted(false);
        approveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        approveBtn.setPreferredSize(new Dimension(200, 50));
        approveBtn.setEnabled(!requests.isEmpty());
        approveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = requestList.getSelectedIndex();
                if (selectedIndex >= 0 && selectedIndex < requests.size()) {
                    String selected = (String) requests.get(selectedIndex);
                    String[] parts = selected.split(":");
                    if (parts.length == 2) {
                        Database.approveAccess(parts[0], parts[1]);
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Access approved for " + parts[0] + "!");
                        dispose();
                        new AdminDashboard(user).setVisible(true);
                    }
                } else {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please select a request to approve!");
                }
            }
        });
        panel.add(approveBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("All Registered Users");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 200, 255));
        panel.add(titleLabel, BorderLayout.NORTH);

        HashMap users = Database.getAllUsers();
        DefaultListModel listModel = new DefaultListModel();

        Iterator it = users.values().iterator();
        while (it.hasNext()) {
            User u = (User) it.next();
            listModel.addElement(u.getUsername() + " (" + u.getRole() + ") - " + u.getEmail());
        }

        JList userList = new JList(listModel);
        userList.setFont(new Font("Arial", Font.PLAIN, 16));
        userList.setBackground(new Color(30, 30, 30));
        userList.setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.getViewport().setBackground(new Color(20, 20, 20));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(20, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("All Available Courses");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 200, 255));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel coursesPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        coursesPanel.setBackground(new Color(20, 20, 20));

        HashMap courses = Database.getCourses();
        Iterator it = courses.keySet().iterator();
        while (it.hasNext()) {
            String courseName = (String) it.next();
            Course course = (Course) courses.get(courseName);

            JPanel courseCard = new JPanel(new BorderLayout(8, 8));
            courseCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 150, 255), 2),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)));
            courseCard.setBackground(new Color(30, 30, 30));

            JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
            infoPanel.setBackground(new Color(30, 30, 30));

            JLabel nameLabel = new JLabel(courseName);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
            nameLabel.setForeground(Color.WHITE);
            infoPanel.add(nameLabel);

            JLabel descLabel = new JLabel("<html>" + course.getDescription() + "</html>");
            descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            descLabel.setForeground(new Color(200, 200, 200));
            infoPanel.add(descLabel);

            JLabel questionsLabel = new JLabel("Total Questions: " + course.getQuestions().size());
            questionsLabel.setForeground(new Color(150, 150, 150));
            questionsLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            infoPanel.add(questionsLabel);

            courseCard.add(infoPanel, BorderLayout.CENTER);
            coursesPanel.add(courseCard);
        }

        JScrollPane scrollPane = new JScrollPane(coursesPanel);
        scrollPane.getViewport().setBackground(new Color(20, 20, 20));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
}

class QuizFrame extends JFrame {
    private User user;
    private String courseName;
    private ArrayList questions;
    private int currentQuestion = 0;
    private int score = 0;
    private ButtonGroup optionsGroup;
    private JLabel questionLabel;
    private JRadioButton[] optionButtons;
    private JButton nextBtn;
    private JLabel progressLabel;

    public QuizFrame(User user, String courseName) {
        this.user = user;
        this.courseName = courseName;

        Course course = (Course) Database.getCourses().get(courseName);
        this.questions = course.getQuestions();

        setTitle(courseName + " - Quiz");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setupUI();
        loadQuestion();
    }

    private void setupUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.BLACK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel progressPanel = new JPanel(new BorderLayout());
        progressPanel.setBackground(Color.BLACK);
        progressLabel = new JLabel("Question 1 of " + questions.size());
        progressLabel.setFont(new Font("Arial", Font.BOLD, 18));
        progressLabel.setForeground(new Color(0, 200, 255));
        progressPanel.add(progressLabel, BorderLayout.WEST);

        JLabel warningLabel = new JLabel("Cannot go back!");
        warningLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        warningLabel.setForeground(new Color(255, 100, 100));
        progressPanel.add(warningLabel, BorderLayout.EAST);

        mainPanel.add(progressPanel, BorderLayout.NORTH);

        JPanel questionPanel = new JPanel(new BorderLayout(10, 10));
        questionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 150, 255), 3),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        questionPanel.setBackground(new Color(30, 30, 30));

        questionLabel = new JLabel();
        questionLabel.setFont(new Font("Arial", Font.BOLD, 18));
        questionLabel.setForeground(Color.WHITE);
        questionPanel.add(questionLabel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 15, 15));
        optionsPanel.setBackground(new Color(30, 30, 30));
        optionsGroup = new ButtonGroup();
        optionButtons = new JRadioButton[4];

        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setFont(new Font("Arial", Font.PLAIN, 16));
            optionButtons[i].setBackground(new Color(30, 30, 30));
            optionButtons[i].setForeground(Color.WHITE);
            optionButtons[i].setFocusPainted(false);
            optionsGroup.add(optionButtons[i]);
            optionsPanel.add(optionButtons[i]);
        }

        questionPanel.add(optionsPanel, BorderLayout.CENTER);
        mainPanel.add(questionPanel, BorderLayout.CENTER);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        navPanel.setBackground(Color.BLACK);
        nextBtn = new JButton("NEXT QUESTION");
        nextBtn.setFont(new Font("Arial", Font.BOLD, 16));
        nextBtn.setBackground(new Color(0, 150, 255));
        nextBtn.setForeground(Color.WHITE);
        nextBtn.setFocusPainted(false);
        nextBtn.setPreferredSize(new Dimension(220, 55));

        nextBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                checkAnswer();
                currentQuestion++;
                if (currentQuestion < questions.size()) {
                    loadQuestion();
                } else {
                    showResults();
                }
            }
        });

        navPanel.add(nextBtn);
        mainPanel.add(navPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadQuestion() {
        Question q = (Question) questions.get(currentQuestion);
        questionLabel.setText("<html>" + (currentQuestion + 1) + ". " + q.getQuestion() + "</html>");

        String[] options = q.getOptions();
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(options[i]);
            optionButtons[i].setSelected(false);
        }

        progressLabel.setText("Question " + (currentQuestion + 1) + " of " + questions.size());

        if (currentQuestion == questions.size() - 1) {
            nextBtn.setText("FINISH QUIZ");
        }
    }

    private void checkAnswer() {
        Question q = (Question) questions.get(currentQuestion);
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected() && i == q.getCorrectAnswer()) {
                score++;
                break;
            }
        }
    }

    private void showResults() {
        dispose();

        final JFrame resultsFrame = new JFrame("Quiz Results");
        resultsFrame.setSize(550, 500);
        resultsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        resultsFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;

        JLabel titleLabel = new JLabel("Quiz Completed!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 200, 255));
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);

        double percentage = (score * 100.0) / questions.size();
        JLabel scoreLabel = new JLabel("Your Score: " + score + "/" + questions.size());
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 26));
        scoreLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        panel.add(scoreLabel, gbc);

        JLabel percentLabel = new JLabel(String.format("%.1f%%", percentage));
        percentLabel.setFont(new Font("Arial", Font.BOLD, 24));
        if (percentage >= 70) {
            percentLabel.setForeground(new Color(0, 255, 100));
        } else {
            percentLabel.setForeground(new Color(255, 100, 100));
        }
        gbc.gridy = 2;
        panel.add(percentLabel, gbc);

        String message;
        if (percentage >= 90) {
            message = "Excellent!";
        } else if (percentage >= 70) {
            message = "Good Job!";
        } else {
            message = "Keep Learning!";
        }
        JLabel msgLabel = new JLabel(message);
        msgLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        msgLabel.setForeground(Color.WHITE);
        gbc.gridy = 3;
        panel.add(msgLabel, gbc);

        String statusText = percentage >= 70 ? "Status: PASSED" : "Status: FAILED";
        JLabel statusLabel = new JLabel(statusText);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        if (percentage >= 70) {
            statusLabel.setForeground(new Color(0, 255, 100));
        } else {
            statusLabel.setForeground(new Color(255, 100, 100));
        }
        gbc.gridy = 4;
        panel.add(statusLabel, gbc);

        JButton closeBtn = new JButton("CLOSE");
        closeBtn.setPreferredSize(new Dimension(180, 50));
        closeBtn.setBackground(new Color(0, 150, 255));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        closeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resultsFrame.dispose();
            }
        });
        gbc.gridy = 5;
        panel.add(closeBtn, gbc);

        resultsFrame.add(panel);
        resultsFrame.setVisible(true);
    }
}