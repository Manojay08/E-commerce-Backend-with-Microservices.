# Step-by-Step Setup Guide - E-Commerce Platform

## ⚠️ Before You Start

**Time Required**: 30-45 minutes for first-time setup
**Skill Level**: Beginner-friendly (we'll guide you through everything!)

---

## Step 1: Install Prerequisites (One-Time Setup)

### A. Install Java 17

**Windows:**
1. Download from: https://adoptium.net/temurin/releases/?version=17
2. Choose Windows x64 MSI installer
3. Run installer, click "Next" through everything
4. Verify: Open Command Prompt and type:
```cmd
java -version
```
Should show version 17.x.x

**Mac:**
```bash
brew install openjdk@17
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install openjdk-17-jdk
java -version
```

---

### B. Install Maven

**Windows:**
1. Download from: https://maven.apache.org/download.cgi
2. Extract to `C:\Program Files\Maven`
3. Add to PATH:
   - Search "Environment Variables" → Edit System Environment Variables
   - System Variables → Path → New → `C:\Program Files\Maven\bin`
4. Verify:
```cmd
mvn -version
```

**Mac:**
```bash
brew install maven
mvn -version
```

**Linux:**
```bash
sudo apt install maven
mvn -version
```

---

### C. Install Node.js 18+

**All Platforms:**
1. Download from: https://nodejs.org/ (get LTS version)
2. Run installer
3. Verify:
```bash
node --version
npm --version
```

---

### D. Install Docker Desktop

**Windows/Mac:**
1. Download: https://www.docker.com/products/docker-desktop
2. Run installer
3. Restart computer if prompted
4. Open Docker Desktop (it should start automatically)
5. Verify:
```bash
docker --version
docker-compose --version
```

**Linux:**
```bash
# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Install Docker Compose
sudo apt install docker-compose

# Add your user to docker group (to avoid using sudo)
sudo usermod -aG docker $USER
# Log out and log back in

# Verify
docker --version
docker-compose --version
```

---

## Step 2: Get Stripe API Keys (Required for Payments)

1. Go to https://stripe.com
2. Click "Sign up" (it's free for testing)
3. After signing up, go to: https://dashboard.stripe.com/test/apikeys
4. Copy these two keys:
   - **Publishable key** (starts with `pk_test_`)
   - **Secret key** (starts with `sk_test_`) - Click "Reveal test key"

Keep these somewhere safe - you'll need them in Step 4!

---

## Step 3: Download and Extract the Project

1. Download the `ecommerce-platform` folder
2. Extract it to a location like:
   - Windows: `C:\Projects\ecommerce-platform`
   - Mac/Linux: `~/Projects/ecommerce-platform`

3. Open a terminal in this directory:
   - **Windows**: Right-click the folder → "Open in Terminal" or "Open PowerShell window here"
   - **Mac**: Right-click → "New Terminal at Folder"
   - **Linux**: Right-click → "Open in Terminal"

---

## Step 4: Configure Environment Variables

1. In the project folder, find the file `.env.example`
2. Copy it and rename to `.env`:

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
```

**Mac/Linux:**
```bash
cp .env.example .env
```

3. Open `.env` in any text editor (Notepad, VS Code, etc.)
4. Update these lines with your Stripe keys from Step 2:
```env
STRIPE_SECRET_KEY=sk_test_YOUR_KEY_HERE
STRIPE_PUBLISHABLE_KEY=pk_test_YOUR_KEY_HERE
```

5. Save the file

---

## Step 5: Start the Project

### Option A: Automatic Setup (Recommended for beginners)

**Mac/Linux:**
```bash
chmod +x setup.sh
./setup.sh
```
Choose option 4 when prompted.

**Windows:**
Skip to Option B (Windows doesn't support .sh scripts easily)

---

### Option B: Manual Setup (Works on all platforms)

Follow these commands **in order**:

#### 1. Start Infrastructure Services

```bash
docker-compose up -d mysql elasticsearch redis
```

**What this does:** Starts MySQL (database), Elasticsearch (search), and Redis (caching)

**Wait 30-60 seconds** for services to start. You can check status:
```bash
docker-compose ps
```

All services should show "Up" or "healthy"

---

#### 2. Build Backend Services

```bash
cd backend
mvn clean install -DskipTests
```

**What this does:** Compiles all Java microservices
**Time:** 5-10 minutes (first time only)
**What to expect:** You'll see lots of text scrolling. Wait for "BUILD SUCCESS"

If you see "BUILD SUCCESS" - great! Continue.
If you see "BUILD FAILURE" - check the error message (usually a missing dependency or Java version issue)

---

#### 3. Start Backend Services

```bash
cd ..
docker-compose up -d
```

**What this does:** Starts all microservices in Docker containers
**Wait:** 60-90 seconds for all services to start

Check if everything is running:
```bash
docker-compose ps
```

You should see these services "Up":
- mysql
- elasticsearch
- redis
- api-gateway
- product-service
- cart-service
- order-service
- user-service

---

#### 4. Setup Frontend

```bash
cd frontend/ecommerce-ui
npm install
```

**Time:** 2-3 minutes
**What this does:** Downloads all React dependencies

---

#### 5. Start Frontend

```bash
npm run dev
```

**What this does:** Starts the React development server

You should see:
```
  ➜  Local:   http://localhost:3000/
```

---

## Step 6: Access the Application

### Open your browser and go to:
- **Frontend**: http://localhost:3000 ← **This is your app!**
- **API Gateway**: http://localhost:8080
- **Service Dashboard**: http://localhost:8761

---

## Step 7: Test It's Working

1. Open http://localhost:3000
2. You should see the e-commerce homepage
3. Try searching for products (initially empty, that's OK)
4. The search bar should work

---

## 🎉 Success! What Now?

### Add Sample Products

Open a new terminal (keep frontend running) and run:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "sku": "LAP001",
    "description": "High-performance laptop",
    "price": 999.99,
    "stockQuantity": 50,
    "category": "Electronics",
    "tags": ["computers", "electronics"],
    "active": true
  }'
```

**Windows (PowerShell):**
```powershell
$body = @{
    name = "Laptop"
    sku = "LAP001"
    description = "High-performance laptop"
    price = 999.99
    stockQuantity = 50
    category = "Electronics"
    tags = @("computers", "electronics")
    active = $true
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/products" -Body $body -ContentType "application/json"
```

Refresh http://localhost:3000 and you should see the product!

---

## 🛠️ Common Issues & Solutions

### Issue 1: "Port 8080 is already in use"
**Solution:**
```bash
# Find what's using the port
# Windows:
netstat -ano | findstr :8080

# Mac/Linux:
lsof -i :8080

# Kill that process or change the port in docker-compose.yml
```

---

### Issue 2: Docker services won't start
**Solution:**
```bash
# Stop everything
docker-compose down

# Remove volumes (fresh start)
docker-compose down -v

# Start again
docker-compose up -d
```

---

### Issue 3: "Cannot connect to Docker daemon"
**Solution:**
- Make sure Docker Desktop is running
- Windows: Check system tray for Docker icon
- Mac: Check menu bar for Docker icon
- Linux: Run `sudo systemctl start docker`

---

### Issue 4: Maven build fails
**Solution:**
```bash
# Clear Maven cache
rm -rf ~/.m2/repository  # Mac/Linux
rmdir /s %USERPROFILE%\.m2\repository  # Windows

# Try again
mvn clean install -DskipTests
```

---

### Issue 5: Frontend won't start - "Module not found"
**Solution:**
```bash
cd frontend/ecommerce-ui

# Delete old dependencies
rm -rf node_modules package-lock.json

# Reinstall
npm install

# Try again
npm run dev
```

---

### Issue 6: Elasticsearch won't start (Linux)
**Solution:**
```bash
# Increase virtual memory
sudo sysctl -w vm.max_map_count=262144

# Make it permanent
echo "vm.max_map_count=262144" | sudo tee -a /etc/sysctl.conf
```

---

## 🔄 Daily Development Workflow

### Starting the Project
```bash
# 1. Start Docker Desktop (Windows/Mac)

# 2. Start all services
docker-compose up -d

# 3. Start frontend
cd frontend/ecommerce-ui
npm run dev
```

### Stopping the Project
```bash
# Stop frontend: Press Ctrl+C in the terminal

# Stop backend services
docker-compose down
```

### Viewing Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f product-service
```

---

## 📝 Next Steps

1. **Add more products** using the API (see examples above)
2. **Explore the code**:
   - Backend: `backend/product-service/src/main/java/`
   - Frontend: `frontend/ecommerce-ui/src/`
3. **Make changes** and see them live (frontend hot-reloads)
4. **Read the documentation**:
   - `README.md` - Overview
   - `PROJECT_OVERVIEW.md` - Technical details
   - `QUICKSTART.md` - Additional info

---

## 🆘 Still Having Issues?

### Check Service Health
```bash
# Backend health
curl http://localhost:8080/actuator/health

# Elasticsearch
curl http://localhost:9200

# MySQL
docker exec -it ecommerce-mysql mysql -uroot -proot123 -e "SHOW DATABASES;"
```

### Get Help
1. Check the logs: `docker-compose logs -f`
2. Verify all prerequisites are installed correctly
3. Make sure Docker Desktop is running
4. Try stopping everything and starting fresh:
   ```bash
   docker-compose down -v
   docker-compose up -d
   ```

---

## ✅ Setup Checklist

Before asking for help, verify:
- [ ] Java 17 installed (`java -version`)
- [ ] Maven installed (`mvn -version`)
- [ ] Node.js 18+ installed (`node --version`)
- [ ] Docker running (`docker ps` works)
- [ ] `.env` file created with Stripe keys
- [ ] All services showing "Up" in `docker-compose ps`
- [ ] Frontend running on http://localhost:3000

---

**Congratulations! Your e-commerce platform is now running! 🎉**
