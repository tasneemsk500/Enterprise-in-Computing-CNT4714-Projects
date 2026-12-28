/* Name: Tasneem Shahnewaz Khan
Course: CNT 4714 Fall 2026
Assignment title: 
Project 2 – Synchronized/Cooperating Threads – A Banking Simulation
Due Date: October 4, 2026
*/

/* variables
 * 
 * 		private int balance = 0;
 * 		private static int transactionNum = 0;
 * 		
 * 		public void withdraw(..)
 * 		public void deposit(int val, String acct, String agent){
 * 
 * 		}
 * 		public int getBalance(){
 * 			return balance;
 * 		}
 * 		....
 */

import java.io.*;
import java.io.IOException;
//import java.util.*;
import java.text.SimpleDateFormat;
import java.util.Date;
//import java.util.concurrent.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.AtomicInteger;


public class ABankAccount implements TheBank{
	
	//Lock to control mutually exclusive access to the bank account
	private Lock accessLock = new ReentrantLock();
	
		
	//condition variables as needed
	private final Condition withdrawCondition = accessLock.newCondition();
	private final Condition transferCondition = accessLock.newCondition();
	
	//variables for the bank account
	private int balance = 0;
	//private static int transactionNum = 1;
	//static: shared by both accounts
	private static final AtomicInteger transactionNum = new AtomicInteger(1);
	private static int lastInternalAudit = 1;
	private static int lastTrasuryAudit = 1;
	//private static final Lock fileLock = new ReentrantLock(); // to lock the flagged transaction account in case different threads don't write together 
	private static final String outputFileName = "transactions.tsv";
	
	private static final int DEPOSIT_ALERT_LEVEL = 450;
	private static final int WITHDRAWAL_ALERT_LEVEL = 90;
	private static final int TRANSFER_ALERT_LEVEL = 500;
	
	
	
	//method used to log flagged transactions made against the bank account
	public void flagged_transaction(int value, String transaction_thread, String transaction_type, int transactionNo) 
	{
		//Lock while writing to the file
		//fileLock.lock();
		//set up the file writer object
		try (FileWriter transactionFile = new FileWriter(outputFileName, true);
			BufferedWriter bw = new BufferedWriter(transactionFile))
		{
			//determine the action based of D or W type of acc
		    String action = "";
		    if(transaction_type.equals("D"))
		    {
		    	action = "issued deposit of";
		    }
		    else if (transaction_type.equals("W"))
		    {
		        action = "issued withdrawal of";
		    }
		    else 
		    {
		    	action = "issued transfer of";
		    }
		            
		    //set up the date format
		    String timestamp = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss z").format(new Date());
		            
		    //write to file
		    bw.write("Agent " + transaction_thread + " " + action + ":\t" + String.format("%.2f", (double) value) + " at:\t" + timestamp + "\t Transaction Number : " + transactionNo);
		    //bw.write("Agent " + transaction_thread + " " + action + ":\t" + String.format("%.2f", value) + " at:\t" + timestamp + "\t Transaction Number : ");
		    bw.newLine();
		}
		catch (IOException | RuntimeException e) {
		    System.out.println("Error writing to flagged log: " + e);
		}
		//finally
		//{
			//release the lock
			//fileLock.unlock();
		//}
	} // end method flagged_transaction
	
	
	//method used to make a deposit into the bank account
	//public void deposit( int value, String dep, ... ) //deposit method
	public void deposit(int depositAmount, String sharedAcct, String agent) 
	{
		//get the lock on the account
		accessLock.lock();
		try 
		{
			//make the deposit into account
			balance += depositAmount;
			
			//store the transaction number to ensure all shared threads have access to the same info
			int transactionNo = transactionNum.getAndIncrement();
			//int transactionNo = transactionNum;
			
			//System.out.println("Deposit Agent " + agent + " deposits $" + depositAmount + " into account " + sharedAcct + "\t\t Balance is: $" + balance);
			System.out.println("Agent " + agent + " deposits $" + depositAmount + " into: " + sharedAcct + "\t\t\t\t(+)  " + sharedAcct + " balance is: $" + balance + "\t\t\t\t\t" + transactionNo + "\n");
			
			//handle transaction logging for flagged transaction
			if(depositAmount > DEPOSIT_ALERT_LEVEL)
			{
				System.out.println("\n*** Flagged Transaction *** Agent " + agent +" Made A Deposit In Excess of $" + String.format("%d.00", DEPOSIT_ALERT_LEVEL) + " USD - See Flagged Transaction Log.\n");
				
				//call the method
				flagged_transaction(depositAmount, agent, "D", transactionNo);
			}
			
			//increment the transaction
			//transactionNum.incrementAndGet();
			
			//signal all waiting threads that deposit has been made
			withdrawCondition.signalAll();
			transferCondition.signalAll();
			
		} // end try block
		catch(Exception e)
		{
			System.out.println("Exception thrown making a deposit of funds: " + e);
		    e.printStackTrace();
		} // end catch block
		finally
		{
			//unlock the bank account
			accessLock.unlock(); //release the lock for another thread to enter
		} //end finally block
	}// end method deposit
	
	
	
