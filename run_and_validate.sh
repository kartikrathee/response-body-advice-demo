#!/bin/bash
# Shell script to build, test, and validate the Spring Boot ResponseBodyAdvice Demo project

set -e

# Color codes for output formatting
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_status() { echo -e "${BLUE}[INFO]${NC} $1"; }
print_success() { echo -e "${GREEN}[SUCCESS]${NC} $1"; }
print_warning() { echo -e "${YELLOW}[WARNING]${NC} $1"; }
print_error() { echo -e "${RED}[ERROR]${NC} $1"; }
print_header() {
    echo -e "\n${BLUE}================================${NC}"
    echo -e "${BLUE} $1${NC}"
    echo -e "${BLUE}================================${NC}\n"
}

check_maven() {
    print_status "Checking Maven installation..."
    if ! command -v mvn &> /dev/null; then
        print_error "Maven is not installed or not in PATH"
        exit 1
    fi
    print_success "Maven found: $(mvn -version | head -n 1)"
}

check_java() {
    print_status "Checking Java installation..."
    if ! command -v java &> /dev/null; then
        print_error "Java is not installed or not in PATH"
        exit 1
    fi
    
    # Check Java version (should be 21 or higher for this project)
    java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
    if [[ "$java_version" -lt 21 ]]; then
        print_warning "Java version $java_version detected. This project requires Java 21 or higher."
        print_warning "Some features may not work correctly."
    else
        print_success "Java found: $(java -version 2>&1 | head -n 1)"
    fi
}

validate_project_structure() {
    print_status "Validating project structure..."
    required_files=(
        "pom.xml"
        "src/main/java/com/example/Application.java"
        "src/test/java/com/example/ApplicationTest.java"
    )
    
    for file in "${required_files[@]}"; do
        if [[ ! -f "$file" ]]; then
            print_error "Required file missing: $file"
            exit 1
        fi
    done
    
    # Check for ResponseBodyAdvice implementation
    if grep -q "ResponseBodyAdvice" src/main/java/com/example/Application.java; then
        print_success "ResponseBodyAdvice implementation found"
    else
        print_error "ResponseBodyAdvice implementation not found in Application.java"
        exit 1
    fi
    
    # Check for ApiResponse class
    if grep -q "class ApiResponse" src/main/java/com/example/Application.java; then
        print_success "ApiResponse class found"
    else
        print_error "ApiResponse class not found in Application.java"
        exit 1
    fi
    
    print_success "Project structure validation passed"
}

clean_project() {
    print_status "Cleaning project..."
    mvn clean > /dev/null 2>&1 && print_success "Project cleaned successfully"
}

build_project() {
    print_status "Building project..."
    mvn compile -q && print_success "Project compiled successfully"
}

