import java.io.*;

class P5{
    public static void main(String[] args) {
        FileInputStream fs=null;
        FileOutputStream fo=null;

        try{
            fs=new FileInputStream("source.txt");
            fo=new FileOutputStream("target.txt");
            int temp;
            while((temp=fs.read())!=-1){
                fo.write((byte) temp);
            }
            System.out.println("file copied");
        }
        finally{
            int te;
            while((te=fo.read())!=-1){
                System.out.println(te);
            }
        }

    }
}