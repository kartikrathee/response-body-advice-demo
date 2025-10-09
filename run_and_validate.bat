@echo off
REM Batch script to build, test, and validate the Spring Boot ResponseBodyAdvice Demo project

setlocal enabledelayedexpansion

REM Color codes are not easily supported in batch, so we'll use simple text
set "INFO_PREFIX=[INFO]"
set "SUCCESS_PREFIX=[SUCCESS]"
set "WARNING_PREFIX=[WARNING]"
set "ERROR_PREFIX=[ERROR]"

echo.
echo ================================
echo  Spring Boot ResponseBodyAdvice Demo Project Validation
echo ================================
echo.

REM Check Java installation
echo %INFO_PREFIX% Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR_PREFIX% Java is not installed or not in PATH
    exit /b 1
)

REM Get Java version
for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION=%%g
    set JAVA_VERSION=!JAVA_VERSION:"=!
)
echo %SUCCESS_PREFIX% Java found: !JAVA_VERSION!

REM Check Maven installation
echo %INFO_PREFIX% Checking Maven installation...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR_PREFIX% Maven is not installed or not in PATH
    exit /b 1
)

for /f "tokens=*" %%i in ('mvn -version 2^>^&1 ^| findstr "Apache Maven"') do (
    echo %SUCCESS_PREFIX% Maven found: %%i
)

REM Validate project structure
echo %INFO_PREFIX% Validating project structure...

if not exist "pom.xml" (
    echo %ERROR_PREFIX% Required file missing: pom.xml
    exit /b 1
)

if not exist "src\main\java\com\example\Application.java" (
    echo %ERROR_PREFIX% Required file missing: src\main\java\com\example\Application.java
    exit /b 1
)

if not exist "src\test\java\com\example\ApplicationTest.java" (
    echo %ERROR_PREFIX% Required file missing: src\test\java\com\example\ApplicationTest.java
    exit /b 1
)

REM Check for ResponseBodyAdvice implementation
findstr /c:"ResponseBodyAdvice" src\main\java\com\example\Application.java >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR_PREFIX% ResponseBodyAdvice implementation not found in Application.java
    exit /b 1
)
echo %SUCCESS_PREFIX% ResponseBodyAdvice implementation found

REM Check for ApiResponse class
findstr /c:"class ApiResponse" src\main\java\com\example\Application.java >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR_PREFIX% ApiResponse class not found in Application.java
    exit /b 1
)
echo %SUCCESS_PREFIX% ApiResponse class found

echo %SUCCESS_PREFIX% Project structure validation passed

REM Clean project
echo %INFO_PREFIX% Cleaning project...
mvn clean >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR_PREFIX% Project cleaning failed
    exit /b 1
)
echo %SUCCESS_PREFIX% Project cleaned successfully

REM Check dependencies
echo %INFO_PREFIX% Checking project dependencies...
mvn dependency:resolve -q >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR_PREFIX% Dependency resolution failed
    exit /b 1
)
echo %SUCCESS_PREFIX% All dependencies resolved successfully

REM Verify key dependencies
echo %INFO_PREFIX% Verifying key dependencies...
mvn dependency:list -q | findstr "spring-boot-starter-web" >nul 2>&1
if %errorlevel% equ 0 (
    echo %SUCCESS_PREFIX% Spring Boot Web starter found
) else (
    echo %WARNING_PREFIX% Spring Boot Web starter not found
)

mvn dependency:list -q | findstr "spring-boot-starter-test" >nul 2>&1
if %errorlevel% equ 0 (
    echo %SUCCESS_PREFIX% Spring Boot Test starter found
) else (
    echo %WARNING_PREFIX% Spring Boot Test starter not found
)

mvn dependency:list -q | findstr "jackson-databind" >nul 2>&1
if %errorlevel% equ 0 (
    echo %SUCCESS_PREFIX% Jackson databind found
) else (
    echo %WARNING_PREFIX% Jackson databind not found
)

REM Build project
echo %INFO_PREFIX% Building project...
mvn compile -q >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR_PREFIX% Project compilation failed
    exit /b 1
)
echo %SUCCESS_PREFIX% Project compiled successfully

