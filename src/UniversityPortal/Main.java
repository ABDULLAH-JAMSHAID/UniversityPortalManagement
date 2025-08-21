package UniversityPortal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

public class Main{

    private static final String USERNAME="root";
    private static final String PASSWORD="Chillgoza@90";
    private static final String URL="jdbc:mysql://localhost:3306/universityportal";

    public static void main(String[] args) {

        // ===================================LOADING DRIVERS===============================

        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        try{
            Connection connection= DriverManager.getConnection(URL,USERNAME,PASSWORD);
            Scanner sc=new Scanner(System.in);
            Teacher teacher=new Teacher(connection,sc);
            Student student=new Student(connection,sc,teacher);
            AdminControl adminControl=new AdminControl(connection,sc,teacher,student);

            while(true){

                System.out.println("1: ADMIN");
                System.out.println("2: REGISTER");
                System.out.println("3: LOGIN");
                System.out.println("4: Exit");

                System.out.println("Enter Choice ");

                int choice;

                try
                {
                    choice=sc.nextInt();
                    sc.nextLine();
                } catch (Exception e) {
                    System.out.println("Invalid Input Please Enter Valid Choice");
                    sc.nextLine();
                    continue;
                }

                switch (choice){

                    case 1 :
                        adminControl.adminLogin();
                        break;
                    case 2 :
                        adminControl.registerMenu(choice);
                        break;
                    case  3 :
                        adminControl.loginMenu(choice);
                        break;
                    case 4:
                        return;
                    default:
                        System.out.println("Please Enter Valid Choice");
                        break;
                }



            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}