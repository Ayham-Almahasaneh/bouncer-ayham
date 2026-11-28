@echo off
setlocal EnableExtensions EnableDelayedExpansion

REM =====================================================================
REM  WEA - Web Enterprise Application - Assignment 1 (Bouncer) - adapted from Lab 2 script by Paulo Sousa
REM  MariaDB version of the Lab control panel
REM  Place next to pom.xml (or one level above the project folder).
REM =====================================================================

REM --------------------- defaults (overridden by Configure) ---------------------
set "GLASSFISH_HOME=C:\Users\ayham\GlassFish_Server"
set "JDK_HOME=C:\Program Files\Java\jdk-21.0.12.1"
set "MAVEN_HOME=C:\Program Files\NetBeans-21\netbeans\java\maven"
set "MARIADB_HOME=C:\Program Files\MariaDB 11.4"
set "APP_NAME=bouncer-ayham"
set "APP_VERSION=1.0-SNAPSHOT"
set "DOMAIN_NAME=domain1"
set "CONTEXT_ROOT=bouncer-ayham"
set "HTTP_PORT=8080"
set "MARIADB_PORT=3306"
set "MARIADB_DB=cst8218"
set "APP_TITLE=Bouncer Game (Assignment 1 - MariaDB)"

call :resolve_env
if /i "%~1"=="--check" goto check_settings
if /i "%~1"=="--build" goto build_only

:menu
cls
echo.
echo  ================================================================
echo.
echo           Web Enterprise Application - Assignment 1 (Bouncer)
echo           GlassFish / Maven / MariaDB control panel
echo.
echo  ================================================================
echo.
echo   Project : !PROJECT_DIR!
echo   WAR     : !WAR_FILE!
echo   Domain  : !DOMAIN_NAME!   ^|  HTTP : !HTTP_PORT!   ^|  MariaDB : !MARIADB_PORT!
echo   GF home : !GLASSFISH_HOME!
echo   DB      : !MARIADB_DB!
echo.
echo  ----------------------------------------------------------------
echo   Progressive steps
echo  ----------------------------------------------------------------
echo     A  Configure paths and settings
echo     B  Build WAR                   (mvn clean package)
echo     C  Check MariaDB status
echo     D  Start GlassFish domain
echo     E  Undeploy application
echo     F  Deploy WAR to GlassFish
echo     G  Open app in browser
echo     H  Stop GlassFish domain
echo     I  (MariaDB is usually left running)
echo.
echo  ----------------------------------------------------------------
echo   One-shot
echo  ----------------------------------------------------------------
echo     J  FULL START   build + domain + undeploy + deploy + browser
echo     K  FULL STOP    undeploy + stop domain
echo.
echo  ----------------------------------------------------------------
echo     L  Show MariaDB verification commands
echo     Q  Quit
echo.
echo  ----------------------------------------------------------------
set "CHOICE="
set /p "CHOICE=  Choose [A-L / Q]: "
if not defined CHOICE goto menu

set "CHOICE=!CHOICE: =!"
set "C=!CHOICE:~0,1!"

if /i "!C!"=="A" goto do_configure
if /i "!C!"=="B" goto do_build
if /i "!C!"=="C" goto do_check_mariadb
if /i "!C!"=="D" goto do_start_domain
if /i "!C!"=="E" goto do_undeploy
if /i "!C!"=="F" goto do_deploy
if /i "!C!"=="G" goto do_open
if /i "!C!"=="H" goto do_stop_domain
if /i "!C!"=="I" goto do_mariadb_note
if /i "!C!"=="J" goto do_full_start
if /i "!C!"=="K" goto do_full_stop
if /i "!C!"=="L" goto do_show_sql
if /i "!C!"=="Q" goto do_exit

echo.
echo  Invalid choice. Press any key...
pause >nul
goto menu

REM ========================= CONFIGURE =========================
:do_configure
cls
echo.
echo  ================================================================
echo           CONFIGURATION  (Assignment 1 - MariaDB)
echo  ================================================================
echo.
echo  Press Enter to keep the current value shown in [brackets].
echo.
call :ask GLASSFISH_HOME "GlassFish install root"
call :ask JDK_HOME       "JDK home"
call :ask MAVEN_HOME     "Maven home"
call :ask MARIADB_HOME   "MariaDB install root (optional)"
call :ask APP_NAME       "App name (deploy name)"
call :ask APP_VERSION    "App version"
call :ask DOMAIN_NAME    "GlassFish domain name"
call :ask CONTEXT_ROOT   "Context root (no leading slash)"
call :ask HTTP_PORT      "HTTP port"
call :ask MARIADB_PORT   "MariaDB port"
call :ask MARIADB_DB     "MariaDB database name"
call :ask APP_TITLE      "Application title (menu header)"
echo.
call :resolve_env
echo  ----------------------------------------------------------------
echo  Settings applied.
echo  Project dir : !PROJECT_DIR!
echo  WAR file    : !WAR_FILE!
echo  asadmin     : !ASADMIN!
echo  ----------------------------------------------------------------
echo.
pause
goto menu