	//method used to make a withdrawal from the bank account
	//public void withdrawal(int value, String wit, ..)
	public void withdrawal(int withdrawalAmount, String sharedAcct, String agent) 
	{
		//get the lock on the account
			accessLock.lock();
			try 
			{
				//Block if insufficient funds
				while(withdrawalAmount > balance)
				{
					//display
					System.out.println("\t\t\tAgent " + agent + " attempts to withdraw $" + withdrawalAmount + " from " + sharedAcct + " (******) WITHDRAWAL BLOCKED - INSUFFICIENT FUNDS!!! Balance only $" + balance + "\n");
					
					//block it
					withdrawCondition.await();
				}
				
				//make the withdrawal from the account
				balance -= withdrawalAmount;
				
				//store the transaction number to ensure all shared threads have access to the same info
				int transactionNo = transactionNum.getAndIncrement();
				//int transactionNo = transactionNum;
				
				//System.out.println("Deposit Agent " + agent + " deposits $" + depositAmount + " into account " + sharedAcct + "\t\t Balance is: $" + balance);
				System.out.println("\t\t\tAgent " + agent + " withdraws $" + withdrawalAmount + " from " + sharedAcct + "\t(-)  " + sharedAcct + " balance is: $" + balance + "\t\t\t\t\t" + transactionNo + "\n");
				
				//handle transaction logging for flagged transaction
				if(withdrawalAmount > WITHDRAWAL_ALERT_LEVEL)
				{
					System.out.println("\n*** Flagged Transaction *** Agent " + agent +" Made A Withdrawal In Excess of $" + String.format("%d.00", WITHDRAWAL_ALERT_LEVEL) + " USD - See Flagged Transaction Log.\n");
					
					//call the method
					flagged_transaction(withdrawalAmount, agent, "W", transactionNo);
				}
				
				//increment the transaction
				//transactionNum.incrementAndGet();
				//transactionNum++;
				
				//signal all waiting threads that deposit has been made
				//withdrawCondition.signalAll();
				//transferCondition.signalAll();
				
			} // end try block
			catch(Exception e)
			{
				System.out.println("Exception thrown making a withdraw of funds: " + e);
			    e.printStackTrace();
			} // end catch block
			finally
			{
				//unlock the bank account
				accessLock.unlock(); //release the lock for another thread to enter
			} //end finally block
	}// end method withdraw

	
	
	//method used to make a transfer from account1 to account2
	public void transfer(int transferAmount, String fromAcct, String toAcct, String agent, ABankAccount toDestination) 
	{
		//Whose the from and Whose the To
		//We know this is the from and other is the to
		
		//try to get the 1st lock
		if(!this.accessLock.tryLock())
		{
			return; //if failed, try again later
		}
		try 
		{
			//try to get the 2nd lock
			if(!toDestination.accessLock.tryLock())
			{
				return; //if failed, try again later
			}
			
			//Once both locks achieved..
			try
			{
				//check if sufficient fund
				if(transferAmount > this.getBalance())
				{
					System.out.println("\tTRANSFER --> Agent " + agent + " attempts to transfer $" + transferAmount + " from " + fromAcct + " to " + toAcct + " (******) TRANSFER ABORTED - INSUFFICIENT FUNDS!!! Balance only $" + this.getBalance() + "\n");
					return;
				}
				
				//Do the calculation
				this.balance -= transferAmount;
				toDestination.balance += transferAmount;
				
				//store the transaction number to ensure all shared threads have access to the same info
				int transactionNo = transactionNum.getAndIncrement();
				//int transactionNo = transactionNum;
				
				//System.out.println("Deposit Agent " + agent + " deposits $" + depositAmount + " into account " + sharedAcct + "\t\t Balance is: $" + balance);
				System.out.println("\tTRANSFER --> Agent " + agent + " transferring $" + transferAmount + " from " + fromAcct + " to " + toAcct + " - -  " + fromAcct + " balance is now $" + this.getBalance() + "\t\t\t\t\t" + transactionNo);
				System.out.println("\tTRANSFER COMPLETE -->  Account " + toAcct + " balance is now $" + toDestination.getBalance() +"\n");
				
				//handle transaction logging for flagged transaction
				if(transferAmount > TRANSFER_ALERT_LEVEL)
				{
					System.out.println("\n*** Flagged Transaction *** Agent " + agent +" Made A Transfer In Excess of $" + String.format("%d.00", TRANSFER_ALERT_LEVEL) + " USD - See Flagged Transaction Log.\n");
					
					//call the method
					flagged_transaction(transferAmount, agent, "T", transactionNo);
				}
				
			} // end try block
			catch(Exception e)
			{
				System.out.println("Exception thrown making a transfer of funds: " + e);
				e.printStackTrace();
			} // end catch block
			finally
			{
				//unlock the bank account
				toDestination.accessLock.unlock(); //release the lock for another thread to enter
			} //end finally block
			
		} // end try block
		catch(Exception e)
		{
			System.out.println("Exception thrown making a transfer of funds: " + e);
		    e.printStackTrace();
		} // end catch block
		finally
		{
			//unlock the bank account
			this.accessLock.unlock(); //release the lock for another thread to enter
		} //end finally block
	}// end method transfer

	
	
