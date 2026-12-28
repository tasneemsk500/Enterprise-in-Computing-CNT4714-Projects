/* Name: Tasneem Shahnewaz Khan
Course: CNT 4714 Fall 2026
Assignment title: 
Project 2 – Synchronized/Cooperating Threads – A Banking Simulation
Due Date: October 4, 2026
*/

//Bank interface specifies abstract methods to define the allowed behaviors on a bank account.
public interface TheBank {

	//add methods to interface as needed - only some examples shown here
	
	//deposit arguments: deposit amount, thread name making the deposit
	public abstract void deposit(int value, String accountNum, String name);
	
	//withdrawal arguments: withdrawal amount, thread name making the withdrawal
	public abstract void withdrawal(int value, String accountNum, String name);
	
	
	//transfer arguments: transfer amount, from account, to account, thread name making the transfer
	public abstract void transfer(int value, String fromAcct, String toAcct, String name, ABankAccount other);
	
	
	//flagged transactions are logged independently into a log file
	//flagged transactions arguments: transaction amount, thread name making the transaction, type of the thread making the transaction
	//use "D" for depositor thread thread type, and "W" for withdrawal thread type
	//public abstract void flagged_transaction (int value, String name, String trans_type, ...);
	public void flagged_transaction(int value, String transaction_thread, String transaction_type, int transactionNo);
	
	//internal banking audit - examines balance only
	public abstract void internalAudit(String accountNum1, String accountNum2, ABankAccount other);
	
	//external banking audit - Treasury Dept. - examines balance only
	public abstract void treasuryAudit(String accountNum1, String accountNum2, ABankAccount other);
	
}