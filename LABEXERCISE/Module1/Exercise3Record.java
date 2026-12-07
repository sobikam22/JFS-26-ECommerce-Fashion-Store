public class Exercise3Record {

    public static void main(String[] args) {
        Student s1 = new Student(1, "Arun", 78);
        Student s2 = new Student(2, "Bhavana", 45);
        Student s3 = new Student(1, "Arun", 78);

        System.out.println(s1);
        System.out.println(s2);
        System.out.println("Name of s1 : " + s1.name());
        System.out.println("Mark of s1 : " + s1.mark());
        System.out.println("s1 equals s3 ? " + s1.equals(s3));
    }
}