REM ask VAR "prompt"  - reads new value or keeps existing
:ask
set "ASK_VAR=%~1"
set "ASK_PROMPT=%~2"
call set "ASK_CUR=%%%ASK_VAR%%%"
set "ASK_NEW="
set /p "ASK_NEW=  !ASK_PROMPT! [!ASK_CUR!]: "
if defined ASK_NEW set "!ASK_VAR!=!ASK_NEW!"
exit /b 0

REM ========================= FULL START / STOP =========================
:do_full_start
echo.
echo  ========== FULL START (Assignment 1) ==========
call :check_mariadb
if errorlevel 1 (
    echo.
    echo  [WARN] MariaDB does not appear to be running on port !MARIADB_PORT!.
    echo         Start MariaDB service first, then re-run FULL START.
    echo         Typical Windows service name: MariaDB / MySQL
    goto after_action
)
call :build_war
if errorlevel 1 goto after_action
call :start_domain
if errorlevel 1 goto after_action
call :undeploy_all
call :deploy_war
if errorlevel 1 goto after_action
call :open_browser
echo.
echo  FULL START finished.
echo  Verify data with option L or in MySQL Client.
goto after_action

:do_full_stop
echo.
echo  ========== FULL STOP ==========
call :undeploy_all
call :stop_domain
echo.
echo  FULL STOP finished.
echo  MariaDB was left running (normal for development).
goto after_action

REM ========================= SINGLE ACTIONS =========================
:do_build
echo.
call :build_war
goto after_action

:do_start_domain
echo.
call :start_domain
goto after_action

:do_check_mariadb
echo.
call :check_mariadb
goto after_action

:do_undeploy
echo.
call :undeploy_all
goto after_action

:do_deploy
echo.
call :deploy_war
goto after_action

:do_open
echo.
call :open_browser
goto after_action

:do_stop_domain
echo.
call :stop_domain
goto after_action

:do_mariadb_note
echo.
echo  [MariaDB] MariaDB is normally managed as a Windows service.
echo            Start/Stop it from Services.msc or:
echo              net start MariaDB
echo              net stop MariaDB
echo            (Exact service name may vary: MariaDB, MySQL, etc.)
echo.
goto after_action

:do_show_sql
echo.
echo  ================================================================
echo   MariaDB verification commands (run in MySQL Client / HeidiSQL)
echo  ================================================================
echo.
echo    USE !MARIADB_DB!;
echo    SHOW TABLES;
echo    DESCRIBE bouncer;
echo    SELECT * FROM bouncer;
echo.
echo  Expected table: bouncer  (created automatically by EclipseLink
echo  when persistence.xml has schema-generation = create)
echo.
goto after_action

:do_exit
echo.
echo  Bye.
exit /b 0

:after_action
echo.
pause
goto menu

REM =====================================================================
REM  Subroutines
REM =====================================================================

:resolve_env
if defined JDK_HOME (
    if exist "!JDK_HOME!\bin\java.exe" set "JAVA_HOME=!JDK_HOME!"
)
if defined JAVA_HOME set "PATH=!JAVA_HOME!\bin;!PATH!"
if defined MAVEN_HOME (
    if exist "!MAVEN_HOME!\bin\mvn.cmd" set "PATH=!MAVEN_HOME!\bin;!PATH!"
)
if defined GLASSFISH_HOME (
    if exist "!GLASSFISH_HOME!\bin\asadmin.bat" set "PATH=!GLASSFISH_HOME!\bin;!PATH!"
)

set "MVN_CMD="
if defined MAVEN_HOME (
    if exist "!MAVEN_HOME!\bin\mvn.cmd" set "MVN_CMD=!MAVEN_HOME!\bin\mvn.cmd"
)
if not defined MVN_CMD (
    for /f "delims=" %%A in ('where mvn.cmd 2^>nul') do (
        if not defined MVN_CMD set "MVN_CMD=%%A"
    )
)

set "ASADMIN="
if defined GLASSFISH_HOME (
    if exist "!GLASSFISH_HOME!\bin\asadmin.bat" set "ASADMIN=!GLASSFISH_HOME!\bin\asadmin.bat"
    if not defined ASADMIN if exist "!GLASSFISH_HOME!\glassfish\bin\asadmin.bat" (
        set "ASADMIN=!GLASSFISH_HOME!\glassfish\bin\asadmin.bat"
    )
)
if not defined ASADMIN (
    for /f "delims=" %%A in ('where asadmin.bat 2^>nul') do (
        if not defined ASADMIN set "ASADMIN=%%A"
    )
)

