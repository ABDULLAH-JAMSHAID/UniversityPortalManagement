package UniversityPortal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AdminControl {

    private Connection connection;

    private Scanner sc;

    private Teacher teacher;

    private Student student;

    public AdminControl(Connection connection,Scanner sc,Teacher teacher,Student student){

        this.connection=connection;

        this.sc=sc;

        this.teacher=teacher;

        this.student=student;

    }

    public void registerMenu(int choice){

        while (true){
            System.out.println("1 : Register AS Teacher");
            System.out.println("2 : Register AS Student");
            System.out.println("3 : Exit");

            System.out.println("Enter Your Choice");

            try{
                choice=sc.nextInt();
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("Enter Valid Choice");
                sc.nextLine();
                continue;
            }

            switch (choice){

                case 1:
                    teacher.registerAsTeacher();
                    break;
                case 2:
                    student.registerAsStudent();
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Enter Valid Choice");
                    break;

            }
        }
    }

    public void loginMenu(int choice){

        while (true){
            System.out.println("1 : Login AS Teacher");
            System.out.println("2 : Login AS Student");
            System.out.println("3 : Exit");

            System.out.println("Enter Your Choice");

            try{
                choice=sc.nextInt();
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("Enter Valid Choice");
                sc.nextLine();
                continue;
            }

            switch (choice){

                case 1:
                    teacher.loginAsTeacher();
                    break;
                case 2:
                    student.loginAsStudent();
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Enter Valid Choice");
                    break;
            }
        }
    }

    public boolean checkAdmin(String adminUsername,String adminPassword){

        String query="select * from admin where username=? AND password=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setString(1,adminUsername);

            preparedStatement.setString(2,adminPassword);

            ResultSet rs=preparedStatement.executeQuery();

            if (rs.next()){
                return true;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        System.out.println("Incorrect Username And Password");
        return false;

    }

    public void adminLogin(){

        System.out.println("Enter Username");

        String adminUsername=sc.nextLine();

        System.out.println("Enter Password");

        String adminPassword=sc.nextLine();

        if (!checkAdmin(adminUsername,adminPassword)){
            return;
        }

        while(true){

            System.out.println("1:  View All University Students");
            System.out.println("2:  View Students Section-Wise");
            System.out.println("3:  View All Courses");
            System.out.println("4:  View All Teachers");
            System.out.println("5:  View All Enrollments");
            System.out.println("6:  Delete Student");
            System.out.println("7:  Delete Course");
            System.out.println("8:  Delete Teacher");
            System.out.println("9:  Change Student Course");
            System.out.println("10: Delete Enrollment");
            System.out.println("11: Exit");

            System.out.println("Enter Choice");

            int choice=sc.nextInt();
            sc.nextLine();

            switch (choice){

                case 1:
                    viewAllStudents();
                    break;
                case 2:
                    viewStudentsSectionWise();
                    break;
                case 3:
                    teacher.viewAllCourses();
                    break;
                case 4:
                    viewAllTeachers();
                    break;
                case 5:
                    viewAllEnrollments();
                    break;
                case 6:
                    deleteStudent();
                    break;
                case 7:
                    deleteCourse();
                    break;
                case 8:
                    deleteTeacher();
                    break;
                case 9:
                    changeStudentCourse();
                    break;
                case 10:
                    deleteEnrollment();
                    break;
                case 11:
                    return;
                default:
                    System.out.println("Please Enter Valid Choice");
                    break;
            }
        }
    }

    public void viewAllStudents(){

        String query="SELECT \n" +
                "students.s_id AS student_id,\n" +
                "students.name AS student_name,\n" +
                "courses.name AS course_name\n" +
                "FROM \n" +
                "students\n" +
                "LEFT JOIN \n" +
                "teacher_course ON students.e_id = teacher_course.e_id\n" +
                "LEFT JOIN \n" +
                "courses ON teacher_course.c_id = courses.c_id;\n";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+---------+----------------------+----------------------+");
            System.out.println("|   Id    |         Name         |        Course        |");
            System.out.println("+---------+----------------------+----------------------+");

            while (rs.next()){

                int studentId=rs.getInt("student_id");

                String studentName=rs.getString("student_name");

                String course_name=rs.getString("course_name");

                System.out.printf("| %-7s | %-20s | %-20s |",studentId,studentName,course_name);
                System.out.println();
                System.out.println("+---------+----------------------+----------------------+");


            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public void viewStudentsSectionWise(){

        teacher.viewAllCourses();

        System.out.println("Enter Id In Which You Want To View Students");

        int courseId=sc.nextInt();

        String query="SELECT \n" +
                "students.s_id AS student_id,\n" +
                "students.name AS student_name,\n" +
                "courses.name AS course_name,\n" +
                "courses.section AS section_name \n" +
                "FROM \n" +
                "students\n" +
                "JOIN \n" +
                " teacher_course ON students.e_id = teacher_course.e_id\n" +
                "JOIN \n" +
                "courses ON teacher_course.c_id = courses.c_id\n" +
                "WHERE \n" +
                "courses.c_id = ?;\n";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setInt(1,courseId);

            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+---------+----------------------+----------------------+----------------------+");
            System.out.println("|   Id    |         Name         |        Course        |       Section        |");
            System.out.println("+---------+----------------------+----------------------+----------------------+");

            while (rs.next()){

                int studentId=rs.getInt("student_id");

                String studentName=rs.getString("student_name");

                String courseName=rs.getString("course_name");

                String sectionName=rs.getString("section_name");

                System.out.printf("| %-7s | %-20s | %-20s | %-20s |",studentId,studentName,courseName,sectionName);
                System.out.println();
                System.out.println("+---------+----------------------+----------------------+----------------------+");



            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewAllTeachers(){

        String query="select t_id ,name,email from teachers ";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+---------+----------------------+----------------------+");
            System.out.println("|    Id   |          Name        |         Email        |");
            System.out.println("+---------+----------------------+----------------------+");

            while (rs.next()){

                int teacherId=rs.getInt("t_id");

                String teacherName=rs.getString("name");

                String teacherEmail=rs.getString("email");

                System.out.printf("| %-7s | %-20s | %-19s |",teacherId,teacherName,teacherEmail);
                System.out.println();
                System.out.println("+---------+----------------------+----------------------+");
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }

    }

    public void deleteStudent(){

        viewAllStudents();

        System.out.println("Enter Student ID You Want TO Delete");

        int studentId=sc.nextInt();
        sc.nextLine();

        String query="DELETE FROM students where s_id=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,studentId);

           int rows=preparedStatement.executeUpdate();

           if (rows>0){
               System.out.println("Student Deleted Successfully");
           }else System.out.println("Failed To Delete Student");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void deleteCourse(){

        teacher.viewAllCourses();

        System.out.println("Enter Course ID You Want TO Delete");

        int courseId=sc.nextInt();
        sc.nextLine();

        if (check(courseId)){
            System.out.println("Students Already Enrolled In that Course");
            System.out.println("Do you want To Delete that Course --> Y/N");

            String choice=sc.nextLine();

            if (choice.equalsIgnoreCase("N")){
                return;
            }
        }

        String query="DELETE FROM courses where c_id=?";

        String query2="UPDATE students\n" +
                "SET course_selected = 0, e_id = NULL\n" +
                "WHERE e_id IN (\n" +
                "SELECT e_id FROM teacher_course WHERE c_id = ?)";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,courseId);

            PreparedStatement preparedStatement1=connection.prepareStatement(query2);
            preparedStatement1.setInt(1,courseId);
            preparedStatement1.executeUpdate();

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Course Deleted Successfully");
            }else System.out.println("Failed To Delete Course");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public boolean check(int courseId){

        String query="SELECT * \n" +
                "FROM students \n" +
                "WHERE e_id IN (\n" +
                "SELECT e_id \n" +
                "FROM teacher_course \n" +
                "WHERE c_id = ?\n" +
                ");";

        try{

            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setInt(1,courseId);

            ResultSet rs=preparedStatement.executeQuery();

            if (rs.next()){
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return  false;
    }
    public void deleteTeacher(){

        viewAllTeachers();

        System.out.println("Enter Teacher ID You Want TO Delete");

        int teacherId=sc.nextInt();
        sc.nextLine();

        String query="DELETE FROM teachers where t_id=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,teacherId);

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Teacher Deleted Successfully");
            }else System.out.println("Failed To Delete Teacher");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public void changeStudentCourse(){

        viewAllStudents();

        System.out.println("Enter Student Id Where You Want To Change Course");

        int studentId=sc.nextInt();
        sc.nextLine();

        student.viewTeacherAndCourse(studentId);

        System.out.println("Enter Id Of Course ");

        int courseId=sc.nextInt();

        String query="update students set e_id =? WHERE s_id =?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setInt(1,courseId);
            preparedStatement.setInt(2,studentId);

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Course Updated Successfully");
            }
            else System.out.println("Failed To Update Course");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewAllEnrollments(){

        String query="""
                SELECT\s
                students.s_id AS student_id,\s
                students.name AS student_name, \s
                teachers.name AS teacher_name, \s
                courses.name AS course_name \s
                FROM\s
                students
                JOIN\s
                teacher_course ON students.e_id = teacher_course.e_id
                JOIN\s
                teachers ON teacher_course.t_id = teachers.t_id
                JOIN\s
                courses ON teacher_course.c_id = courses.c_id;""";

        try{

            PreparedStatement preparedStatement=connection.prepareStatement(query);

            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+-------+-------------------+--------------------+------------------+");
            System.out.println("|  Id   |       Name        |      Teacher       |       Course     |");
            System.out.println("+-------+-------------------+--------------------+------------------+");

            while (rs.next()){

                int studentId=rs.getInt("student_id");

                String studentName=rs.getString("student_name");

                String teacherName=rs.getString("teacher_name");

                String course_name=rs.getString("course_name");

                System.out.printf("| %-5s | %-17s | %-18s | %-16s |",studentId,studentName,teacherName,course_name);
                System.out.println();
                System.out.println("+-------+-------------------+--------------------+------------------+");


            }



        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void deleteEnrollment(){

        viewAllEnrollments();

        System.out.println("Enter Id Which You Want To Delete");

        int id=sc.nextInt();
        sc.nextLine();

        String query="delete from students where s_id =?";

        try{

            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setInt(1,id);

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Enrollment Deleted Successfully");
            }
            else System.out.println("Failed To Delete Enrollment");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }
}
