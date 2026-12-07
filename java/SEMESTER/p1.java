import java.io.*;
import java.util.Scanner;

class Main{
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter name:");
        String name=sc.nextLine();

        System.out.println("Enter roll number:");
        int rollno=sc.nextInt();

        System.out.println("Enter mark 1:");
        int m1=sc.nextInt();

        System.out.println("Enter mark 2:");
        int m2=sc.nextInt();

        System.out.println("Enter mark 3:");
        int m3=sc.nextInt();

        System.out.println("name:"+name);
        System.out.println("roll number:"+rollno);
        int total=m1+m2+m3;
        System.out.println("total:"+total);
        float avg=total/3.0f;
        System.out.printf("average: %.2f",avg);

        sc.close();
    }
}