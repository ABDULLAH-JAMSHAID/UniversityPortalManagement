package UniversityPortal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Teacher {

    private Connection connection;

    private Scanner sc;

    Teacher(Connection connection, Scanner sc){

        this.connection=connection;

        this.sc=sc;

    }

    public int checkTeacher(String username, String password){

        String query="select t_id from teachers where username=? AND password=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setString(1,username);
            preparedStatement.setString(2,password);

            ResultSet rs=preparedStatement.executeQuery();

            if (rs.next()){
                int teacherId=rs.getInt("t_id");

                Session.CurrentTeacherId=teacherId;

                return teacherId;
            }
            else {
                System.out.println("Incorrect Username And Password");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }

    public void registerAsTeacher(){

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


        String query="INSERT INTO teachers (username,name,email,phone_no,password) VALUES (?,?,?,?,?)";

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
                    loginAsTeacher();
                }
                else return;
            }
            else System.out.println("Registration Failed..Please try Again");
        } catch (SQLException e){
            System.out.println(e.getMessage());
        }


    }

    public void loginAsTeacher(){

        System.out.println("Enter Username");

        String username=sc.nextLine();

        System.out.println("Enter Password");

        String password=sc.nextLine();

        if (checkTeacher(username,password)==0){
            return;
        }
        int teacherId=Session.CurrentTeacherId;

        while (true){

            System.out.println("1: View All Courses");
            System.out.println("2: Pick Your Course");
            System.out.println("3: View My Picked Courses");
            System.out.println("4: Unselect Course");
            System.out.println("5: View Students In My Section");
            System.out.println("6: View Your Profile");
            System.out.println("7: Update Your Profile");
            System.out.println("8: Exit");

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
                    viewAllCourses();
                    break;
                case 2:
                    pickYourCourse(teacherId);
                    break;
                case 3:
                    viewMyPickedCourses(teacherId);
                    break;
                case 4:
                    unselectCourse(teacherId);
                    break;
                case 5:
                    viewStudentsInMySection(teacherId);
                    break;
                case 6:
                    viewProfile(teacherId);
                    break;
                case 7:
                    updateYourProfile(teacherId);
                    break;
                case 8:
                    return;
                default:
                    System.out.println("Enter Valid Choice");
                    break;
            }

        }

    }

    public void viewAllCourses(){

        String query="SELECT * from courses";


        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+--------+-------------------------+-----------+");
            System.out.println("|   ID   |     Course Name         |  Section  |");
            System.out.println("+--------+-------------------------+-----------+");

            while(rs.next()){

                int c_id=rs.getInt("c_id");

                String name=rs.getString("name");

                String section=rs.getString("section");

                System.out.printf("| %-6s | %-23s | %-9s |",c_id,name,section);
                System.out.println();
                System.out.println("+--------+-------------------------+-----------+");


            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void pickYourCourse(int teacherId){

        viewAllCourses();

        int courseId;

        while (true){

            System.out.println("Enter Course Id Which You Want To Pick");

            try{
                courseId=sc.nextInt();
                sc.nextLine();
                break;
            } catch (Exception e) {
                System.out.println("Enter Valid Choice");
                sc.nextLine();
                continue;
            }

        }

        String query="INSERT INTO teacher_course (t_id,c_id) VALUES (?,?)";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,teacherId);
            preparedStatement.setInt(2,courseId);

            int rows= preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Course Picked Successfully");
            }
            else {
                System.out.println("Failed To Pick Course");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewMyPickedCourses(int teacherId){

        boolean flag=false;

        String query= """
                select\s
                courses.c_id AS course_id,\s
                courses.name AS course_name 
                from courses\s
                LEFT JOIN teacher_course ON courses.c_id=teacher_course.c_id\s
                WHERE teacher_course.t_id=?\s""";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,teacherId);

            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+---------+-------------------------+");
            System.out.println("|    ID   |      Course Name        |");
            System.out.println("+---------+-------------------------+");

            while (rs.next()){

                flag=true;

                int course_id=rs.getInt("course_id");

                String name=rs.getString("course_name");

                System.out.printf("| %-7s | %-23s |",course_id,name);
                System.out.println();
                System.out.println("+---------+-------------------------+");

            }
            if (!flag){
                System.out.println("Currently Not Picked Any Course");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void unselectCourse(int teacherId){

        viewMyPickedCourses(teacherId);

        System.out.println("Enter Course ID You Want TO Unselect");

        int courseId=sc.nextInt();
        sc.nextLine();

        String query="DELETE FROM teacher_course WHERE t_id =? AND c_Id=? ";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,teacherId);
            preparedStatement.setInt(2,courseId);

            int rows=preparedStatement.executeUpdate();

            if (rows>0){
                System.out.println("Unselected Successfully");
            }
            else {
                System.out.println("Fail to Unselect");
            }


        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewStudentsInMySection(int teacherId){

        String query= """
                SELECT\s
                students.s_id AS student_id,
                students.name AS student_name
                FROM\s
                students
                JOIN\s
                teacher_course ON students.e_id = teacher_course.e_id
                WHERE\s
                teacher_course.t_id = ?;""";

        try {
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,teacherId);

            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+---------+------------------------+");
            System.out.println("|   ID    |          Name          |");
            System.out.println("+---------+------------------------+");

            while (rs.next()){

                int student_id=rs.getInt("student_id");

                String student_name=rs.getString("student_name");

                System.out.printf("| %-7s | %-22s |",student_id,student_name);
                System.out.println();
                System.out.println("+---------+------------------------+");

            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void updateYourProfile(int teacherId){

        viewProfile(teacherId);

        while (true){

            System.out.println("1: Update Name  --  2: Update Email  -- 3: Update Phone Number -- 4: Exit ");

            System.out.println("Enter Choice");

            int choice=sc.nextInt();
            sc.nextLine();

            switch (choice){

                case 1:
                    updateName(teacherId);
                    break;
                case 2:
                    updateEmail(teacherId);
                    break;
                case 3:
                    updatePhoneNumber(teacherId);
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Enter Valid Choice");
                    break;
            }
        }
    }

    public void viewProfile(int teacherId){

        String query= """
                SELECT\s
                teachers.t_id AS teacher_id,
                teachers.name AS teacher_name,
                teachers.email AS teacher_email,
                teachers.phone_no AS teacher_phone,
                courses.name AS course_name
                FROM\s
                teachers
                JOIN\s
                teacher_course ON teachers.t_id = teacher_course.t_id
                JOIN\s
                courses ON teacher_course.c_id = courses.c_id
                WHERE\s
                teachers.t_id = ? ;
                """;


        try {
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setInt(1,teacherId);

            ResultSet rs=preparedStatement.executeQuery();

            System.out.println("+----------+--------------------+-------------------+----------------+--------------------+");
            System.out.println("|    ID    |        Name        |       Email       |      Phone     |     Course Name    |");
            System.out.println("+----------+--------------------+-------------------+----------------+--------------------+");

            while (rs.next()){

                int teacher_id=rs.getInt("teacher_id");

                String teacher_name=rs.getString("teacher_name");

                String teacher_email=rs.getString("teacher_email");

                String teacher_phone=rs.getString("teacher_phone");

                String course_name=rs.getString("course_name");

                System.out.printf("| %-8s | %-18s | %-17s | %-14s | %-18s |",teacher_id,teacher_name,teacher_email,teacher_phone,course_name);
                System.out.println();
                System.out.println("+----------+--------------------+-------------------+----------------+--------------------+");

            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void updateName(int teacherId){

        System.out.println("Enter New Name");

        String teacherName=sc.nextLine();

        String query="UPDATE teachers SET name=? where t_id=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setString(1,teacherName);

            preparedStatement.setInt(2,teacherId);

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

    public void updateEmail(int teacherId){

        System.out.println("Enter New Email");

        String teacherEmail=sc.nextLine();

        String query="UPDATE teachers SET email=? where t_id=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setString(1,teacherEmail);

            preparedStatement.setInt(2,teacherId);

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

    public void updatePhoneNumber(int teacherId){

        System.out.println("Enter New Phone Number");

        String teacherPhoneNo=sc.nextLine();

        String query="UPDATE teachers SET phone_no=? where t_id=?";

        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);

            preparedStatement.setString(1,teacherPhoneNo);

            preparedStatement.setInt(2,teacherId);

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
