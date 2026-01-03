# 🚀 GitHub Push Guide - Hotel Management System

## Complete Step-by-Step Instructions

---

## 📋 Prerequisites

### 1. Git Installed
✅ **Status:** Git 2.46.2 - Installed and ready!

### 2. GitHub Account
- If you don't have one: https://github.com/join
- If you have one: https://github.com/login

---

## 🎯 Quick Push (2 Options)

### **Option 1: Use the Automated Script (EASIEST)**

1. **Double-click:** `PUSH-TO-GITHUB.bat`
2. **Follow the prompts** - the script will:
   - Initialize git repository
   - Add all files
   - Create initial commit
   - Ask you to create GitHub repo
   - Push everything to GitHub

---

### **Option 2: Manual Steps (Full Control)**

Follow the detailed steps below ↓

---

## 📝 Detailed Manual Steps

### **Step 1: Create GitHub Repository**

1. **Go to:** https://github.com/new

2. **Fill in:**
   ```
   Repository name: hotel-management-system
   Description: JavaFX Hotel Management System with MySQL database
   ```

3. **Choose:**
   - ☑️ Public (recommended for portfolio)
   - OR
   - ☑️ Private (if you want to keep it private)

4. **IMPORTANT:**
   - ❌ Do NOT check "Add a README file"
   - ❌ Do NOT add .gitignore
   - ❌ Do NOT choose a license
   - (We already have these files!)

5. **Click:** "Create repository"

6. **Copy the repository URL** shown on the next page. It looks like:
   ```
   https://github.com/YOUR-USERNAME/hotel-management-system.git
   ```

---

### **Step 2: Initialize Git Locally**

Open Command Prompt in your project folder and run:

```bash
cd "C:\Users\hssan\OneDrive\Desktop\hotel management"

# Initialize git
git init

# Check status
git status
```

---

### **Step 3: Configure Git (First Time Only)**

If you haven't configured git before:

```bash
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"
```

Replace with your actual name and the email you use on GitHub.

---

### **Step 4: Add All Files**

```bash
# Add all files to staging
git add .

# Check what will be committed
git status
```

You should see all your files in green.

---

### **Step 5: Create Initial Commit**

```bash
git commit -m "Initial commit: Hotel Management System v1.0.0

- Complete JavaFX desktop application
- MySQL database integration
- MVC architecture with DAO pattern
- Bootstrap-inspired UI design
- Full CRUD operations for rooms, customers, and bookings
- Comprehensive documentation"
```

---

### **Step 6: Rename Branch to Main**

```bash
git branch -M main
```

---

### **Step 7: Add Remote Repository**

Replace `YOUR-USERNAME` with your actual GitHub username:

```bash
git remote add origin https://github.com/YOUR-USERNAME/hotel-management-system.git
```

---

### **Step 8: Push to GitHub**

```bash
git push -u origin main
```

---

### **Step 9: Enter Credentials (If Prompted)**

GitHub may ask for authentication:

