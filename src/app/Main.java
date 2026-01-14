package app;

import service.BankService;
import service.impl.BankServiceImpl;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner=new Scanner(System.in);
        BankService bankService =new BankServiceImpl();
        System.out.println("Welcome To Console Bank");
        boolean running=true;

        while(running){
            System.out.println("""
                1) Open Account
                2) Deposit
                3) Withdraw
                4) Transfer
                5) Account Statement
                6) List Accounts
                7) Search Accounts by Customer Name
                0) Exit
            """);
            System.out.print("Choose : ");
            String choice=scanner.nextLine().trim();
            System.out.println("Choice : "+choice);

            switch (choice){
                case "1" -> openAccount(scanner,bankService);
                case "2" -> deposit(scanner,bankService);
                case "3" -> withdraw(scanner,bankService);
                case "4" -> transfer(scanner,bankService);
                case "5" -> statement(scanner,bankService);
                case "6" -> listAccounts(scanner,bankService);
                case "7" -> searchAccounts(scanner,bankService);
                case "0"-> running=false;
            }
        }
    }

    private static void openAccount(Scanner scanner,BankService bankService) {

        System.out.println("Customer name: ");
        String name=scanner.nextLine().trim();
        System.out.println("Customer email: ");
        String email=scanner.nextLine().trim();
        System.out.println("Account Type (SAVINGS/CURRENT): ");
        String type=scanner.nextLine().trim();
        System.out.println("Initial deposit (optional, blank for 0): ");
        String strAmount=scanner.nextLine().trim();
        if (strAmount.isBlank()) strAmount = "0";
        Double initial=Double.valueOf(strAmount);
        String accountNumber=bankService.openAccount(name,email,type);
        if(initial>0)
            bankService.deposit(accountNumber, initial, "Initial Deposit");
        System.out.println("Account Opened : "+accountNumber);
    }

    private static void deposit(Scanner scanner,BankService bankService) {

        System.out.println("Account number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Amount: ");
        String strAmount=scanner.nextLine().trim();
        if (strAmount.isBlank()) strAmount = "0";
        Double amount=Double.valueOf(strAmount);
        bankService.deposit(accountNumber, amount, "Deposit");
        System.out.println("Deposited");
    }

    private static void withdraw(Scanner scanner,BankService bankService) {

        System.out.println("Account number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Amount: ");
        String strAmount=scanner.nextLine().trim();
        if (strAmount.isBlank()) strAmount = "0";
        Double amount=Double.valueOf(strAmount);
        bankService.withdraw(accountNumber, amount, "Withdraw");
        System.out.println("Withdrawn");
    }

    private static void transfer(Scanner scanner,BankService bankService) {

        System.out.println("From Account : ");
        String fromAcc = scanner.nextLine().trim();
        System.out.println("To Account : ");
        String toAcc = scanner.nextLine().trim();
        System.out.println("Amount : ");
        String strAmount=scanner.nextLine().trim();
        if (strAmount.isBlank()) strAmount = "0";
        Double amount=Double.valueOf(strAmount);
        bankService.tranfer(fromAcc,toAcc,amount,"Transfer");
        System.out.println("Amount Transferred");
    }

    private static void statement(Scanner scanner,BankService bankService) {

        System.out.println("Account Number : ");
        String account = scanner.nextLine().trim();
        bankService.getStatement(account).forEach(t-> System.out.println(t.getAccountNumber()+" | "+
                t.getType()+" | "+t.getAmount()+" | "+t.getTimestamp()+" | "+t.getNote()));
    }

    private static void listAccounts(Scanner scanner,BankService bankService) {
      bankService.listAccounts().forEach(a-> {
          System.out.println(a.getAccountNumber() + " | " +
               a.getAccountType() + " | " + a.getBalance());
      });
    }

    private static void searchAccounts(Scanner scanner,BankService bankService) {

        System.out.println("Customer name contains : ");
        String name = scanner.nextLine().trim();
        bankService.searchAccountByCustomerName(name).forEach(account ->
                System.out.println(account.getAccountNumber() + " | " + account.getAccountType() + " | " + account.getBalance()));
    }
}