class BankAccount{
    int accno;
    int balance;
    String name;

    BankAccount(int accno,int balance,String name){
        this.accno=accno;
        this.balance=balance;
        this.name=name;
    }

    void withdraw(int w){
        if(balance>w){
            balance=balance-w;
            System.out.println("withdrawl completed\nbalance: "+balance);
        }else{
            System.out.println("insufficient balance");
        }
    }

}


class P2{
    public static void main(String[] args) {
        
    }
}