**Option A: Personal Access Token (Recommended)**
1. Go to: https://github.com/settings/tokens
2. Click "Generate new token (classic)"
3. Give it a name: "Hotel Management Push"
4. Check: `repo` (Full control of private repositories)
5. Click "Generate token"
6. **Copy the token** (you'll only see it once!)
7. Use this as your password when pushing

**Option B: GitHub CLI**
```bash
# Install GitHub CLI first
gh auth login
```

---

## ✅ What Gets Pushed to GitHub

The following will be uploaded:

### **Source Code:**
- ✅ 18 Java files (Main, Models, DAOs, Views, Utils)
- ✅ 1 CSS file (bootstrap-style.css)
- ✅ 1 SQL schema file

### **Configuration:**
- ✅ pom.xml (Maven)
- ✅ .gitignore

### **Documentation:**
- ✅ README.md
- ✅ SIMPLE_RUN_GUIDE.md
- ✅ TECHNOLOGIES.md
- ✅ TECH_STACK.md
- ✅ PDF_GUIDE.md
- ✅ TECH_DOCUMENTATION.html

### **Scripts:**
- ✅ RUN-NOW.bat
- ✅ VIEW-PDF-DOCS.bat

### **Total:** ~30 files, ~5,000+ lines of code

---

## 📊 What Will NOT Be Pushed

Thanks to `.gitignore`, these are excluded:

- ❌ target/ (compiled files)
- ❌ .idea/ (IDE settings)
- ❌ *.class (Java bytecode)
- ❌ *.log (log files)
- ❌ Local configuration files

---

## 🎨 Enhance Your GitHub Repository

### **After Pushing, Add These:**

#### **1. Add Topics (Tags)**

On GitHub repository page:
1. Click the ⚙️ Settings icon (top right)
2. Add topics:
   - `java`
   - `javafx`
   - `mysql`
   - `hotel-management`
   - `desktop-application`
   - `mvc-architecture`
   - `dao-pattern`
   - `maven`

#### **2. Add Description**

```
🏨 Professional Hotel Management System built with JavaFX 17 and MySQL 8.
Features room management, customer management, booking operations, and billing.
MVC architecture with DAO pattern. Bootstrap-inspired UI.
```

#### **3. Create Releases**

1. Go to: Releases → Create a new release
2. Tag: `v1.0.0`
3. Title: `Hotel Management System v1.0.0`
4. Description:
   ```
   Initial release of Hotel Management System
   
   Features:
   - Room Management (CRUD operations)
   - Customer Management with search
   - Booking Management with check-in/check-out
   - Dashboard with statistics and charts
   - Bootstrap-inspired UI design
   - MySQL database integration
   - Complete documentation
   ```

---

## 🔒 Important: Keep Password Secure!

### **⚠️ Security Note:**

Your `DatabaseConfig.java` contains your MySQL password!

**Before pushing, you should:**

1. **Option A: Remove password from code**
   ```java
   private static final String DB_PASSWORD = ""; // Leave empty
   ```
   Add note in README: "Update password in DatabaseConfig.java"

2. **Option B: Use environment variables** (Better!)
   ```java
   private static final String DB_PASSWORD = System.getenv("MYSQL_PASSWORD");
   ```

3. **If you already pushed with password:**
   ```bash
   # Change the password line in DatabaseConfig.java
   # Then commit and push again
   git add src/main/java/com/hotel/util/DatabaseConfig.java
   git commit -m "Remove password from code"
   git push
   
   # Then change your actual MySQL password
   ```

---

## 📱 Useful Git Commands

### **Check Status:**
```bash
git status
```

### **See Commit History:**
```bash
git log --oneline
```

### **Make More Changes:**
```bash
git add .
git commit -m "Description of changes"
git push
```

### **Check Remote:**
```bash
git remote -v
```

### **Pull Latest Changes:**
```bash
git pull origin main
```

---

## 🎓 Your Repository Links

After pushing, you'll have:

### **Main Repository:**
```
https://github.com/YOUR-USERNAME/hotel-management-system
```

### **Clone URL:**
```
https://github.com/YOUR-USERNAME/hotel-management-system.git
```

### **README Will Show:**
- Project description
- Technologies used
- How to run
- Features
- Screenshots (if you add them)

---

## 📸 Optional: Add Screenshots

To make your repository more attractive:

1. Run the application
2. Take screenshots of:
   - Login screen
   - Dashboard
   - Room management
   - Booking screen

3. Create `screenshots/` folder
4. Add images
5. Update README.md with:
   ```markdown
   ## Screenshots
   
   ![Login](screenshots/login.png)
   ![Dashboard](screenshots/dashboard.png)
   ```

---

## ✅ Verification Checklist

After pushing:

- [ ] Go to your GitHub repository URL
- [ ] See all files there
- [ ] README.md displays correctly
- [ ] Code is syntax-highlighted
- [ ] All documentation is readable
- [ ] .gitignore is working (no target/ folder)
- [ ] Can clone the repository
- [ ] Repository is public/private as intended

---

## 🆘 Troubleshooting

### **Error: "remote origin already exists"**
```bash
git remote remove origin
git remote add origin YOUR-REPO-URL
```

### **Error: "Permission denied"**
```bash
# Use Personal Access Token instead of password
# OR
gh auth login
```

### **Error: "Updates were rejected"**
```bash
git pull origin main --rebase
git push -u origin main
```

### **Forgot to configure git:**
```bash
git config --global user.name "Your Name"
git config --global user.email "your@email.com"
```

---

## 🎯 Quick Commands Summary

```bash
# One-time setup
git init
git add .
git commit -m "Initial commit: Hotel Management System v1.0.0"
git branch -M main
git remote add origin https://github.com/USERNAME/hotel-management-system.git
git push -u origin main

# Future updates
git add .
git commit -m "Update: description of changes"
git push
```

---

## 🎉 Benefits of Having on GitHub

✅ **Portfolio** - Showcase your work
✅ **Backup** - Cloud storage
✅ **Version Control** - Track changes
✅ **Collaboration** - Easy sharing
✅ **CI/CD** - Can add automation
✅ **Professional** - Shows on your profile

---

## 📞 Need Help?

1. **GitHub Docs:** https://docs.github.com/en/get-started
2. **Git Cheat Sheet:** https://education.github.com/git-cheat-sheet-education.pdf
3. **Git Tutorial:** https://www.atlassian.com/git/tutorials

---

**Ready? Double-click `PUSH-TO-GITHUB.bat` to get started!** 🚀