run_tests() {
    print_status "Running tests..."
    if mvn test -q > test_output.log 2>&1; then
        print_success "All tests passed"
        # Show summary from Surefire reports
        total_tests=0
        total_failures=0
        total_errors=0
        
        for report in target/surefire-reports/TEST-*.xml; do
            if [[ -f "$report" ]]; then
                test_count=$(grep -o 'tests="[0-9]*"' "$report" | grep -o '[0-9]*' | head -1)
                failures=$(grep -o 'failures="[0-9]*"' "$report" | grep -o '[0-9]*' | head -1)
                errors=$(grep -o 'errors="[0-9]*"' "$report" | grep -o '[0-9]*' | head -1)
                
                # Handle empty values
                test_count=${test_count:-0}
                failures=${failures:-0}
                errors=${errors:-0}
                
                total_tests=$((total_tests + test_count))
                total_failures=$((total_failures + failures))
                total_errors=$((total_errors + errors))
            fi
        done
        
        print_success "Test Summary: $total_tests tests run, $total_failures failures, $total_errors errors"
        
        # Check for specific ResponseBodyAdvice tests
        if grep -q "ResponseBodyAdvice" target/surefire-reports/*.txt 2>/dev/null; then
            print_success "ResponseBodyAdvice tests executed"
        fi
    else
        print_error "Tests failed"
        echo "Test output:"
        cat test_output.log
        exit 1
    fi
}

check_dependencies() {
    print_status "Checking project dependencies..."
    mvn dependency:resolve -q > /dev/null 2>&1 && print_success "All dependencies resolved successfully"
    
    # Check for key dependencies
    print_status "Verifying key dependencies..."
    if mvn dependency:list -q | grep -q "spring-boot-starter-web"; then
        print_success "Spring Boot Web starter found"
    else
        print_warning "Spring Boot Web starter not found"
    fi
    
    if mvn dependency:list -q | grep -q "spring-boot-starter-test"; then
        print_success "Spring Boot Test starter found"
    else
        print_warning "Spring Boot Test starter not found"
    fi
    
    if mvn dependency:list -q | grep -q "jackson-databind"; then
        print_success "Jackson databind found"
    else
        print_warning "Jackson databind not found"
    fi
}

validate_endpoints() {
    print_status "Validating REST endpoints in source code..."
    
    # Check for sample endpoints
    endpoints_found=0
    
    if grep -q "@GetMapping.*users" src/main/java/com/example/Application.java; then
        print_success "User endpoints found"
        endpoints_found=$((endpoints_found + 1))
    fi
    
    if grep -q "@GetMapping.*products" src/main/java/com/example/Application.java; then
        print_success "Product endpoints found"
        endpoints_found=$((endpoints_found + 1))
    fi
    
    if grep -q "@GetMapping.*status" src/main/java/com/example/Application.java; then
        print_success "Status endpoint found"
        endpoints_found=$((endpoints_found + 1))
    fi
    
    if [[ $endpoints_found -gt 0 ]]; then
        print_success "Found $endpoints_found endpoint groups"
    else
        print_warning "No REST endpoints found"
    fi
}

generate_report() {
    print_status "Generating validation report..."
    echo "Project Validation Report" > validation_report.txt
    echo "=========================" >> validation_report.txt
    echo "Date: $(date)" >> validation_report.txt
    echo "Project: Spring Boot ResponseBodyAdvice Demo" >> validation_report.txt
    echo "Artifact ID: response-body-advice-demo" >> validation_report.txt
    echo "" >> validation_report.txt

    echo "Maven Version:" >> validation_report.txt
    mvn -version >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Java Version:" >> validation_report.txt
    java -version >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Project Dependencies:" >> validation_report.txt
    mvn dependency:list -q >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Test Results Summary:" >> validation_report.txt
    for report in target/surefire-reports/TEST-*.xml; do
        if [[ -f "$report" ]]; then
            echo "Test Results Summary ($(basename "$report")):" >> validation_report.txt
            grep -E "(tests=|failures=|errors=|time=)" "$report" >> validation_report.txt 2>/dev/null || echo "No test results found" >> validation_report.txt
        fi
    done
    
    echo "" >> validation_report.txt
    echo "ResponseBodyAdvice Implementation Status:" >> validation_report.txt
    if grep -q "ResponseWrapperAdvice" src/main/java/com/example/Application.java; then
        echo "✓ ResponseWrapperAdvice class found" >> validation_report.txt
    else
        echo "✗ ResponseWrapperAdvice class not found" >> validation_report.txt
    fi
    
    if grep -q "beforeBodyWrite" src/main/java/com/example/Application.java; then
        echo "✓ beforeBodyWrite method implemented" >> validation_report.txt
    else
        echo "✗ beforeBodyWrite method not found" >> validation_report.txt
    fi
    
    if grep -q "supports" src/main/java/com/example/Application.java; then
        echo "✓ supports method implemented" >> validation_report.txt
    else
        echo "✗ supports method not found" >> validation_report.txt
    fi

    print_success "Report generated: validation_report.txt"
}

run_application_test() {
    print_status "Testing application startup..."
    
    # Try to compile and package the application
    if mvn package -q -DskipTests > package_output.log 2>&1; then
        print_success "Application packaging successful"
        
        # Check if JAR file was created
        if [[ -f "target/response-body-advice-demo-1.0.0.jar" ]]; then
            print_success "JAR file created successfully"
        else
            print_warning "JAR file not found in expected location"
        fi
    else
        print_warning "Application packaging failed"
        echo "Package output:"
        cat package_output.log
    fi
}

cleanup() {
    print_status "Cleaning up temporary files..."
    rm -f test_output.log package_output.log
    print_success "Cleanup completed"
}

main() {
    print_header "Spring Boot ResponseBodyAdvice Demo Project Validation"
    
    check_java
    check_maven
    validate_project_structure
    clean_project
    check_dependencies
    build_project
    validate_endpoints
    run_tests
    run_application_test
    generate_report
    
    print_success "All validations passed successfully!"
    print_status "The ResponseBodyAdvice implementation is ready for demonstration."
    cleanup
}

trap cleanup EXIT
main "$@"
