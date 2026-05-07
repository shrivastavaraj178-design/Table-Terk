#!/bin/bash

echo "========================================="
echo "  TableTrek - Compile and Run"
echo "========================================="

# Create output directory
mkdir -p out

echo "Compiling all Java files..."

# Compile with JDBC driver in classpath
javac -cp "lib/mysql-connector.jar" -d out \
    src/main/MainApp.java \
    src/ui/LoginFrame.java \
    src/ui/RegisterFrame.java \
    src/ui/Dashboard.java \
    src/ui/TableViewFrame.java \
    src/ui/ReservationFrame.java \
    src/ui/WaitlistFrame.java \
    src/ui/AdminPanel.java \
    src/dao/DBConnection.java \
    src/dao/UserDAO.java \
    src/dao/TableDAO.java \
    src/dao/ReservationDAO.java \
    src/dao/WaitlistDAO.java \
    src/model/User.java \
    src/model/Table.java \
    src/model/Reservation.java \
    src/model/Waitlist.java \
    src/service/AuthService.java \
    src/service/ReservationService.java \
    src/service/TableService.java \
    src/util/Validator.java

if [ $? -ne 0 ]; then
    echo ""
    echo "COMPILATION FAILED! Check errors above."
    exit 1
fi

echo ""
echo "Compilation successful!"
echo "Starting TableTrek..."
echo ""

# Run the application (Linux uses : as classpath separator)
java -cp "out:lib/mysql-connector.jar" main.MainApp
