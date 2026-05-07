@echo off
echo =========================================
echo   TableTrek - Compile and Run
echo =========================================

REM Create output folder for compiled classes
if not exist "out" mkdir out

echo Compiling all Java files...

REM Compile everything with the JDBC driver in classpath
javac -cp "lib\mysql-connector.jar" -d out ^
    src\main\MainApp.java ^
    src\ui\LoginFrame.java ^
    src\ui\RegisterFrame.java ^
    src\ui\Dashboard.java ^
    src\ui\TableViewFrame.java ^
    src\ui\ReservationFrame.java ^
    src\ui\WaitlistFrame.java ^
    src\ui\AdminPanel.java ^
    src\dao\DBConnection.java ^
    src\dao\UserDAO.java ^
    src\dao\TableDAO.java ^
    src\dao\ReservationDAO.java ^
    src\dao\WaitlistDAO.java ^
    src\model\User.java ^
    src\model\Table.java ^
    src\model\Reservation.java ^
    src\model\Waitlist.java ^
    src\service\AuthService.java ^
    src\service\ReservationService.java ^
    src\service\TableService.java ^
    src\util\Validator.java

IF %ERRORLEVEL% NEQ 0 (
    echo.
    echo COMPILATION FAILED! Check errors above.
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo Starting TableTrek...
echo.

REM Run the application
java -cp "out;lib\mysql-connector.jar" main.MainApp

pause
