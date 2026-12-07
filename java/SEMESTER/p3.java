interface Rentable{
    double calculateRent(int days);
}


class vehicle{
    int vno;
    String name;
    int rpd;

    vehicle(int vno,String name,int rpd){
        this.vno=vno;
        this.name=name;
        this.rpd=rpd;
    }

    void displayDetails(){
        System.out.println("Vehicle no: "+vno);
        System.out.println("Vehicle name: "+name);
        System.out.println("Rent per day: "+rpd);
    }
}

class Car extends vehicle implements Rentable{
    int sc;

    Car(int vno,String name,int rpd,int sc){
        super(vno, name, rpd);
        this.sc=sc;
    }

    public double calculateRent(int days){
        double rent = days*rpd;
        return rent+rent*0.1;
    }

    @Override 
    void displayDetails(){
        System.out.println("Vehicle no: "+vno);
        System.out.println("Vehicle name: "+name);
        System.out.println("Rent per day: "+rpd);
        System.out.println("seating capacity: "+sc);
    }

}

class Bike extends vehicle implements Rentable{
    int ec;

    Bike(int vno,String name,int rpd,int ec){
        super(vno, name, rpd);
        this.ec=ec; 
    }

    public double calculateRent(int days){
        double rent = days*rpd;
        return rent+rent*0.05;
    }

    @Override 
    void displayDetails(){
        System.out.println("Vehicle no: "+vno);
        System.out.println("Vehicle name: "+name);
        System.out.println("Rent per day: "+rpd);
        System.out.println("engine capacity: "+ec);
    }
    
}

class P3{
    public static void main(String[] args){
        Car c1=new Car(555,"ghsughsah",2000,5);
        Bike b1=new Bike(890,"sgnsj",1500,350);

        c1.displayDetails();
        System.out.println("Total Rent:"+c1.calculateRent(5));
        b1.displayDetails();
        System.out.println("Total Rent:"+b1.calculateRent(5));
    }
}