set "DOMAINS_DIR="
if defined GLASSFISH_HOME (
    if exist "!GLASSFISH_HOME!\glassfish\domains" (
        set "DOMAINS_DIR=!GLASSFISH_HOME!\glassfish\domains"
    ) else if exist "!GLASSFISH_HOME!\domains" (
        set "DOMAINS_DIR=!GLASSFISH_HOME!\domains"
    )
)
set "SERVER_LOG="
if defined DOMAINS_DIR set "SERVER_LOG=!DOMAINS_DIR!\!DOMAIN_NAME!\logs\server.log"

set "PROJECT_DIR="
if exist "%~dp0pom.xml" (
    set "PROJECT_DIR=%~dp0"
) else if exist "%~dp0%APP_NAME%\pom.xml" (
    set "PROJECT_DIR=%~dp0%APP_NAME%\"
) else (
    set "PROJECT_DIR=%~dp0"
)
if not "!PROJECT_DIR:~-1!"=="\" set "PROJECT_DIR=!PROJECT_DIR!\"
set "WAR_FILE=!PROJECT_DIR!target\!APP_NAME!-!APP_VERSION!.war"
exit /b 0

:build_war
echo  [BUILD] mvn clean package...
where java >nul 2>&1
if errorlevel 1 (
    echo  [ERROR] java.exe not found.
    exit /b 1
)
if not defined MVN_CMD (
    echo  [ERROR] Maven not found. Set MAVEN_HOME via Configure.
    exit /b 1
)
if not exist "!PROJECT_DIR!pom.xml" (
    echo  [ERROR] pom.xml not found in "!PROJECT_DIR!"
    exit /b 1
)

REM Capture Maven output so we can detect common build errors
set "BUILD_LOG=!TEMP!\bouncer_build_!RANDOM!.log"
pushd "!PROJECT_DIR!"
call "!MVN_CMD!" -f pom.xml clean package > "!BUILD_LOG!" 2>&1
set "MVN_RESULT=!ERRORLEVEL!"
popd

REM Always show the Maven log so the student can see what happened
type "!BUILD_LOG!"

if not "!MVN_RESULT!"=="0" (
    echo.
    echo  [ERROR] Maven build failed. Exit code: !MVN_RESULT!
    echo.

    REM Detect the very common "cannot find symbol: class Bouncer" error
    findstr /i /c:"cannot find symbol" "!BUILD_LOG!" >nul 2>&1
    if not errorlevel 1 (
        findstr /i /c:"class Bouncer" "!BUILD_LOG!" >nul 2>&1
        if not errorlevel 1 (
            call :show_contact_import_help
        )
    )

    del "!BUILD_LOG!" >nul 2>&1
    exit /b 1
)

del "!BUILD_LOG!" >nul 2>&1

if not exist "!WAR_FILE!" (
    echo  [ERROR] WAR not found: !WAR_FILE!
    exit /b 1
)
echo          Build OK: !WAR_FILE!
exit /b 0

REM -----------------------------------------------------------------
REM  Helper: explain how to fix missing Bouncer / BouncerFacade
REM -----------------------------------------------------------------
:show_contact_import_help
echo  Check these imports in the class reported by Maven:
echo      import cst8218.alma0260.bouncergame.entity.Bouncer;
echo      import cst8218.alma0260.bouncergame.entity.BouncerFacade;
echo  Keep entity, game, presentation and service in their separate packages.
echo  Save the corrected file and run option B again.
exit /b 0
:check_mariadb
echo  [MariaDB] Checking port !MARIADB_PORT! ...
powershell -NoProfile -Command "try { $c = New-Object Net.Sockets.TcpClient('127.0.0.1', !MARIADB_PORT!); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if errorlevel 1 (
    echo  [ERROR] Nothing is listening on localhost:!MARIADB_PORT!.
    echo          Start the MariaDB / MySQL Windows service first.
    echo          Example:  net start MariaDB
    exit /b 1
)
echo          TCP port localhost:!MARIADB_PORT! is accepting connections.
exit /b 0

