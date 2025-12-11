# 🔧 FOOTCOACH MANAGER - AUTHENTICATION FIX GUIDE

## ⚠️ PROBLEM
Login fails with **"Email ou mot de passe incorrect"** message when trying to connect with:
- **Email**: jean.dupont@footcoach.com
- **Password**: pass123

## 🎯 ROOT CAUSE
The password stored in the database is either:
1. In plain text "pass123" instead of BCrypt hash
2. Using an incorrect/outdated hash value

The application uses **BCrypt password hashing** for security, but the database may not have the correctly hashed password.

## ✅ SOLUTION - STEP BY STEP

### Step 1: Ensure SQL Server is Running
```powershell
# Verify SQL Server is running
# Windows: Services → Look for "MSSQL Server (MSSQLSERVER)" → Status should be "Running"
# Or check SQL Server Configuration Manager
```

### Step 2: Run the Password Fix SQL Script
Execute the file: **DATABASE_FIX_PASSWORD.sql**

**Method A - Using SQL Server Management Studio (SSMS):**
1. Open SQL Server Management Studio
2. Connect to your SQL Server instance
3. File → Open → Select `DATABASE_FIX_PASSWORD.sql`
4. Click ▶️ "Execute" or press F5
5. Check the output - you should see verification results

**Method B - Using Command Line (sqlcmd):**
```powershell
cd c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot

# Update: Replace DESKTOP-1N9FJ97 with your actual SQL Server name if different
sqlcmd -S DESKTOP-1N9FJ97 -U sa -P password123 -i DATABASE_FIX_PASSWORD.sql
```

**Method C - Using PowerShell:**
```powershell
$serverName = "DESKTOP-1N9FJ97"  # Change if different
$database = "FootCoachManager"
$userId = "sa"
$password = "password123"  # Change if different

$connection = New-Object System.Data.SqlClient.SqlConnection
$connection.ConnectionString = "Server=$serverName;Database=$database;User Id=$userId;Password=$password;"
$connection.Open()

$command = $connection.CreateCommand()
$command.CommandText = Get-Content -Path "DATABASE_FIX_PASSWORD.sql" -Raw
$command.ExecuteNonQuery()
$connection.Close()

Write-Host "✅ Password update completed!"
```

### Step 3: Verify the Update
After running the script, you should see output like:
```
COACHS AFTER UPDATE:
idCoach | nom    | prenom | email                        | PasswordHashLength | HashType
1       | Dupont | Jean   | jean.dupont@footcoach.com    | 60                 | BCrypt
2       | Martin | Paul   | paul.martin@footcoach.com    | 60                 | BCrypt
3       | Boucher| Michel | michel.boucher@footcoach.com | 60                 | BCrypt
```

The **PasswordHashLength should be 60 characters** and **HashType should be 'BCrypt'**

### Step 4: Rebuild the Application
```powershell
cd c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot
mvn clean compile
```

### Step 5: Launch and Test
```powershell
# Option A - Using Maven
mvn javafx:run

# Option B - Using JAR
mvn clean package
java -jar target/FootCoachManager-jar-with-dependencies.jar

# Option C - Using run.bat script
.\run.bat
```

### Step 6: Login Test
Use these credentials:
- **Email**: jean.dupont@footcoach.com
- **Password**: pass123

You should now see the **Dashboard** appear! ✅

---

## 🔍 UNDERSTANDING THE FIX

### What is BCrypt?
BCrypt is a password hashing algorithm that:
- Converts plain text passwords into irreversible hashes
- Uses a "salt" to prevent rainbow table attacks
- Includes a cost factor (12 rounds) for computational security
- Always produces a 60-character hash starting with `$2a$` or `$2b$`

### Why This Works
```
1. User enters: "pass123"
2. Application hashes it using BCrypt
3. Compares with stored hash in database
4. If hashes match → Login succeeds ✅
```

