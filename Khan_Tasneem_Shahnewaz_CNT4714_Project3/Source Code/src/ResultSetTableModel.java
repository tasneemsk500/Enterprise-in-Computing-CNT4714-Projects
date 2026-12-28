/*
Name: Tasneem Shahnewaz Khan
Course: CNT 4714 Fall 2026
Assignment title: Project 3 – A Two-tier Client-Server Application
Date: November 1, 2026
*/

import javax.swing.*;
import javax.swing.table.*;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.awt.*;
import java.awt.event.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.Properties;

// ResultSet rows and columns are counted  from 1 and JTable
// rows and columns are counted from 0. When processing
// ResultSet rows or columns for use in a JTable, it is
// necessary to add 1 to the row or column number to manipulate
// the appropriate ResultSet column (i.e, JTable column 0 is
// ResultSet column 1 and JTable row 0 is ResultSet row 1).
public class ResultSetTableModel extends AbstractTableModel
{
	private Connection connection;
	//private Statement statement;
	private PreparedStatement pStatement;
	private ResultSet resultSet;
	private ResultSetMetaData metaData;
	private int numberOfRows;
	
	//keep track of database connection status
	private boolean connectedToDatabase = false;
	
	//constructor initialises resultSet and obtains its meta data object;
	//determines  number of rows
	public ResultSetTableModel(Connection connect, String query) throws SQLException, ClassNotFoundException 
	{
		//The constructor methods needs modification for Project 3 —
		//The connection is not made here, but passed into this method from the user app.
		//Don't execute a default query - if user has no connection - no query can be run, if the user has connection but no
		// command is present, the SQL error should be reported.
		
//		Properties properties = new Properties();
//		FileInputStream filein = null;
//		MysqlDataSource dataSource = null;
//		//read properties file
//		try
//		{
//			filein = new FileInputStream("db.properties");
//			properties.load(filein);
//			dataSource = new MysqlDataSource();
//			dataSource.setUrl(properties.getProperty("MySQL_DB_URL"));
//			dataSource.setUser(properties.getProperty("MYSQL_DB_USERNAME"));
//			dataSource.setPassword(properties.getProperty("MYSQL_DB_PASSWORD"));
//			
//			//connect to database bikes and query database
//			//establish connection to database
//			Connection connection = dataSource.getConnection();
//			
//			//create Statement to query database
//			statement = connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
//			
//			//update database connection status
//			connectedToDatabase = true;
//			
//			//set query and execute it
//			setQuery(query);
//			
//			//set update and execute it
//			//setUpdate(query);
//		} //end try
//		catch (SQLException sqlException)
//		{
//			sqlException.printStackTrace();
//			System.exit(1);
//		}// end catch
//		catch (IOException e) 
//		{
//			e.printStackTrace();
//		}
		
		this.connection = connect;
		
		//create Statement to query database
		//pStatement = connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
		
		//update database connection status
		this.connectedToDatabase = true;
		
		//the only queries passed here are the SELECTS. updates are done directly from the app
		if(query != null && query.length() > 0)
		{
			setQuery(query);
		}
		
		
	} //end constructor ResultSetTableModel
	
	
	//get class that represents column type
	public Class getColumnClass(int column) throws IllegalStateException
	{
		//ensure database connection is available
		if (!connectedToDatabase)
		{
			throw new IllegalStateException("Not Connected to Database");
		}
		//determine Java class of column
		try 
		{
			String className = metaData.getColumnClassName(column + 1);
			
			// return class object that represents className
			return Class.forName( className);
		}// end try
		catch (Exception exception)
		{
			exception.printStackTrace();
		}
		
		//If problems occur above, assume type Object
		return Object.class;
	} // end method getColumnClass
	
	
	//get the number of columns in ResultSet
	public int getColumnCount() throws IllegalStateException
	{
		// TODO Auto-generated method stub
		//ensure database connection is available
		if (!connectedToDatabase)
		{
			throw new IllegalStateException("Not Connected to Database");
		}
		
		//determine number of columns
		try
		{
			return metaData.getColumnCount();
		} //end try
		catch (SQLException sqlException)
		{
			sqlException.printStackTrace();
		} //end catch
		
		//If problems occur above, return 0 for number of columns
		return 0;
	} // end method getColumnCount
	
	
	//get the name of a particular column in ResultSet
	public String getColumnName(int column) throws IllegalStateException
	{
		//ensure database connection is available
		if (!connectedToDatabase)
		{
			throw new IllegalStateException("Not Connected to Database");
		}
		
		//determine column name
		try 
		{
			return metaData.getColumnName( column + 1);
		}
		catch (SQLException sqlException)
		{
			sqlException.printStackTrace();
		} //end catch
		
		//If problems occur, return empty string for column name
		return "";
	}//end method getColumnName
	
	
	//return number of rows in ResultSet
	public int getRowCount() throws IllegalStateException
	{
		// TODO Auto-generated method stub
		//ensure database connection is available
		if (!connectedToDatabase)
		{
			throw new IllegalStateException("Not Connected to Database");
		}
		
		return numberOfRows;
	}//end method getRowCount
	

