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

## AndresFormat (phone) assumption

- Accepted formats: `10 digits` or `+countryCode` + `10 digits`
- Current normalization removes spaces, dashes, and parentheses before validation
- Regex in use (after normalization): `^(\\+\\d{1,3})?\\d{10}$`
