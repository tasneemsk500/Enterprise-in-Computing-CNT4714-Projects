/* Name: Tasneem Shahnewaz Khan
Course: CNT 4714 – Fall 2026 – Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/
package project4;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

//import java.awt.*;
//import java.awt.event.*;
import java.io.*;

//import javax.swing.table.*;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.*;
import java.util.Properties;

public class AccountantUserServlet extends HttpServlet {
	
	private Connection connection; //Connection object used to connect to MySQL DBMS
	
	////Location of the accountant-level properties file, relative to the webapp itself
	private static final String propertiesFile = "/WEB-INF/conf/accountant.properties";
	
	private static final String RPC_OPTION_1 = "Get_The_Maximum_Status_Of_All_Suppliers"; //maximum status of all suppliers
	private static final String RPC_OPTION_2 = "Get_The_Sum_Of_All_Parts_Weights"; //total weight of all parts
	private static final String RPC_OPTION_3 = "Get_The_Total_Number_Of_Shipments"; //total number of shipments
	private static final String RPC_OPTION_4 = "Get_The_Name_Of_The_Job_With_The_Most_Workers"; //name and number of workers of the job with the most workers
	private static final String RPC_OPTION_5 = "List_The_Name_And_Status_Of_All_Suppliers"; //name and status of every supplier

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		//get the user's RPC choice
		//inbound command parameter is a String, so need to parse to an integer value.
		String parameter1 = request.getParameter("cmd");
		//local variables
		String message = "";
		String command = "";
		
		int cmdValue = 0; //stays 0 if the user did not select an option
		boolean returnValue = false;
		
		//chec the parameter
		if(parameter1 != null)
		{
			try
			{
				cmdValue = Integer.parseInt(parameter1.trim());
			}
			catch(NumberFormatException e)
			{
				cmdValue = 0;
			}
		}
		
		try
		{
			getDBConnection(); //get a connection to the database
			
			//get the user's selection ready to process
			
			if (cmdValue == 1)
			{
//				command = "{call NameOfTheRPCorrespondingToOption1()}";
				command = "{call " + RPC_OPTION_1 + "()}";
			}
			else if (cmdValue == 2)
			{
//				command = "{call NameOfTheRPCorrespondingToOption2()}";
				command = "{call " + RPC_OPTION_2 + "()}";
			}
			else if (cmdValue == 3)
			{
//				command = "{call NameOfTheRPCorrespondingToOption3()}";
				command = "{call " + RPC_OPTION_3 + "()}";
			} 
			else if (cmdValue == 4)
			{
//				command = "{call NameOfTheRPCorrespondingToOption4()}";
				command = "{call " + RPC_OPTION_4 + "()}";
			}
			else if (cmdValue == 5)
			{
//				command = "{call NameOfTheRPCorrespondingToOption5()}";
				command = "{call " + RPC_OPTION_5 + "()}";
			}
			else
			{
				command = "{call ERROR()}"; //safety catch - shouldn't happen
			}
			
			
			
			CallableStatement statement = connection.prepareCall(command);
			
			returnValue = statement.execute();
			
			if(returnValue) //if mysqlRetuenValue is true, then a ResultSet object has been returned
			{
				ResultSet resultSet = statement.getResultSet(); //get results from the RPC query
				
				message = ResultSetToHTMLFormatterClass.getHtmlRows(resultSet); //get ResultSet formatted for return
				
				resultSet.close();
			}
			
			else
			{
				message = "Error executing RPC!";
			}
			// close statement object - we're done
			statement.close();
		}
		
		catch (SQLException e)
		{
			message = "<tr bgcolor=#ff0000><td><font color=#ffffff><b>Error executing the SQL statement:</b><br>" + e.getMessage() + "</tr></td></font>";
		}
		finally
		{
			//a new connection is opened for every request
			//close it when done
			try
			{
				if(connection != null) connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
		
		// set session attribute values for return
		HttpSession session = request.getSession();
		session.setAttribute("message", message);
		
		// use dispatcher object to return results.
		RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/Front-End-Pages/accountantHome.jsp");
		dispatcher.forward(request, response);
		
	}// end doPost() method
	
	//The getDBConnection() method establishes a connection to the database specified in
		//the linked properties file.
		private void getDBConnection() throws ServletException
		{
			//TECHNIQUE 1: using a properties file
			//---------------------------------------
			
			Properties properties = new Properties();
			InputStream filein = null;
			MysqlDataSource dataSource = null;
			//read a properties file
			try
			{
				filein = getServletContext().getResourceAsStream(propertiesFile);
				if(filein == null)
				{
					throw new IOException("Could not find " + propertiesFile + " in the Project-4 webapp");
				}
				properties.load(filein);
				filein.close();
				dataSource = new MysqlDataSource();
				dataSource.setURL(properties.getProperty("url"));
				dataSource.setUser(properties.getProperty("username"));
				dataSource.setPassword(properties.getProperty("password"));
				connection = dataSource.getConnection();
			}//end try
			catch(SQLException e)
			{
				e.printStackTrace();
				throw new ServletException("Could not connect to the database: " + e.getMessage());
			}
			catch(IOException e)
			{
				e.printStackTrace();
				throw new ServletException(e.getMessage());
			}
			
			//end load connection details from properties file
			
		}//end getDBConnection() method

}
