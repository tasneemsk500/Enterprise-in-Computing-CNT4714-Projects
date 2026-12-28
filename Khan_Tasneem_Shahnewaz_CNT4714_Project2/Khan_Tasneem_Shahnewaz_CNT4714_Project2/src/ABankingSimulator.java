/* Name: Tasneem Shahnewaz Khan
Course: CNT 4714 Fall 2026
Assignment title: 
Project 2 – Synchronized/Cooperating Threads – A Banking Simulation
Due Date: October 4, 2026
*/

/*
 * create Account1;
 * create Account2;
 * 
 * Create DepositAgent1;
 * tmp = getBalance();
 * transactionNum = 34;
 * deposit(49,1,4)
 * 
 */

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.concurrent.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ABankingSimulator {

	//public static void main(String[] args) throws InterruptedException {
	public static void main(String[] args) throws FileNotFoundException, InterruptedException {
		// TODO Auto-generated method stub
		//console output redirection
		//Redirect console output to a file
	    //PrintStream fileOut = new PrintStream(new FileOutputStream("output.txt"));
	    //System.setOut(fileOut);
	    
	    //Flush on JVM shutdown (Ctrl-C, IDE stop, natural end) -- from google
        //Runtime.getRuntime().addShutdownHook(new Thread(() -> {
        //    fileOut.flush();
        //    fileOut.close();
        //}));
		
        // header
        System.out.println("\n* * * CNT 4714 - FALL 2026 - PROJECT 2 - SIMULATION BEGINS...\n");
        System.out.println("Deposit Agents\t\t\t  Withdrawal Agents\t\t        Balances\t\t\t         Transaction Number");
        System.out.println("-".repeat(15) + "\t\t\t" + "-".repeat(20) + "\t\t" + "-".repeat(24) + "\t\t        " + "-".repeat(20));
        
        // shared bank resources
        ABankAccount account1 = new ABankAccount();
        ABankAccount account2 = new ABankAccount();

        // Thread pool: 5 + 10 + 2 + 1 + 1 = 19
        // Use a FixedThreadPool() and an Executor object to control the threads.
        ExecutorService executor = Executors.newFixedThreadPool(19);

        // 5 depositor agents
        for (int i = 0; i < 5; i++) {
            executor.execute(new Depositor(account1, account2, "DT" + i));
        }
        
        // 10 withdrawal agents
        for (int i = 0; i < 10; i++) {
            executor.execute(new withdrawal(account1, account2, "WT" + i));
        }
        
        // 2 transfer agents
        for (int i = 0; i < 2; i++) {
            executor.execute(new Transfer(account1, account2, "TR" + i));
        }

        // 1 internal auditor
        executor.execute(new InternalAuditor(account1, account2));

        // 1 treasury auditor
        executor.execute(new TreasuryAuditor(account1, account2));
        
        //manual stop. Ctrl-C triggers the shutdown hook.
        //try {
        //    Thread.currentThread().join();
        //} catch (InterruptedException ie) {
        //	System.out.println("Exception thrown forcing shutdown " + ie);
		//    ie.printStackTrace();
        //}
        
        //for testing purpose
        //Thread.sleep(20000);
        //executor.shutdownNow();
        //executor.awaitTermination(5, TimeUnit.SECONDS);
        
        //System.out.println("\n-- End of program --\n");
        
        //fileOut.close();
	}
}