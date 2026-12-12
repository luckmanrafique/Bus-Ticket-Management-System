BUS TICKET MANAGEMENT SYSTEM

Needs: Java 17 or newer, and MySQL/MariaDB (XAMPP works).

First-time setup
1. Put mysql-connector-j-8.3.0.jar in the "lib" folder. If you have built this
   project in IntelliJ before, run.bat copies it for you. Otherwise download:
   https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar
2. Start MySQL in XAMPP.
3. Double-click run.bat (or run: java -jar BusTicketSystem.jar).
   The database and tables are created automatically. If there is no admin,
   the program asks you to create one.

Different database login: create db.properties next to the JAR with
   db.server=jdbc:mysql://localhost:3306/
   db.name=bus_ticket_db
   db.user=root
   db.password=

PDF tickets are saved in the "generated_tickets" folder.

Source code is in "source". To build a single JAR that includes the MySQL
driver, open it in IntelliJ and run Maven > package (needs internet once).
