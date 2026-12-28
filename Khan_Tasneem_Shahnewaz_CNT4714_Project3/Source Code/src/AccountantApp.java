/*
Name: Tasneem Shahnewaz Khan
Course: CNT 4714 Fall 2026
Assignment title: Project 3 – A Two-tier Client-Server Application
Date: November 1, 2026
Class: AccountanttApp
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

@SuppressWarnings({"serial", "rawtypes"})


public class AccountantApp extends JPanel
{
/*****************************************
   Class Variables
*****************************************/
	private JButton connectButton, disConnectButton, clearCommandButton, executeCommandButton, clearResultWindow, closeApp;
	private JLabel sqlCommandLabel, dbInfoLabel, dbPropertiesLabel, userPropertiesLabel, usernameInputLabel, userPasswordInputLabel;
	private JTextArea textCommand;
	
	//private JComboBox dbPropertiesComboBox, userPropertiesComboBox;
	private JTextField dbPropertiesField;
	private JTextField userPropertiesField;
	
	private JTextField usernameText;
	private JPasswordField passwordText;
	private JLabel connectionLabel, connectionStatusLabel, resultWindowLabel;
	private ResultSetTableModel tableModel;
	private Connection connect;
	private TableModel Empty;
	private JTable resultTable;
	
	
	public AccountantApp()
	{
		/*****************************************
		   Construct GUI instance
		*****************************************/
		
		//Initialise the drop down menu
		//String[] dbPropertiesItems = {"project3.properties", "bikedb.properties"}; //project3.properties and bikedb.properties
		//String[] userPropertiesItems = {"root.properties", "client1.properties", "client2.properties"}; //root.properties, client1.properties, and client2.properties
		
		//Construct GUI components
		
		//Define buttons - there are 5 buttons in this GUI
		connectButton = new JButton ("Connect to Database");
		connectButton.setFont(new Font("Arial", Font.BOLD, 14));
		connectButton.setBackground(Color.BLUE);
		connectButton.setForeground(Color.WHITE);
		connectButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		connectButton.setBorderPainted(true);
		connectButton.setOpaque(true);
		
		disConnectButton = new JButton ("Disconnect from Database");
		disConnectButton.setFont(new Font("Arial", Font.BOLD, 14));
		disConnectButton.setBackground(Color.RED);
		disConnectButton.setForeground(Color.BLACK);
		disConnectButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		disConnectButton.setBorderPainted(true);
		disConnectButton.setOpaque(true);
		
		clearCommandButton = new JButton ("Clear SQL Command");
		clearCommandButton.setFont(new Font("Arial", Font.BOLD, 14));
		clearCommandButton.setBackground(Color.YELLOW);
		clearCommandButton.setForeground(Color.BLACK);
		clearCommandButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		clearCommandButton.setBorderPainted(true);
		clearCommandButton.setOpaque(true);
		
		executeCommandButton = new JButton ("Execute SQL Command");
		executeCommandButton.setFont(new Font("Arial", Font.BOLD, 14));
		executeCommandButton.setBackground(Color.GREEN);
		executeCommandButton.setForeground(Color.BLACK);
		executeCommandButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		executeCommandButton.setBorderPainted(true);
		executeCommandButton.setOpaque(true);
		
		clearResultWindow = new JButton ("Clear Result Window");
		clearResultWindow.setFont(new Font("Arial", Font.BOLD, 14));
		clearResultWindow.setBackground(Color.YELLOW);
		clearResultWindow.setForeground(Color.BLACK);
		clearResultWindow.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		clearResultWindow.setBorderPainted(true);
		clearResultWindow.setOpaque(true);
		
		closeApp = new JButton ("Close Application");
		closeApp.setFont(new Font("Arial", Font.BOLD, 18));
		closeApp.setBackground(Color.RED);
		closeApp.setForeground(Color.BLACK);
		closeApp.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		closeApp.setBorderPainted(true);
		closeApp.setOpaque(true);
		
		
		
		//Define labels
		sqlCommandLabel = new JLabel();
		sqlCommandLabel.setFont(new Font("Arial", Font.BOLD, 14));
		sqlCommandLabel.setForeground(Color.BLUE);
		sqlCommandLabel.setText("SQL Command Input Window");
		sqlCommandLabel.setHorizontalAlignment(SwingConstants.CENTER);
		
		dbInfoLabel = new JLabel();
		dbInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
		dbInfoLabel.setForeground(Color.BLUE);
		dbInfoLabel.setText("Connection Details");
		dbInfoLabel.setHorizontalAlignment(SwingConstants.CENTER);
		
		dbPropertiesLabel = new JLabel();
		dbPropertiesLabel.setFont(new Font("Arial", Font.BOLD, 14));
		dbPropertiesLabel.setBackground(Color.GRAY);
		dbPropertiesLabel.setForeground(Color.BLACK);
		dbPropertiesLabel.setOpaque(true);
		dbPropertiesLabel.setText("DB URL Properties");
		
		userPropertiesLabel = new JLabel();
		userPropertiesLabel.setFont(new Font("Arial", Font.BOLD, 14));
		userPropertiesLabel.setBackground(Color.GRAY);
		userPropertiesLabel.setForeground(Color.BLACK);
		userPropertiesLabel.setOpaque(true);
		userPropertiesLabel.setText("User Properties");
		
		usernameInputLabel = new JLabel();
		usernameInputLabel.setFont(new Font("Arial", Font.BOLD, 14));
		usernameInputLabel.setBackground(Color.GRAY);
		usernameInputLabel.setForeground(Color.BLACK);
		usernameInputLabel.setOpaque(true);
		usernameInputLabel.setText("Username");
		
		userPasswordInputLabel = new JLabel();
		userPasswordInputLabel.setFont(new Font("Arial", Font.BOLD, 14));
		userPasswordInputLabel.setBackground(Color.GRAY);
		userPasswordInputLabel.setForeground(Color.BLACK);
		userPasswordInputLabel.setOpaque(true);
		userPasswordInputLabel.setText("Password");
		
		connectionLabel = new JLabel();
		connectionLabel.setFont(new Font("Arial", Font.BOLD, 14));
		connectionLabel.setBackground(Color.WHITE);
		connectionLabel.setForeground(Color.BLACK);
		connectionLabel.setOpaque(true);
		connectionLabel.setText("CONNECTION STATUS");
		connectionLabel.setHorizontalAlignment(SwingConstants.CENTER);
		
		connectionStatusLabel = new JLabel();
		connectionStatusLabel.setFont(new Font("Arial", Font.BOLD, 14));
		connectionStatusLabel.setBackground(Color.RED);
		connectionStatusLabel.setForeground(Color.BLACK);
		connectionStatusLabel.setOpaque(true);
		connectionStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);
		connectionStatusLabel.setText("NO CONNECTION ESTABLISHED");
		
		resultWindowLabel = new JLabel();
		resultWindowLabel.setFont(new Font("Arial", Font.BOLD, 14));
		resultWindowLabel.setForeground(Color.BLUE);
		resultWindowLabel.setText("SQL Execution Result Window");
		resultWindowLabel.setHorizontalAlignment(SwingConstants.CENTER);
		
		
		
		//Define input and output areas
		textCommand = new JTextArea (5, 5); //user command area
		textCommand.setFont(new Font("Arial", Font.BOLD, 18));
		
		//dbPropertiesComboBox = new JComboBox(dbPropertiesItems);  //user select db properties to load
		//userPropertiesComboBox = new JComboBox(userPropertiesItems);  //user selects user properties to load
		dbPropertiesField = new JTextField("operationslog.properties", 10);
		dbPropertiesField.setEditable(false);
		dbPropertiesField.setForeground(Color.BLACK);
		dbPropertiesField.setBackground(Color.WHITE);
		
		userPropertiesField = new JTextField("theaccountant.properties", 10);
		userPropertiesField.setEditable(false);
		userPropertiesField.setForeground(Color.BLACK);
		userPropertiesField.setBackground(Color.WHITE);
		
		usernameText = new JTextField("", 10);
		usernameText.setFont(new Font("Arial", Font.BOLD, 14));
		usernameText.setForeground(Color.WHITE);
		usernameText.setBackground(Color.DARK_GRAY);	
		//usernameText.setCaretColor(Color.WHITE);
		
		passwordText = new JPasswordField("", 10);
		passwordText.setFont(new Font("Arial", Font.BOLD, 14));
		passwordText.setForeground(Color.WHITE);
		passwordText.setBackground(Color.DARK_GRAY);	
		//usernameText.setCaretColor(Color.WHITE);
		
		
		
		resultTable = new JTable();
		resultTable.setFont(new Font("Arial", Font.BOLD, 14));
		resultTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
		//resultTable.setBackground(Color.CYAN);
		resultTable.setSelectionForeground(Color.WHITE);
		resultTable.setSelectionBackground(Color.BLUE);
		
		
		Empty = new DefaultTableModel();
		//Window size and layout
		setPreferredSize (new Dimension (800, 830));  //was 1000, 520
		setLayout (null);
		
		final Box square = Box.createHorizontalBox();
		square.add(new JScrollPane(resultTable));
		final Box sqlSquare = Box.createHorizontalBox();
		sqlSquare.add(new JScrollPane(textCommand));
		//resultTable.setEnabled(false);
		
		
		//the two thin lines
		JSeparator separatorOne = new JSeparator(SwingConstants.HORIZONTAL);
		JSeparator separatorTwo = new JSeparator(SwingConstants.HORIZONTAL);
		
		
		
		//set up components with bounds (x, y, w, h) x = pixels from left edge of container, y = pixels down from top edge of container
		//w = pixel width of element, and h = pixel height of element
		//ConnectButton.setBounds (20, 187, 165, 25); //was 320, 187, 165, 25
		
		dbInfoLabel.setBounds(250, 0, 300, 25); // was 10, 0, 300, 25
		
		dbPropertiesLabel.setBounds(20, 35, 160, 25);
		//dbPropertiesComboBox.setBounds(190, 35, 230, 25);
		dbPropertiesField.setBounds(190, 35, 230, 25);
		connectButton.setBounds(460, 35, 300, 28);
 
		userPropertiesLabel.setBounds(20, 68, 160, 25);
		//userPropertiesComboBox.setBounds(190, 68, 230, 25);
		userPropertiesField.setBounds(190, 68, 230, 25);
		disConnectButton.setBounds(460, 68, 300, 28);
 
		usernameInputLabel.setBounds(20, 101, 160, 25);
		usernameText.setBounds(190, 101, 230, 25);
		connectionLabel.setBounds(460, 101, 300, 16);
 
		userPasswordInputLabel.setBounds(20, 131, 160, 25);
		passwordText.setBounds(190, 131, 230, 25);
		connectionStatusLabel.setBounds(460, 120, 300, 25);
 
		separatorOne.setBounds(10, 166, 780, 2);
 
		sqlCommandLabel.setBounds(10, 176, 780, 22);
		sqlSquare.setBounds(20, 201, 760, 140);
 
		executeCommandButton.setBounds(20, 348, 300, 30);
		clearCommandButton.setBounds(460, 348, 300, 30);
 
		separatorTwo.setBounds(10, 388, 780, 2);
 
		resultWindowLabel.setBounds(10, 398, 780, 22);
		square.setBounds(20, 423, 760, 350);
 
		clearResultWindow.setBounds(20, 783, 300, 30);
		closeApp.setBounds(460, 783, 300, 30);
		
		
		
		//add buttons, text, and labels etc
		add (connectButton);
		add (disConnectButton);
		add (clearCommandButton);
		add (executeCommandButton);
		add (clearResultWindow);
		add (closeApp);
 
		add (dbInfoLabel);
		add (dbPropertiesLabel);
		//add (dbPropertiesComboBox);
		add (dbPropertiesField);
		add (userPropertiesLabel);
		//add (userPropertiesComboBox);
		add (userPropertiesField);
		add (usernameInputLabel);
		add (usernameText);
		add (userPasswordInputLabel);
		add (passwordText);
		add (connectionLabel);
		add (connectionStatusLabel);
		add (separatorOne);
		add (sqlCommandLabel);
		add (sqlSquare);
		add (separatorTwo);
		add (resultWindowLabel);
		add (square);
		
		
		/*****************************************
		   Register Action Listeners and Event Handlers
		*****************************************/
		
		/*****************************************
		   "Connect" Button
		*****************************************/
		
		connectButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event)
			{
				//try
				//{
					//if already connected, close previous connection
					//if (connect != null)
					//{
						//connect.close();
					//}
					//display status message when not connected
					//connectionStatusLabel.setText("No Connection Now");
					
					//we have two different properties files to read. Properties files specified in dbPropertiesItems are
					//property files that contain only the database driver and database URL. There is no user information in these properties
					//Properties files specified in userPropertiesItems are properties files that  contain user credentials. These properties files contain
					//only username and password. The user must select the correct properties files that will match the credentials that they are
					//entering via the UI.
					
					//try{
					 // open and read properties file
					  
					 // set the DataSource object
					  
					 // match username and password with properties file values
					 // if (input from GUI for username equals the username property in the selected properties file) {
					 //   usernameMatch = true;    //new NoMatchExeption("No Match on User Name");
					 // }
					 
					 // Note that a password field cannot be simply cast to a String type or what you'll have as it's value will be the
					 // masking characters. Normal text field input from GUIs and properties files can be converted in this manner
					 // that underlies the masking characters
					
					 // to enhance the output message, use the staus of usernameMatch and password
					 // if (userCredentialsOK){
					     // set DataSource parameter values
					     // get connection 
					     // update connection status
					 // }
					 // else {
					      // indicate no connection
					 // }
					//} // end try
					
					//catch (SQLException e)
					//{
						//JOptionPane.showMessageDialog(null, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
					//}// end catch
					 
				//}
				//catch (IOException e)
				//{
					//JOptionPane.showMessageDialog(null, e.getMessage(), "Properties File error", JOptionPane.ERROR_MESSAGE);
				//}
				
				//******************************
				//following the notes from above
				
				try
				{
					//if already connected, close previous connection
					if (connect != null)
					{
						//an underline exeption error occurred here
						try
						{
							connect.close();
							connect = null;
						}
						catch (SQLException sqlException)
						{
							sqlException.printStackTrace();
						}
						
					}
					//display status message when not connected
					connectionStatusLabel.setText("No Connection Now");
					
					//change the display on the GUI
					connectionStatusLabel.setBackground(Color.RED);
					connectionStatusLabel.setForeground(Color.BLACK);
					
					
					//we have two different properties files to read. Properties files specified in dbPropertiesItems are
					//property files that contain only the database driver and database URL. There is no user information in these properties
					//Properties files specified in userPropertiesItems are properties files that  contain user credentials. These properties files contain
					//only username and password. The user must select the correct properties files that will match the credentials that they are
					//entering via the UI.
					
					try
					{
						// open and read properties file
						//String dbPropertiesFile = (String) dbPropertiesComboBox.getSelectedItem(); //get the chosen file name from the dropdown options
						String dbPropertiesFile = "operationslog.properties";
						
						Properties dbProperties = new Properties();
						
						FileInputStream dbInputStream = new FileInputStream(dbPropertiesFile); //get the data of the file that's chosen
						dbProperties.load(dbInputStream); //load the data
						dbInputStream.close(); //close the file
						
						//do the same thing for the users
						//String userPropertiesFile = (String) userPropertiesComboBox.getSelectedItem();
						String userPropertiesFile = "theaccountant.properties";
						
						Properties userProperties = new Properties();
						
						FileInputStream userInputStream = new FileInputStream(userPropertiesFile);
						userProperties.load(userInputStream);
						userInputStream.close();
						  
						 // set the DataSource object
						MysqlDataSource dataSource = new MysqlDataSource();
						dataSource.setUrl(dbProperties.getProperty("MYSQL_DB_URL"));
						  
						 // match username and password with properties file values
						boolean usernameMatch = false;
						 // if (input from GUI for username equals the username property in the selected properties file) {
						if(usernameText.getText().equals(userProperties.getProperty("MYSQL_DB_USERNAME")))
						{
							usernameMatch = true;
						}
						 //   usernameMatch = true;    //new NoMatchExeption("No Match on User Name");
						 // }
						 
						 // Note that a password field cannot be simply cast to a String type or what you'll have as it's value will be the
						 // masking characters. Normal text field input from GUIs and properties files can be converted in this manner
						 // that underlies the masking characters
						boolean passwordMatch = new String(passwordText.getPassword()).equals(userProperties.getProperty("MYSQL_DB_PASSWORD"));
						
						 // to enhance the output message, use the staus of usernameMatch and password
						boolean userCredentialsOK = usernameMatch && passwordMatch;
						 if (userCredentialsOK){
						     // set DataSource parameter values
							 dataSource.setUser(userProperties.getProperty("MYSQL_DB_USERNAME"));
							 dataSource.setPassword(userProperties.getProperty("MYSQL_DB_PASSWORD"));
						 
						     // get connection 
							 connect = dataSource.getConnection();
						     // update connection status
							 connectionStatusLabel.setText(dbProperties.getProperty("MYSQL_DB_URL"));
							 connectionStatusLabel.setBackground(Color.GREEN);
							 connectionStatusLabel.setForeground(Color.BLACK);
						 }
						  else {
						      // indicate no connection
							  connectionStatusLabel.setText("NO CONNECTION - Credentials Mismatch!");
							  connectionStatusLabel.setBackground(Color.RED);
							  connectionStatusLabel.setForeground(Color.BLACK);
						 }
					} // end try
					catch (SQLException e)
					{
						JOptionPane.showMessageDialog(null, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
					}// end catch
					
				}//end try
				catch (IOException e)
				{
					JOptionPane.showMessageDialog(null, e.getMessage(), "Properties File error", JOptionPane.ERROR_MESSAGE);
				}//end catch
			}
		});
		
		/*****************************************
		   "Disconnect" Button
		*****************************************/
		disConnectButton.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent event)
			{
				try
				{
					//check if database is connected
					if(connect != null)
					{
						connect.close();
						connect = null;
					}
					
					//change the GUI
					connectionStatusLabel.setText("NO CONNECTION ESTABLISHED");
					connectionStatusLabel.setBackground(Color.RED);
					connectionStatusLabel.setForeground(Color.BLACK);
					
				}//end try
				catch(SQLException e)
				{
					JOptionPane.showMessageDialog(null, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
				}//end catch
				
			}
		});
		
		
		/*****************************************
		   "Clear Result Window" Button
		*****************************************/
		clearResultWindow.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent event)
			{
				//clears the results displayed in the window
				resultTable.setModel(Empty);
			}
		});
		
		/*****************************************
		   "Clear Query" Button
		*****************************************/
		clearCommandButton.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent event)
			{
				//clears the text displayed in the query window
				textCommand.setText("");
			}
		});
		
		
		/*****************************************
		   "Close Application" Button
		*****************************************/
		closeApp.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent event)
			{
				//Shuts down the application
				try
				{
					//check if database is connected
					if(connect != null)
					{
						connect.close();
						connect = null;
						
						//display status message when not connected
//						connectionStatusLabel.setText("No Connection Now");
//						
//						//change the display on the GUI
//						connectionStatusLabel.setBackground(Color.RED);
//						connectionStatusLabel.setForeground(Color.BLACK);
					}
				}
				catch(SQLException e)
				{
					JOptionPane.showMessageDialog(null, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
				}//end catch
				
				System.exit(0);			}
		});
		
		
		/*****************************************
		   "Execute" Button
		*****************************************/
		executeCommandButton.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent event)
			{
				try
				{
					if(connect == null)
					{
						JOptionPane.showMessageDialog(null, "Not Connected to Database", "Not Connected", JOptionPane.ERROR_MESSAGE);
					}
					
					//String command = textCommand.getText().trim().toUpperCase();
					String command = textCommand.getText().trim();
					//
					//If the command is to "SELECT"
					//if(command.startsWith("SELECT") || command.startsWith("("))
					if(command.toUpperCase().startsWith("SELECT") || command.startsWith("("))
					{
						tableModel = new ResultSetTableModel(connect, command);
						resultTable.setModel(tableModel);
						resultTable.selectAll();
					}
					else
					{
						tableModel = new ResultSetTableModel(connect, null);
						int rowsAffected = tableModel.setUpdate(command);
						JOptionPane.showMessageDialog(null, "Successful Update..." + rowsAffected + " rows updated", "Successful Update", JOptionPane.INFORMATION_MESSAGE);
					}
				}
				//catch database error
				catch(SQLException e)
				{
					JOptionPane.showMessageDialog(null, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
				}
				catch (ClassNotFoundException NotFound)
				{
					JOptionPane.showMessageDialog(null, "MySQL driver not found", "Driver not found", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
	}
	
	
	/*****************************************
	   Center Frame from project 1
	*****************************************/
	
	public static void centerFrame(JFrame frame, int frameWidth, int frameHeight)
	{
		// create a Toolkit object
		Toolkit aToolkit = Toolkit.getDefaultToolkit();
		
		//create a Dimension object with user screen information
		Dimension screen = aToolkit.getScreenSize();
		
		//assign x, y position of upper-left corner of frame
		int xPositionOfFrame = (screen.width - frameWidth) / 2;
		int yPositionOfFrame = (screen.height - frameHeight) / 2;
		
		//method to center frame on user's screen
		frame.setBounds(xPositionOfFrame, yPositionOfFrame, frameWidth, frameHeight);
		
	} // end method

	
	/*****************************************
	   Main method
	*****************************************/
	public static void main(String[] args) 
	{
		// new JFrame
		JFrame frame = new JFrame ("SPECIALIZED ACCOUNTANT APPLICATION - (MJL - CNT 4714 - FALL 2026 - PROJECT 3)");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(new AccountantApp());
		frame.pack();
		
		int width = frame.getWidth();
		int height = frame.getHeight();
		
		frame.setLocationRelativeTo(null); 
		centerFrame(frame, width, height);
		
		frame.setBackground(Color.LIGHT_GRAY);
		
		frame.setVisible(true);
	}

}
