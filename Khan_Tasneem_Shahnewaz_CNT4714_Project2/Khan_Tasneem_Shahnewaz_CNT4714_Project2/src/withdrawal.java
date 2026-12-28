/* Name: Tasneem Shahnewaz Khan
Course: CNT 4714 Fall 2026
Assignment title: 
Project 2 – Synchronized/Cooperating Threads – A Banking Simulation
Due Date: October 4, 2026
*/

//Take help of the Runnable interface to define task to be executed by the thread

import java.util.Random;

public class withdrawal implements Runnable 
{
	private static final int MAX_WITHDRAWAL = 99;
	private static final int MAXSLEEPTIME = 300;
	private static Random withdrawalAmount = new Random();
	private static Random sleepTime = new Random();
	private ABankAccount jointAccount1;
	private ABankAccount jointAccount2;
	private int accountNum;
	private String tname;
	
	//constructor
	public withdrawal (ABankAccount shared1, ABankAccount shared2, String name) // references to the joint accounts and the thread's name making the deposit
	{
		jointAccount1 = shared1;
		jointAccount2 = shared2; //add the second bank account later
		tname = name;
		
	} // end withdrawal constructor

	//Take money from the bank account
		public void run()
		{
			while(true)
			{
				try // sleep random time for simulation, select account, then add money
				{
					
					//initial testing of random account number generation = 50-50 chance for each account number
					//int countOf1s = 0;
					//int countOf2s = 0;
					//for (int x = 1; x <= 10; x++) {// change the value of x for testing purposes. try 100, 1000
					//accountNum = (Math.random() <= 0.5) ? 1 : 2;
					//System.out.println("account number is: " + accountNum);
					//if (accountNum == 1) {
					// countOf1s++;
					//} else { countOf2s++;
					//}
					//System.out.println("countOf1s = " + countOf1s);
					//System.out.println("countOf2s = " + countOf2s);
					
					
					
					accountNum = (Math.random() <= 0.5) ? 1 : 2;
					int amount = withdrawalAmount.nextInt(MAX_WITHDRAWAL - 1 + 1) + 1; // 1 to 600
					
					if (accountNum == 1) {
						// lock account 1 --- lock(account1); ---> if (trylock(account1))
						jointAccount1.withdrawal(amount, "JA-1", tname);
						//unlock account1
						//make deposit in account 1
						//}
					}
					else {
						// make deposit in account 2
						jointAccount2.withdrawal(amount, "JA-2", tname);
						//}
					
					//test version of deposit
					//jointAccount1.deposit(depositAmount.nextInt(MAX_DEPOSIT-1+1)+1,"JA-1",tname); // make deposit
					
					
					}
					//Whether successful deposit or not - sleep agent for next attempt
					//Thread.sleep(generator.nextInt(3000));  //sleep thread - was 3000 fixed time - see next line
					Thread.sleep(sleepTime.nextInt(MAXSLEEPTIME-1+1)+1); //sleep thread - was 1500
					//Thread.sleep(1);
					//Thread.yield();
					
				} //end try
				catch (InterruptedException exception) {
				    Thread.currentThread().interrupt();
				    return;
				} // end catch
			}// end while
		}// end method run

} // end class withdrawal
