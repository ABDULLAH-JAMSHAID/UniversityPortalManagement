package UniversityPortal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Student {

    private Connection connection;

    private Scanner sc;

    private Teacher teacher;

    Student(Connection connection, Scanner sc,Teacher teacher){

        this.connection=connection;

        this.sc=sc;

        this.teacher=teacher;

    }


    public int checkStudent(String username, String password){

        String query="select s_id from students where username=? AND password=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setString(1,username);
            preparedStatement.setString(2,password);

            ResultSet rs=preparedStatement.executeQuery();

            if (rs.next()){

                int studentId=rs.getInt("s_id");

                Session.CurrentStudentId=studentId;

                return studentId;
            }
            else {
                System.out.println("Incorrect Username And Password");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }

    public boolean checkIfAlreadyEnrolled(int studentId){

        String query="select course_selected from students where s_id=?";

        boolean flag=false;

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,studentId);

            ResultSet rs=preparedStatement.executeQuery();

            if(rs.next()){

                return rs.getBoolean("course_selected");

            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return flag;
    }

    public void registerAsStudent() {

        System.out.println("Enter Username");

        String username=sc.nextLine();

        System.out.println("Enter Full Name");

        String fullName=sc.nextLine();

        System.out.println("Enter Your Personal Email");

        String personalEmail=sc.nextLine();

        System.out.println("Enter Your PhoneNumber");

        String phoneNumber=sc.nextLine();

        System.out.println("Enter Password");

        String password=sc.nextLine();


        String query="INSERT INTO students (username,name,email,phone_no,password) VALUES (?,?,?,?,?)";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setString(1,username);
            preparedStatement.setString(2,fullName);
            preparedStatement.setString(3,personalEmail);
            preparedStatement.setString(4,phoneNumber);
            preparedStatement.setString(5,password);

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Registration Successfully");

                System.out.println("Do You Want TO Login Y/N");

                String choice=sc.nextLine();

                if (choice.equalsIgnoreCase("y")){
                    loginAsStudent();
                }
                else return;
            }
            else System.out.println("Registration Failed..Please try Again");
        } catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public void loginAsStudent(){


        System.out.println("Enter Username");

        String username=sc.nextLine();

        System.out.println("Enter Password");

        String password=sc.nextLine();

        if (checkStudent(username,password)==0){
            return;
        }
        int studentId=Session.CurrentStudentId;

        while (true){

            System.out.println("1: View All Courses");
            System.out.println("2: Pick Your Course");
            System.out.println("3: View Your Profile");
            System.out.println("4: Update Your Profile");
            System.out.println("5: Exit");

            System.out.println("Enter Your Choice");

            int choice;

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
                    teacher.viewAllCourses();
                    break;
                case 2:
                    pickYourCourse(studentId);
                    break;
                case 3:
                    viewProfile(studentId);
                    break;
                case 4:
                    updateYourProfile(studentId);
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Enter Valid Choice");
                    break;
            }

        }

    }

    public void pickYourCourse(int studentId){

        viewTeacherAndCourse(studentId);

        System.out.println("Enter Id In Which You Want To Enroll");

        int id=sc.nextInt();
        sc.nextLine();

        if (checkIfAlreadyEnrolled(studentId)){
            System.out.println("You Are Already Enrolled");
            return;
        }

        String query="UPDATE students SET e_id = ?, course_selected = ? WHERE s_id = ?;";

        try {
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,id);
            preparedStatement.setBoolean(2,true);
            preparedStatement.setInt(3,studentId);


            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Enrolled Successfully");
            }
            else System.out.println("Failed To Enroll");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public void viewTeacherAndCourse(int studentId){

        String query= """
                SELECT\s
                teacher_course.e_id AS teacher_course_id,
                teachers.name AS teacher_name,
                courses.name AS course_name,
                courses.section AS section_name \s
                FROM\s
                teacher_course
                LEFT JOIN\s
                teachers ON teacher_course.t_id = teachers.t_id
                LEFT JOIN\s
                courses ON teacher_course.c_id = courses.c_id;
                """;

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+----------+--------------------+-----------------------+-----------------------+");
            System.out.println("|    Id    |        Name        |        Course         |        Section        |");
            System.out.println("+----------+--------------------+-----------------------+-----------------------+");

            while (rs.next()){

                int teacher_course_id=rs.getInt("teacher_course_id");

                String teacher_name=rs.getString("teacher_name");

                String course_name=rs.getString("course_name");

                String section_name=rs.getString("section_name");

                System.out.printf("| %-8s | %-18s | %-21s | %-21s |",teacher_course_id,teacher_name,course_name,section_name);
                System.out.println();
                System.out.println("+----------+--------------------+-----------------------+-----------------------+");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewProfile(int studentId){

        String query= """
                SELECT\s
                students.s_id AS student_id,\s
                students.name AS student_name,
                students.email AS student_email,
                students.phone_no AS student_phone_no,\s
                teachers.name AS teacher_name, \s
                courses.name AS course_name \s
                FROM\s
                students
                LEFT JOIN\s
                teacher_course ON students.e_id = teacher_course.e_id
                LEFT JOIN\s
                teachers ON teacher_course.t_id = teachers.t_id
                LEFT JOIN\s
                courses ON teacher_course.c_id = courses.c_id WHERE s_id= ?;""";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,studentId);
            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+-------+-------------------+--------------------+----------------+--------------------+------------------+");
            System.out.println("|  Id   |       Name        |        Email       |      Phone     |       Teacher      |       Course     |");
            System.out.println("+-------+-------------------+--------------------+----------------+--------------------+------------------+");

            while (rs.next()){

                int student_id=rs.getInt("student_id");

                String student_name=rs.getString("student_name");

                String student_email=rs.getString("student_email");

                String student_phone_no=rs.getString("student_phone_no");

                String teacher_name=rs.getString("teacher_name");

                String course_name=rs.getString("course_name");

                System.out.printf("| %-5s | %-16s | %-18s | %-14s | %-18s | %-16s |",student_id,student_name,student_email,student_phone_no,teacher_name,course_name);
                System.out.println();
                System.out.println("+-------+-------------------+--------------------+----------------+--------------------+------------------+");
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public void updateYourProfile(int studentId){


        viewProfile(studentId);

        while (true){

            System.out.println("1: Update Name  --  2: Update Email  -- 3: Update Phone Number -- 4: Exit");

            System.out.println("Enter Choice");

            int choice=sc.nextInt();
            sc.nextLine();

            switch (choice){

                case 1:
                    updateName(studentId);
                    break;
                case 2:
                    updateEmail(studentId);
                    break;
                case 3:
                    updatePhoneNumber(studentId);
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Enter Valid Choice");
                    break;
            }
        }
    }

    public void updateName(int studentId){

        System.out.println("Enter New Name");

        String studentName=sc.nextLine();

        String query="UPDATE students SET name=? where s_id=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setString(1,studentName);

            preparedStatement.setInt(2,studentId);

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Name Updated Successfully");
            }
            else System.out.println("Failed To Update Name");
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public void updateEmail(int studentId){

        System.out.println("Enter New Email");

        String studentEmail=sc.nextLine();

        String query="UPDATE students SET email=? where s_id=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setString(1,studentEmail);

            preparedStatement.setInt(2,studentId);

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Email Updated Successfully");
            }
            else System.out.println("Failed To Update Email");
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public void updatePhoneNumber(int studentId){

        System.out.println("Enter New Phone Number");

        String studentPhoneNo=sc.nextLine();

        String query="UPDATE students SET phone_no=? where s_id=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setString(1,studentPhoneNo);

            preparedStatement.setInt(2,studentId);

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Phone Number Updated Successfully");
            }
            else System.out.println("Failed To Update Phone Number");
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

}
