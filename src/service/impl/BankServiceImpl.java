package service.impl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import exceptions.AccountNotFoundException;
import exceptions.InsufficientFundsException;
import exceptions.ValidationException;
import repository.AccountRepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.BankService;
import utility.Validation;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {

    AccountRepository accountRepository=new AccountRepository();
    TransactionRepository transactionRepository=new TransactionRepository();
    CustomerRepository customerRepository=new CustomerRepository();

    Validation<String> validateName= name->{
        if (name==null || name.isBlank()) throw new ValidationException("Name is required");
    };

    Validation<String> validateEmail= email->{
        if (email==null || !email.contains("@")) throw new ValidationException("Valid email is required");
    };

    Validation<String> validateType= type->{
        if (type==null || !(type.equalsIgnoreCase("SAVINGS") || type.equalsIgnoreCase("CURRENT")))
            throw new ValidationException("Enter valid Email - SAVINGS or CURRENT");
    };

    Validation<Double> validateAmount= amount->{
        if (amount==null ||  amount<1)
            throw new ValidationException("Enter Valid amount");
    };


    @Override
    public String openAccount(String name, String email, String accountType) {

        validateName.validate(name);
        validateEmail.validate(email);
        validateType.validate(accountType);
        String custId= UUID.randomUUID().toString();
        String acctNum = getAcctNum();
        Account account=new Account(acctNum,custId, (double) 0,accountType);
        Customer customer=new Customer(custId,name,email);
        customerRepository.save(customer);
        accountRepository.save(account);
        return acctNum;
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll().stream().sorted(Comparator.comparing(Account::getAccountNumber)).collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {

        validateAmount.validate(amount);
       Account account= accountRepository.findByNumber(accountNumber).orElseThrow(()->new AccountNotFoundException("Account not found"));
       account.setBalance(account.getBalance()+amount);
        Transaction transaction=new Transaction(UUID.randomUUID().toString(), Type.DEPOSIT,account.getAccountNumber(),amount, LocalDateTime.now(),note);
        transactionRepository.add(transaction);
    }

    @Override
    public void withdraw(String accountNumber, Double amount, String note) {

        validateAmount.validate(amount);
        Account account= accountRepository.findByNumber(accountNumber).orElseThrow(()->new AccountNotFoundException("Account not found"));
        if(account.getBalance().compareTo(amount)<0) throw new InsufficientFundsException("Insufficient Balance");
        account.setBalance(account.getBalance()-amount);
        Transaction transaction=new Transaction(UUID.randomUUID().toString(), Type.WITHDRAW,account.getAccountNumber(),amount, LocalDateTime.now(),note);
        transactionRepository.add(transaction);
    }

    @Override
    public void tranfer(String fromAcc, String toAcc, Double amount, String note) {

        validateAmount.validate(amount);
        if(fromAcc.equals(toAcc)) throw new ValidationException("Cannot transfer fund to the same account");
        Account from= accountRepository.findByNumber(fromAcc).orElseThrow(()->new AccountNotFoundException("Account not found"));
        Account to= accountRepository.findByNumber(toAcc).orElseThrow(()->new AccountNotFoundException("Account not found"));
        if(from.getBalance().compareTo(amount)<0) throw new InsufficientFundsException("Insufficient Balance");
        from.setBalance(from.getBalance()-amount);
        to.setBalance(to.getBalance()+amount);
        transactionRepository.add(new Transaction(UUID.randomUUID().toString(), Type.TRANSFER_OUT,from.getAccountNumber(),amount, LocalDateTime.now(),note));
        transactionRepository.add(new Transaction(UUID.randomUUID().toString(), Type.TRANSFER_IN,to.getAccountNumber(),amount, LocalDateTime.now(),note));

    }

    @Override
    public List<Transaction> getStatement(String account) {
        return transactionRepository.findByAccount(account).stream().sorted(Comparator.comparing(Transaction::getTimestamp)).collect(Collectors.toList());
    }

    @Override
    public List<Account> searchAccountByCustomerName(String name) {
        validateName.validate(name);
        String lowerName=(name==null)?"":name.toLowerCase();

        return  customerRepository.findAll().stream()
                .filter(c->c.getName().toLowerCase().contains(lowerName))
                .flatMap(c->accountRepository.findByCustomerId(c.getId()).stream()).sorted(Comparator.comparing(Account::getAccountNumber)).collect(Collectors.toList());
    }

    private String getAcctNum() {
        int size=accountRepository.findAll().size()+1;
        return String.format("AC%06d",size);
    }
}