:start_domain
echo  [DOMAIN] Ensuring GlassFish domain "!DOMAIN_NAME!" is up...
if not defined ASADMIN (
    echo  [ERROR] asadmin not found. Set GLASSFISH_HOME via Configure.
    exit /b 1
)
call "!ASADMIN!" start-domain !DOMAIN_NAME! >nul 2>&1
set "DOMAIN_READY=0"
set /a WAIT_COUNT=0
:start_wait
if "!DOMAIN_READY!"=="1" goto start_ok
set /a WAIT_COUNT+=1
if !WAIT_COUNT! GTR 30 goto start_fail
call "!ASADMIN!" list-applications >nul 2>&1
if not errorlevel 1 (
    set "DOMAIN_READY=1"
    goto start_ok
)
echo          Waiting for admin on localhost:4848 ... !WAIT_COUNT!/30
timeout /t 2 >nul
goto start_wait
:start_fail
echo  [ERROR] Admin server on localhost:4848 not responding.
if defined SERVER_LOG echo          Log: !SERVER_LOG!
echo          Try: "!ASADMIN!" start-domain --verbose !DOMAIN_NAME!
exit /b 1
:start_ok
echo          Domain is up.
exit /b 0

:undeploy_all
echo  [UNDEPLOY] Removing previous deployments...
if not defined ASADMIN (
    echo  [ERROR] asadmin not found.
    exit /b 1
)
call "!ASADMIN!" list-applications >nul 2>&1
if errorlevel 1 (
    echo          Admin server not up - nothing to undeploy.
    exit /b 0
)
call "!ASADMIN!" undeploy !APP_NAME! >nul 2>&1
if not errorlevel 1 echo          Undeployed: !APP_NAME!
call "!ASADMIN!" undeploy !APP_NAME!-!APP_VERSION! >nul 2>&1
if not errorlevel 1 echo          Undeployed: !APP_NAME!-!APP_VERSION!
echo          Undeploy step done.
exit /b 0

:deploy_war
echo  [DEPLOY] Deploying !APP_NAME! ...
if not defined ASADMIN (
    echo  [ERROR] asadmin not found.
    exit /b 1
)
if not exist "!WAR_FILE!" (
    echo  [ERROR] WAR missing: !WAR_FILE!
    echo          Run Build first.
    exit /b 1
)
call "!ASADMIN!" list-applications >nul 2>&1
if errorlevel 1 (
    echo  [ERROR] Domain not running. Start domain or use FULL START.
    exit /b 1
)
call :check_mariadb
if errorlevel 1 (
    echo  [ERROR] MariaDB must be running before deploy.
    exit /b 1
)
call "!ASADMIN!" deploy --force=true --contextroot=!CONTEXT_ROOT! --name=!APP_NAME! "!WAR_FILE!"
set "DEPLOY_RESULT=!ERRORLEVEL!"
if not "!DEPLOY_RESULT!"=="0" (
    echo  [ERROR] Deploy failed. Exit code: !DEPLOY_RESULT!
    echo  Currently deployed:
    call "!ASADMIN!" list-applications
    if defined SERVER_LOG echo  Log: !SERVER_LOG!
    echo.
    echo  Common deploy failures:
    echo    - glassfish-resources.xml missing DOCTYPE
    echo    - datasource-classname must be com.mysql.cj.jdbc.MysqlDataSource
    echo    - persistence.xml missing schema-generation property
    echo    - MariaDB not running or wrong password in glassfish-resources.xml
    exit /b 1
)
echo          Deployed at /!CONTEXT_ROOT!
exit /b 0

:open_browser
set "APP_URL=http://localhost:!HTTP_PORT!/!CONTEXT_ROOT!/"
echo  [BROWSER] Opening !APP_URL!
start "" "!APP_URL!"
echo          Bouncer list : !APP_URL!faces/bouncer/bouncer/List.xhtml
echo          REST all     : !APP_URL!resources/cst8218.alma0260.bouncergame.entity.bouncer
echo          REST count   : !APP_URL!resources/cst8218.alma0260.bouncergame.entity.bouncer/count
exit /b 0

:stop_domain
echo  [DOMAIN] Stopping GlassFish domain "!DOMAIN_NAME!"...
if not defined ASADMIN (
    echo  [ERROR] asadmin not found.
    exit /b 1
)
call "!ASADMIN!" stop-domain !DOMAIN_NAME!
set "STOP_RESULT=!ERRORLEVEL!"
if "!STOP_RESULT!"=="0" (
    echo          Domain stopped.
) else (
    echo          stop-domain exit code !STOP_RESULT! - may already be stopped.
)
exit /b 0

:build_only
call :build_war
exit /b %errorlevel%

:check_settings
set "CHECK_RESULT=0"
for %%F in ("!JDK_HOME!\bin\java.exe" "!MVN_CMD!" "!ASADMIN!" "!MARIADB_HOME!\bin\mariadb.exe" "!PROJECT_DIR!pom.xml") do (
    if exist "%%~F" (
        echo [OK] %%~F
    ) else (
        echo [MISSING] %%~F
        set "CHECK_RESULT=1"
    )
)
echo Project: !PROJECT_DIR!
echo WAR: !WAR_FILE!
echo URL: http://localhost:!HTTP_PORT!/!CONTEXT_ROOT!/
exit /b !CHECK_RESULT!