REM Validate endpoints
echo %INFO_PREFIX% Validating REST endpoints in source code...
set /a endpoints_found=0

findstr /c:"@GetMapping.*users" src\main\java\com\example\Application.java >nul 2>&1
if %errorlevel% equ 0 (
    echo %SUCCESS_PREFIX% User endpoints found
    set /a endpoints_found+=1
)

findstr /c:"@GetMapping.*products" src\main\java\com\example\Application.java >nul 2>&1
if %errorlevel% equ 0 (
    echo %SUCCESS_PREFIX% Product endpoints found
    set /a endpoints_found+=1
)

findstr /c:"@GetMapping.*status" src\main\java\com\example\Application.java >nul 2>&1
if %errorlevel% equ 0 (
    echo %SUCCESS_PREFIX% Status endpoint found
    set /a endpoints_found+=1
)

if !endpoints_found! gtr 0 (
    echo %SUCCESS_PREFIX% Found !endpoints_found! endpoint groups
) else (
    echo %WARNING_PREFIX% No REST endpoints found
)

REM Run tests
echo %INFO_PREFIX% Running tests...
mvn test -q > test_output.log 2>&1
if %errorlevel% neq 0 (
    echo %ERROR_PREFIX% Tests failed
    echo Test output:
    type test_output.log
    exit /b 1
)

echo %SUCCESS_PREFIX% All tests passed

REM Show test summary
if exist "target\surefire-reports\TEST-*.xml" (
    echo %SUCCESS_PREFIX% Test reports generated
    for %%f in (target\surefire-reports\TEST-*.xml) do (
        echo %SUCCESS_PREFIX% Test report: %%~nxf
    )
)

REM Test application packaging
echo %INFO_PREFIX% Testing application startup...
mvn package -q -DskipTests > package_output.log 2>&1
if %errorlevel% neq 0 (
    echo %WARNING_PREFIX% Application packaging failed
    echo Package output:
    type package_output.log
) else (
    echo %SUCCESS_PREFIX% Application packaging successful
    if exist "target\response-body-advice-demo-1.0.0.jar" (
        echo %SUCCESS_PREFIX% JAR file created successfully
    ) else (
        echo %WARNING_PREFIX% JAR file not found in expected location
    )
)

REM Generate report
echo %INFO_PREFIX% Generating validation report...
echo Project Validation Report > validation_report.txt
echo ========================= >> validation_report.txt
echo Date: %date% %time% >> validation_report.txt
echo Project: Spring Boot ResponseBodyAdvice Demo >> validation_report.txt
echo Artifact ID: response-body-advice-demo >> validation_report.txt
echo. >> validation_report.txt

echo Maven Version: >> validation_report.txt
mvn -version >> validation_report.txt 2>&1
echo. >> validation_report.txt

echo Java Version: >> validation_report.txt
java -version >> validation_report.txt 2>&1
echo. >> validation_report.txt

echo Project Dependencies: >> validation_report.txt
mvn dependency:list -q >> validation_report.txt 2>&1
echo. >> validation_report.txt

echo ResponseBodyAdvice Implementation Status: >> validation_report.txt
findstr /c:"ResponseWrapperAdvice" src\main\java\com\example\Application.java >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ ResponseWrapperAdvice class found >> validation_report.txt
) else (
    echo ✗ ResponseWrapperAdvice class not found >> validation_report.txt
)

findstr /c:"beforeBodyWrite" src\main\java\com\example\Application.java >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ beforeBodyWrite method implemented >> validation_report.txt
) else (
    echo ✗ beforeBodyWrite method not found >> validation_report.txt
)

findstr /c:"supports" src\main\java\com\example\Application.java >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ supports method implemented >> validation_report.txt
) else (
    echo ✗ supports method not found >> validation_report.txt
)

echo %SUCCESS_PREFIX% Report generated: validation_report.txt

REM Cleanup
echo %INFO_PREFIX% Cleaning up temporary files...
if exist test_output.log del test_output.log
if exist package_output.log del package_output.log
echo %SUCCESS_PREFIX% Cleanup completed

echo.
echo %SUCCESS_PREFIX% All validations passed successfully!
echo %INFO_PREFIX% The ResponseBodyAdvice implementation is ready for demonstration.
echo.

pause