	//method used to make internal audit
	public void internalAudit(String sharedAcct1, String sharedAcct2, ABankAccount other)
	{
		//Whose the from and Whose the To
		//We know this is the from and other is the to
		
		//try to get the 1st lock
		if(!this.accessLock.tryLock())
		{
			return; //if failed, try again later
		}
		try 
		{
			//try to get the 2nd lock
			if(!other.accessLock.tryLock())
			{
				return; //if failed, try again later
			}
			
			//Once both locks achieved..
			try
			{
				//store the transaction number to ensure all shared threads have access to the same info
				int currentTransaction = transactionNum.get();
				//int currentTransaction = transactionNum;
						
				//calculate the last transaction
				int lastTransaction = currentTransaction - lastInternalAudit;
				//lastInternalAudit = lastTransaction;
				
				//the star effect
				starDisplay();
				
				//REst of the statements
				System.out.println("Internal Bank Audit Beginning...\n");
				System.out.println("\tThe total number of transactions since the last Internal audit is: " + lastTransaction + "\n");
				System.out.println("\tINTERNAL BANK AUDITOR FINDS CURRENT AMOUNT BALANCE FOR " + sharedAcct1 + " TO BE: $" + this.getBalance());
				System.out.println("\tINTERNAL BANK AUDITOR FINDS CURRENT AMOUNT BALANCE FOR " + sharedAcct2 + " TO BE: $" + other.getBalance() + "\n");
				System.out.println("Internal Bank Audit Complete");
				
				//the star effect
				starDisplay();
				
				//Update the last transaction
				lastInternalAudit = currentTransaction;
				
			} // end try block
			catch(Exception e)
			{
				System.out.println("Exception thrown making a internal of funds: " + e);
				e.printStackTrace();
			} // end catch block
			finally
			{
				//unlock the bank account
				other.accessLock.unlock(); //release the lock for another thread to enter
			} //end finally block
			
		} // end try block
		catch(Exception e)
		{
			System.out.println("Exception thrown making a internal of funds: " + e);
		    e.printStackTrace();
		} // end catch block
		finally
		{
			//unlock the bank account
			this.accessLock.unlock(); //release the lock for another thread to enter
		} //end finally block		
	}

	
	
	//method used to make a treasury audit
	public void treasuryAudit(String sharedAcct1, String sharedAcct2, ABankAccount other)
	{
		//Whose the from and Whose the To
		//We know this is the from and other is the to
		
		//try to get the 1st lock
		if(!this.accessLock.tryLock())
		{
			return; //if failed, try again later
		}
		try 
		{
			//try to get the 2nd lock
			if(!other.accessLock.tryLock())
			{
				return; //if failed, try again later
			}
			
			//Once both locks achieved..
			try
			{
				//store the transaction number to ensure all shared threads have access to the same info
				int currentTransaction = transactionNum.get();
				//int currentTransaction = transactionNum;
						
				//calculate the last transaction
				int lastTransaction = currentTransaction - lastTrasuryAudit;
				//lastTrasuryAudit = lastTransaction;
				
				//the star effect
				starDisplay();
				
				//REst of the statements
				System.out.println("UNITED STATES DEPARTMENT OF THE TREASURY - Bank Audit Beginning...\n");
				System.out.println("\tThe total number of transactions since the last Treasury Department audit is: " + lastTransaction + "\n");
				System.out.println("\tTREASURY DEPT AUDITOR FINDS CURRENT AMOUNT BALANCE FOR " + sharedAcct1 + " TO BE: $" + this.getBalance());
				System.out.println("\tTREASURY DEPT AUDITOR FINDS CURRENT AMOUNT BALANCE FOR " + sharedAcct2 + " TO BE: $" + other.getBalance() + "\n");
				System.out.println("UNITED STATES DEPARTMENT OF THE TREASURY - Bank Audit Terminated...");
				
				//the star effect
				starDisplay();
				
				//Update the last transaction
				lastTrasuryAudit = currentTransaction;
				
			} // end try block
			catch(Exception e)
			{
				System.out.println("Exception thrown making a treasury of funds: " + e);
				e.printStackTrace();
			} // end catch block
			finally
			{
				//unlock the bank account
				other.accessLock.unlock(); //release the lock for another thread to enter
			} //end finally block
			
		} // end try block
		catch(Exception e)
		{
			System.out.println("Exception thrown making a treasury of funds: " + e);
		    e.printStackTrace();
		} // end catch block
		finally
		{
			//unlock the bank account
			this.accessLock.unlock(); //release the lock for another thread to enter
		} //end finally block		
	}
	
	
	
	//Get the balance of this bank account
	public int getBalance(){
		return balance;
	}
	
	//the star effect **.**
	public void starDisplay()
	{
		System.out.println("\n\n\n" + "* ".repeat(80) + "\n\n\n");
	}
}