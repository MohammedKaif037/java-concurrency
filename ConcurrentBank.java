import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

class BankAccount {

    private static final AtomicInteger idCounter = new AtomicInteger(1);

    private final int accountNumber;
    private long balance;
    final ReentrantLock lock = new ReentrantLock();

    public BankAccount(long initialBalance) {
        this.accountNumber = idCounter.getAndIncrement();
        this.balance = initialBalance;
    }

    public void deposit(long amount) {
        lock.lock();
        try {
            balance += amount;
        } finally {
            lock.unlock();
        }
    }

    public boolean withdraw(long amount) {
        lock.lock();
        try {
            if (balance < amount) {
                return false;
            }
            balance -= amount;
            return true;
        } finally {
            lock.unlock();
        }
    }

    public long getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    @Override
    public String toString() {
        return "Account#" + accountNumber + " balance=" + getBalance();
    }
}

class ConcurrentBank {

    private final ConcurrentHashMap<Integer, BankAccount> accounts = new ConcurrentHashMap<>();

    public BankAccount createAccount(long initialBalance) {
        BankAccount account = new BankAccount(initialBalance);
        accounts.put(account.getAccountNumber(), account);
        return account;
    }

    public boolean transfer(BankAccount from, BankAccount to, long amount) {
        // lock ordering by account number to avoid deadlock
        BankAccount first = from.getAccountNumber() < to.getAccountNumber() ? from : to;
        BankAccount second = from.getAccountNumber() < to.getAccountNumber() ? to : from;

        first.lock.lock();
        try {
            second.lock.lock();
            try {
                if (from.getBalance() < amount) {
                    System.out.println("Transfer failed: not enough funds in account #" + from.getAccountNumber());
                    return false;
                }
                from.withdraw(amount);
                to.deposit(amount);
                System.out.println(Thread.currentThread().getName()
                        + " transferred " + amount
                        + " from account #" + from.getAccountNumber()
                        + " to account #" + to.getAccountNumber());
                return true;
            } finally {
                second.lock.unlock();
            }
        } finally {
            first.lock.unlock();
        }
    }

    public long getTotalBalance() {
        long total = 0;
        for (BankAccount account : accounts.values()) {
            total += account.getBalance();
        }
        return total;
    }

    public Collection<BankAccount> getAccounts() {
        return accounts.values();
    }
}

class ConcurrentBankExample {
    public static void main(String[] args) {
        ConcurrentBank bank = new ConcurrentBank();

        BankAccount account1 = bank.createAccount(1000);
        BankAccount account2 = bank.createAccount(500);

        Thread transferThread1 = new Thread(() -> bank.transfer(account1, account2, 200));
        Thread transferThread2 = new Thread(() -> bank.transfer(account2, account1, 100));

        transferThread1.start();
        transferThread2.start();

        try {
            transferThread1.join();
            transferThread2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Total balance: " + bank.getTotalBalance());
    }
}