	//obtain value in particular row and column
	public Object getValueAt(int row, int column) throws IllegalStateException
	{
		// TODO Auto-generated method stub
		//ensure database connection is available
		if (!connectedToDatabase)
		{
			throw new IllegalStateException("Not Connected to Database");
		}
		
		//obtain a value at specified ResultSet row and column
		try
		{
			resultSet.next(); /* fixes a bug in MySQL/Java with date format*/
			resultSet.absolute( row + 1);
			return resultSet.getObject(column + 1);
		}//end try
		catch (SQLException sqlException)
		{
			sqlException.printStackTrace();
		} //end catch
		
		
		//If problems occur, return empty string object
		return "";
	}//end method getValueAt
	
	
	//set new database query string
	public void setQuery(String query) throws SQLException, IllegalStateException
	{
		//ensure database connection is available
		if (!connectedToDatabase)
		{
			throw new IllegalStateException("Not Connected to Database");
		}
		
		pStatement = connection.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
		
		//specify query and execute it
		resultSet = pStatement.executeQuery();
		
		//obtain meta data for ResultSet
		metaData = resultSet.getMetaData();
		
		//determine number of rows in ResultSet
		resultSet.last(); 					//move to last row
		numberOfRows = resultSet.getRow();	//get row number
		
		//additional code will go here to handle operationslog.processing
		logToOperationsLog(true);
		
		//notify JTable that model has changed
		fireTableStructureChanged();
	} //end method setQuery
	
	
	//set new database update string
	public int setUpdate(String query) throws SQLException, IllegalStateException
	{
		int res = 1; //placeholder value for prototype - remove value in final code
		
		//ensure database connection is available
		if (!connectedToDatabase)
		{
			throw new IllegalStateException("Not Connected to Database");
		}
		
		pStatement = connection.prepareStatement(query);
		
		//specify query and execute it
		res = pStatement.executeUpdate();
		
		logToOperationsLog(false);
		
		return res;
		
		
		//obtain meta data for ResultSet
		//metaData = resultSet.getMetaData();
		
		//determine number of rows in ResultSet
		//resultSet.last(); 					//move to last row
		//numberOfRows = resultSet.getRow();	//get row number
		
		//additional code will go here to handle operationslog.processing
		
	}// end method setUpdate
	
	
	//close Statement and Connection
	public void disconnectFromDatabase()
	{
		if (!connectedToDatabase)
		{
			return;
		}
		
		//close statement and Connection
		else try
		{
			pStatement.close();
		} //end try
		catch (SQLException sqlException)
		{
			sqlException.printStackTrace();
		} //end catch
	}
	
	
	//logs one successful operation for the current user in operationslog
private void logToOperationsLog(boolean isQuery)
{
	Connection logConnection = null;

	try
	{
		//who is running the command, e.g. "root@localhost"
		String loggedInUser = connection.getMetaData().getUserName();

		//commands executed by theaccountant are never logged
		if (loggedInUser.startsWith("theaccountant"))
		{
			return;
		}

		//connect to operationslog using its own properties file
		Properties logProperties = new Properties();
		FileInputStream filein = new FileInputStream("project3app.properties");
		logProperties.load(filein);
		filein.close();

		MysqlDataSource logDataSource = new MysqlDataSource();
		logDataSource.setURL(logProperties.getProperty("MYSQL_DB_URL"));
		logDataSource.setUser(logProperties.getProperty("MYSQL_DB_USERNAME"));
		logDataSource.setPassword(logProperties.getProperty("MYSQL_DB_PASSWORD"));
		logConnection = logDataSource.getConnection();
		

		String column = "";
		if(isQuery)
		{
			column = "num_queries";
		}
		else
		{
			column = "num_updates";
		}
			 

		//bump the counter for an existing user
		PreparedStatement updateStmt = logConnection.prepareStatement("UPDATE operationscount SET " + column + " = " + column + " + 1 WHERE login_username = ?");
		updateStmt.setString(1, loggedInUser);
		int rowsChanged = updateStmt.executeUpdate();
		updateStmt.close();

		//operationscount starts empty, so a user's first operation needs an INSERT
		if (rowsChanged == 0)
		{
			PreparedStatement insertStmt = logConnection.prepareStatement("INSERT INTO operationscount (login_username, num_queries, num_updates) VALUES (?, ?, ?)");
			insertStmt.setString(1, loggedInUser);
			insertStmt.setInt(2, isQuery ? 1 : 0);
			insertStmt.setInt(3, isQuery ? 0 : 1);
			insertStmt.executeUpdate();
			insertStmt.close();
		}
	}//end try
	catch (Exception e)
	{
		e.printStackTrace();
	}//end catch
	finally
	{
		try
		{
			if (logConnection != null) logConnection.close();
		}//end try
		catch (SQLException e)
		{
			JOptionPane.showMessageDialog(null, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
		}//end catch
	}//end final
}
	
	
//	public static void main(String[] args) 
//	{
//		// TODO Auto-generated method stub
//
//	}

}
