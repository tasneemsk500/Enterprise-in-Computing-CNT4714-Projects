# Enterprise-in-Computing-CNT4714-Projects
CNT 4714 Fall 2026 projects 1-4

# CNT 4714 Enterprise Computing Projects, Fall 2026, University of Central Florida.

Author: Tasneem Shahnewaz Khan

## Projects

### Project 1: Nile.Com Shopping Cart
A Java Swing desktop application that simulates an online shopping cart. Users search for items, add them to a cart and check out.
Folder: Khan_Tasneem_Shahnewaz_CNT4714_Project1

### Project 2: Multithreaded Banking Simulator
A Java simulation of five kinds of cooperating threads (depositors, withdrawal agents, transfer agents, an internal auditor and a US Treasury agent) working on two shared bank accounts. It uses ReentrantLock instead of the synchronized keyword, and a fixed thread pool to manage the threads.
Folder: Khan_Tasneem_Shahnewaz_CNT4714_Project2

### Project 3: Two-Tier Client-Server Database Application
A Java Swing client that connects to a MySQL database over JDBC, runs SQL commands and shows the results in a table (SQLClientApp). A separate AccountantApp reads the operations log. Connection settings come from properties files through MysqlDataSource.
Folder: Khan_Tasneem_Shahnewaz_CNT4714_Project3

### Project 4: Three-Tier Enterprise Web Application
A web application with a browser front end, Java servlets and JSP pages on Apache Tomcat 11, and a MySQL back end.
- A login page checks credentials against a separate credentials database and sends each user to the page for their role.
- Root users can run any SQL command, client users can only run queries, and accountant users run reports through stored procedures with CallableStatement.
- A business rule updates supplier status automatically when shipments with large quantities are inserted or updated.
Folder: Khan_Tasneem_Shahnewaz_CNT4714_Project4

## Technologies
Java, Java Swing, JDBC, MySQL, Jakarta Servlets, JSP, HTML/CSS, Apache Tomcat 11, Eclipse

## Notes
Database configuration files (*.properties) are not included because they contain credentials. To run the projects you need your own MySQL server, the MySQL Connector/J driver, and properties files with your own connection details.

These are my own coursework. Please do not copy them for your own course submissions.
