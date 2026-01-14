package repository;

import domain.Account;

import java.util.*;
import java.util.stream.Collectors;

public class AccountRepository {

    private final Map<String, Account> accountsByNumber=new HashMap<>();

    public void save(Account account) {
        accountsByNumber.put(account.getAccountNumber(), account);
    }

    public List<Account> findAll() {
        return new ArrayList<>(accountsByNumber.values());
    }


    public Optional<Account> findByNumber(String accountNumber) {
       return Optional.ofNullable(accountsByNumber.get(accountNumber));
    }

    public List<Account> findByCustomerId(String id) {
//        List<Account> result=accountsByNumber.values().stream().filter(a->a.getCustomerId().contains(id)).collect(Collectors.toList());
        return accountsByNumber.values().stream().filter(a->a.getCustomerId().contains(id)).collect(Collectors.toList());
    }
}
