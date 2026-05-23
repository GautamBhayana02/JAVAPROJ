import java.util.Scanner;

public class CollegeSystem {
    public static void main(String[] args) {
        AppController app = new AppController();
        app.run();
    }
}

class AppController {
    private final Scanner scanner = new Scanner(System.in);
    private final ActivityManager activityManager = new ActivityManager();
    private final PersonManager personManager = new PersonManager();
    private final RegistrationManager registrationManager = new RegistrationManager(activityManager, personManager);

    public void run() {
        seedData();
        boolean running = true;

        while (running) {
            printMenu();
            String option = scanner.nextLine().trim();

            try {
                switch (option) {
                    case "1":
                        createActivity();
                        break;
                    case "2":
                        listActivities();
                        break;
                    case "3":
                        createStudent();
                        break;
                    case "4":
                        listStudents();
                        break;
                    case "5":
                        createOrganizer();
                        break;
                    case "6":
                        listOrganizers();
                        break;
                    case "7":
                        registerStudent();
                        break;
                    case "8":
                        cancelRegistration();
                        break;
                    case "9":
                        showRegistrations();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option");
                        break;
                }
            } catch (AppException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n*** College System ***");
        System.out.println("1. Create Activity");
        System.out.println("2. List Activities");
        System.out.println("3. Create Student");
        System.out.println("4. List Students");
        System.out.println("5. Create Organizer");
        System.out.println("6. List Organizers");
        System.out.println("7. Register Student");
        System.out.println("8. Cancel Registration");
        System.out.println("9. Show Registrations");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private void seedData() {
        try {
            Organizer o1 = new Organizer("ORG-100", "CulturalClub", "culture@college.com");
            personManager.addOrganizer(o1);

            Activity a1 = new Activity("ACT-100", "Music Fest", "Fun fest", "Cultural", "ALL", 50, o1);
            activityManager.addActivity(a1);

            Student s1 = new Student("STU-001", "Amit Kumar", "EN123", "CSE");
            personManager.addStudent(s1);

            registrationManager.register(s1.getId(), a1.getId());
        } catch (Exception ignored) {
        }
    }

    private void createActivity() throws AppException {
        System.out.println("Enter Details: ");
        System.out.print("ID: ");
        String id = readNonEmpty();
        System.out.print("Title: ");
        String title = readNonEmpty();
        System.out.print("Description: ");
        String desc = readNonEmpty();
        System.out.print("Category: ");
        String cat = readNonEmpty();
        System.out.print("Dept: ");
        String dept = readNonEmpty();
        System.out.print("Capacity: ");
        int capacity = readPositiveInt();
        System.out.print("Organizer ID: ");
        String oid = readNonEmpty();

        Person p = personManager.findById(oid);
        if (!(p instanceof Organizer)) {
            throw new AppException("Organizer not found");
        }

        Activity a = new Activity(id, title, desc, cat, dept, capacity, (Organizer) p);
        activityManager.addActivity(a);
    }

    private void listActivities() {
        ActivityCursor cursor = activityManager.cursor();
        if (!cursor.hasAny()) {
            System.out.println("No activities");
        }

        while (cursor.hasNext()) {
            Activity a = cursor.next();
            System.out.println(a.display());
        }
    }

    private void createStudent() throws AppException {
        System.out.print("ID: ");
        String id = readNonEmpty();
        System.out.print("Name: ");
        String name = readNonEmpty();
        System.out.print("Enroll: ");
        String enroll = readNonEmpty();
        System.out.print("Dept: ");
        String dept = readNonEmpty();

        Student s = new Student(id, name, enroll, dept);
        personManager.addStudent(s);
    }

    private void listStudents() {
        PersonCursor cursor = personManager.studentCursor();
        if (!cursor.hasAny()) {
            System.out.println("No students");
        }

        while (cursor.hasNext()) {
            Person p = cursor.next();
            System.out.println(p.display());
        }
    }

    private void createOrganizer() throws AppException {
        System.out.print("ID: ");
        String id = readNonEmpty();
        System.out.print("Name: ");
        String name = readNonEmpty();
        System.out.print("Contact: ");
        String contact = readNonEmpty();

        Organizer o = new Organizer(id, name, contact);
        personManager.addOrganizer(o);
    }

    private void listOrganizers() {
        PersonCursor cursor = personManager.organizerCursor();
        if (!cursor.hasAny()) {
            System.out.println("No organizers");
        }

        while (cursor.hasNext()) {
            Person p = cursor.next();
            System.out.println(p.display());
        }
    }

    private void registerStudent() throws AppException {
        System.out.print("Student ID: ");
        String sid = readNonEmpty();
        System.out.print("Activity ID: ");
        String aid = readNonEmpty();

        registrationManager.register(sid, aid);
    }

    private void cancelRegistration() throws AppException {
        System.out.print("Student ID: ");
        String sid = readNonEmpty();
        System.out.print("Activity ID: ");
        String aid = readNonEmpty();

        registrationManager.cancel(sid, aid);
    }

    private void showRegistrations() {
        RegistrationCursor cursor = registrationManager.cursor();
        if (!cursor.hasAny()) {
            System.out.println("No registrations");
        }

        while (cursor.hasNext()) {
            Registration r = cursor.next();
            System.out.println(r.display());
        }
    }

    private String readNonEmpty() throws AppException {
        String s = scanner.nextLine().trim();
        if (s.isEmpty()) {
            throw new AppException("Cannot be empty");
        }
        return s;
    }

    private int readPositiveInt() throws AppException {
        try {
            int n = Integer.parseInt(scanner.nextLine().trim());
            if (n <= 0) {
                throw new AppException("Positive only");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new AppException("Invalid number");
        }
    }
}

class AppException extends Exception {
    public AppException(String msg) {
        super(msg);
    }
}

class DuplicateException extends AppException {
    public DuplicateException(String msg) {
        super(msg);
    }
}

class RegistrationException extends AppException {
    public RegistrationException(String msg) {
        super(msg);
    }
}

abstract class Person {
    private final String id;
    private final String name;
    private final String contact;

    public Person(String id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public abstract String display();
}

class Student extends Person {
    private final String enroll;
    private final String dept;

    public Student(String id, String name, String enroll, String dept) {
        super(id, name, "");
        this.enroll = enroll;
        this.dept = dept;
    }

    public String display() {
        return getId() + " | " + getName() + " | " + enroll + " | " + dept;
    }
}

class Organizer extends Person {
    public Organizer(String id, String name, String contact) {
        super(id, name, contact);
    }

    public String display() {
        return getId() + " | " + getName() + " | " + getContact();
    }
}

class Activity {
    private final String id;
    private final String title;
    private final String desc;
    private final String category;
    private final String dept;
    private final int capacity;
    private final Organizer organizer;
    private int enrolled = 0;

    public Activity(String id, String title, String desc, String category, String dept, int capacity, Organizer organizer) {
        this.id = id;
        this.title = title;
        this.desc = desc;
        this.category = category;
        this.dept = dept;
        this.capacity = capacity;
        this.organizer = organizer;
    }

    public String getId() {
        return id;
    }

    public String display() {
        return id + " | " + title + " | " + category + " | cap:" + capacity + " | enrolled:" + enrolled
                + " | org:" + organizer.getId();
    }

    public void enroll() throws RegistrationException {
        if (enrolled >= capacity) {
            throw new RegistrationException("Capacity full");
        }
        enrolled++;
    }

    public void unenroll() {
        if (enrolled > 0) {
            enrolled--;
        }
    }
}

class PersonManager {
    private PersonNode head;

    public void addStudent(Student s) throws AppException {
        if (findById(s.getId()) != null) {
            throw new DuplicateException("ID exists");
        }
        head = new PersonNode(s, head);
    }

    public void addOrganizer(Organizer o) throws AppException {
        if (findById(o.getId()) != null) {
            throw new DuplicateException("ID exists");
        }
        head = new PersonNode(o, head);
    }

    public Person findById(String id) {
        PersonNode cur = head;
        while (cur != null) {
            if (cur.data.getId().equals(id)) {
                return cur.data;
            }
            cur = cur.next;
        }
        return null;
    }

    public PersonCursor studentCursor() {
        PersonCursorImpl cursor = new PersonCursorImpl();
        PersonNode cur = head;
        while (cur != null) {
            if (cur.data instanceof Student) {
                cursor.add(cur.data);
            }
            cur = cur.next;
        }
        return cursor;
    }

    public PersonCursor organizerCursor() {
        PersonCursorImpl cursor = new PersonCursorImpl();
        PersonNode cur = head;
        while (cur != null) {
            if (cur.data instanceof Organizer) {
                cursor.add(cur.data);
            }
            cur = cur.next;
        }
        return cursor;
    }
}

class ActivityManager {
    private ActivityNode head;

    public void addActivity(Activity a) throws AppException {
        if (findById(a.getId()) != null) {
            throw new DuplicateException("ID exists");
        }
        head = new ActivityNode(a, head);
    }

    public Activity findById(String id) {
        ActivityNode cur = head;
        while (cur != null) {
            if (cur.data.getId().equals(id)) {
                return cur.data;
            }
            cur = cur.next;
        }
        return null;
    }

    public ActivityCursor cursor() {
        ActivityCursorImpl cursor = new ActivityCursorImpl();
        ActivityNode cur = head;
        while (cur != null) {
            cursor.add(cur.data);
            cur = cur.next;
        }
        return cursor;
    }
}

class RegistrationManager {
    private RegNode head;
    private final ActivityManager activityManager;
    private final PersonManager personManager;

    public RegistrationManager(ActivityManager am, PersonManager pm) {
        activityManager = am;
        personManager = pm;
    }

    public void register(String sid, String aid) throws AppException {
        Person p = personManager.findById(sid);
        if (!(p instanceof Student)) {
            throw new AppException("Invalid student");
        }

        Activity a = activityManager.findById(aid);
        if (a == null) {
            throw new AppException("Invalid activity");
        }

        if (isRegistered(sid, aid)) {
            throw new DuplicateException("Already registered");
        }

        a.enroll();
        Registration r = new Registration("REG-" + sid + "-" + aid, sid, aid);
        head = new RegNode(r, head);
    }

    public void cancel(String sid, String aid) throws AppException {
        RegNode prev = null;
        RegNode cur = head;

        while (cur != null) {
            if (cur.data.getStudentId().equals(sid) && cur.data.getActivityId().equals(aid)) {
                Activity a = activityManager.findById(aid);
                if (a != null) {
                    a.unenroll();
                }

                if (prev == null) {
                    head = cur.next;
                } else {
                    prev.next = cur.next;
                }
                return;
            }
            prev = cur;
            cur = cur.next;
        }

        throw new AppException("Registration not found");
    }

    private boolean isRegistered(String sid, String aid) {
        RegNode cur = head;
        while (cur != null) {
            if (cur.data.getStudentId().equals(sid) && cur.data.getActivityId().equals(aid)) {
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    public RegistrationCursor cursor() {
        RegCursorImpl cursor = new RegCursorImpl();
        RegNode cur = head;
        while (cur != null) {
            cursor.add(cur.data);
            cur = cur.next;
        }
        return cursor;
    }
}

interface PersonCursor {
    boolean hasAny();

    boolean hasNext();

    Person next();
}

interface ActivityCursor {
    boolean hasAny();

    boolean hasNext();

    Activity next();
}

interface RegistrationCursor {
    boolean hasAny();

    boolean hasNext();

    Registration next();
}

class PersonCursorImpl implements PersonCursor {
    private PersonNode head;
    private PersonNode current;

    public void add(Person p) {
        head = new PersonNode(p, head);
        current = null;
    }

    public boolean hasAny() {
        return head != null;
    }

    public boolean hasNext() {
        if (current == null) {
            current = head;
        }
        return current != null;
    }

    public Person next() {
        Person p = current.data;
        current = current.next;
        return p;
    }
}

class ActivityCursorImpl implements ActivityCursor {
    private ActivityNode head;
    private ActivityNode current;

    public void add(Activity a) {
        head = new ActivityNode(a, head);
        current = null;
    }

    public boolean hasAny() {
        return head != null;
    }

    public boolean hasNext() {
        if (current == null) {
            current = head;
        }
        return current != null;
    }

    public Activity next() {
        Activity a = current.data;
        current = current.next;
        return a;
    }
}

class RegCursorImpl implements RegistrationCursor {
    private RegNode head;
    private RegNode current;

    public void add(Registration r) {
        head = new RegNode(r, head);
        current = null;
    }

    public boolean hasAny() {
        return head != null;
    }

    public boolean hasNext() {
        if (current == null) {
            current = head;
        }
        return current != null;
    }

    public Registration next() {
        Registration r = current.data;
        current = current.next;
        return r;
    }
}

class PersonNode {
    Person data;
    PersonNode next;

    PersonNode(Person data, PersonNode next) {
        this.data = data;
        this.next = next;
    }
}

class ActivityNode {
    Activity data;
    ActivityNode next;

    ActivityNode(Activity data, ActivityNode next) {
        this.data = data;
        this.next = next;
    }
}

class RegNode {
    Registration data;
    RegNode next;

    RegNode(Registration data, RegNode next) {
        this.data = data;
        this.next = next;
    }
}

class Registration {
    private final String id;
    private final String sid;
    private final String aid;

    public Registration(String id, String sid, String aid) {
        this.id = id;
        this.sid = sid;
        this.aid = aid;
    }

    public String getStudentId() {
        return sid;
    }

    public String getActivityId() {
        return aid;
    }

    public String display() {
        return id + " | student=" + sid + " | activity=" + aid;
    }
}