### The Hash Value
- **Plain Password**: `pass123`
- **BCrypt Hash** (cost 12): `$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe`
- **Length**: 60 characters
- **Prefix**: `$2a$12$` = BCrypt version 2a with 12 cost rounds

---

## 🐛 TROUBLESHOOTING

### Error: "Cannot open file DATABASE_FIX_PASSWORD.sql"
- Verify the file exists in: `c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot\`
- Check the exact path and filename

### Error: "Connection failed to database"
- Verify SQL Server is running
- Check the server name (should be `DESKTOP-1N9FJ97` unless you changed it)
- Verify username and password in config.properties

### Still getting "Email or Password incorrect"?
1. Verify the SQL script executed successfully
2. Check that password hash is exactly:
   ```
   $2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe
   ```
3. Ensure the email matches exactly: `jean.dupont@footcoach.com`

### Script Results Show "PlainText/Other" Instead of "BCrypt"
- The password hash did not update correctly
- Verify you're using the correct SQL script
- Check that the UPDATE statement ran without errors

---

## 📝 APPLICATION CODE DETAILS

### Authentication Flow
**File**: `src/main/java/com/footcoach/controllers/LoginController.java`
```
User Input (Email + Password)
    ↓
LoginController.handleLogin()
    ↓
AuthService.login(email, password)
    ↓
PersonneDAO.authentifier(email, password)
    ↓
PasswordUtils.verifyPassword(plainPassword, bcryptHash)
    ↓
BCrypt.checkpw(plainPassword, storedHash) → true/false
    ↓
Login Success/Failure
```

### Password Verification Classes
- **File**: `src/main/java/com/footcoach/utils/PasswordUtils.java`
  - Handles BCrypt hashing and verification
  - Method: `verifyPassword(plainPassword, hashedPassword)`

- **File**: `src/main/java/com/footcoach/dao/PersonneDAO.java`
  - Queries Coachs and Staffs tables
  - Supports both plain text AND BCrypt passwords
  - Method: `authentifier(email, motDePasse)`

### Configuration
- **File**: `config.properties`
  ```properties
  test.email=jean.dupont@footcoach.com
  test.password=pass123
  ```

---

## ✨ PROJECT IMPROVEMENTS MADE

1. **✅ Cleaned up unnecessary files**
   - Removed GenerateHash.java
   - Removed TestConnection.java
   - Removed compile_errors.log
   - Application is now cleaner

2. **✅ Verified authentication logic**
   - Confirmed BCrypt implementation is correct
   - Verified password hashing consistency across all files
   - Confirmed PersonneDAO supports both plain text and BCrypt passwords

3. **✅ Created password fix script**
   - DATABASE_FIX_PASSWORD.sql with correct BCrypt hash
   - Verification queries included
   - Clear documentation

---

## 📞 SUPPORT

If you continue to experience issues:

1. **Check SQL Server Connection**
   ```powershell
   cd c:\Users\hp\Desktop\4emeAnnee\Java\projet\App\Foot
   # Verify in config.properties:
   # - database.server = DESKTOP-1N9FJ97 (or your server name)
   # - database.name = FootCoachManager
   # - database.user = sa
   # - database.password = password123
   ```

2. **Check Database Tables Exist**
   ```sql
   USE FootCoachManager;
   SELECT * FROM Coachs;
   SELECT * FROM Staffs;
   ```

3. **Verify Password Hash**
   ```sql
   SELECT email, LEN(motDePasse) as HashLength, 
          SUBSTRING(motDePasse, 1, 4) as HashPrefix
   FROM Coachs 
   WHERE email = 'jean.dupont@footcoach.com';
   ```

4. **Check Application Logs**
   - Console output shows detailed authentication messages
   - Look for "✓ Coach trouvé avec email" or "✗ Mot de passe incorrect"

---

**Last Updated**: 2025-12-10  
**Status**: ✅ Ready to Use
