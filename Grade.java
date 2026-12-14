public class Grade {
    private int id;
    private Student student;
    private String subject;
    private double score;

    public Grade(int id, Student student, String subject, double score) {
        this.id = id;
        this.student = student;
        this.subject = subject;
        this.score = score;
    }

    public int getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public String getStudentName() {
        return student.getName();
    }

    public String getSubject() {
        return subject;
    }

    public double getScore() {
        return score;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setScore(double score) {
        this.score = score;
    }
}