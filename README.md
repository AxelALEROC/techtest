# Run in production
Remove-Item Env:\SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue

# Set environment variable
$env:SPRING_PROFILES_ACTIVE="prod"

# Run application
.\mvnw spring-boot:run

# Run in development
Remove-Item Env:\SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue

# Set environment variable
$env:SPRING_PROFILES_ACTIVE="dev"

# Run application
.\mvnw spring-boot:run