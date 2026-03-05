# 🔐 Git SSH Setup & Troubleshooting Guide

## Problem: "Permission denied (publickey)"

This error occurs when Git cannot authenticate with GitHub using SSH keys.

---

## ✅ Solution 1: Check if SSH Key Exists (Quick Fix)

### Step 1: Check for existing SSH keys
```bash
ls -la ~/.ssh/
```

You should see files like:
- `id_rsa` (private key) ❌ DO NOT SHARE
- `id_rsa.pub` (public key) ✅ SAFE TO SHARE

### Step 2: If keys don't exist, generate them
```bash
ssh-keygen -t rsa -b 4096 -C "your.email@example.com"
```

When prompted:
- **File location**: Press Enter to accept default (~/.ssh/id_rsa)
- **Passphrase**: Press Enter (or create one for extra security)

### Step 3: Copy your PUBLIC key to clipboard
```bash
# Windows PowerShell
Get-Content ~/.ssh/id_rsa.pub | Set-Clipboard

# macOS
pbcopy < ~/.ssh/id_rsa.pub

# Linux
cat ~/.ssh/id_rsa.pub
```

### Step 4: Add SSH key to GitHub
1. Go to: https://github.com/settings/keys
2. Click **New SSH key**
3. Paste your public key
4. Click **Add SSH key**

### Step 5: Test the connection
```bash
ssh -T git@github.com
```

Expected output:
```
Hi [your-username]! You've successfully authenticated, but GitHub does not provide shell access.
```

---

## ✅ Solution 2: Use HTTPS Instead of SSH (Recommended for Beginners)

If SSH is complicated, use HTTPS instead.

### Step 1: Check your remote URL
```bash
git remote -v
```

### Step 2: Change from SSH to HTTPS
```bash
git remote set-url origin https://github.com/[username]/[repository].git
```

Example:
```bash
git remote set-url origin https://github.com/yourname/claims-metrics-service.git
```

### Step 3: Test the connection
```bash
git push origin main
```

First time, it will ask for:
- **Username**: Your GitHub username
- **Password**: Your GitHub Personal Access Token (NOT your password)

### Create a Personal Access Token (PAT)
1. Go to: https://github.com/settings/tokens
2. Click **Generate new token (classic)**
3. Select scopes:
   - ✅ `repo` (Full control of private repositories)
   - ✅ `workflow` (if using GitHub Actions)
4. Click **Generate token**
5. **Copy** the token (you won't see it again!)
6. Use this token as your password when git asks

---

## ✅ Solution 3: SSH with GitHub (Complete Setup)

If you prefer SSH, follow these steps carefully:

### Step 1: Generate SSH Key Pair
```bash
ssh-keygen -t rsa -b 4096 -C "your.email@example.com"
```

Example with no passphrase (simpler for beginners):
```
Enter file in which to save the key (/home/user/.ssh/id_rsa): [Press Enter]
Enter passphrase (empty for no passphrase): [Press Enter]
Enter same passphrase again: [Press Enter]
```

### Step 2: Start SSH Agent (Windows PowerShell)
```bash
# Start the SSH Agent
Get-Service ssh-agent | Set-Service -StartupType Manual
Start-Service ssh-agent

# Add your key to the agent
ssh-add ~/.ssh/id_rsa
```

### Step 3: Start SSH Agent (macOS/Linux)
```bash
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_rsa
```

### Step 4: Add Public Key to GitHub
```bash
cat ~/.ssh/id_rsa.pub
```

Copy the output and:
1. Go to: https://github.com/settings/keys
2. Click **New SSH key**
3. Paste the key
4. Click **Add SSH key**

### Step 5: Test SSH Connection
```bash
ssh -T git@github.com
```

Should output:
```
Hi [username]! You've successfully authenticated, but GitHub does not provide shell access.
```

### Step 6: Clone or Push
```bash
# Clone a repository
git clone git@github.com:username/repository.git

# Or if already cloned, test push
git push origin main
```

---

## 🆘 Troubleshooting: Still Getting "Permission denied"?

### Check 1: SSH Key Permissions
```bash
# SSH directory should be 700
chmod 700 ~/.ssh

# Private key should be 600
chmod 600 ~/.ssh/id_rsa

# Public key should be 644
chmod 644 ~/.ssh/id_rsa.pub
```

### Check 2: Verify SSH Key is Added to Agent
```bash
ssh-add -l
```

Should show your key. If not:
```bash
ssh-add ~/.ssh/id_rsa
```

### Check 3: Check Git Remote URL
```bash
git remote -v
```

Should show:
```
origin  git@github.com:username/repository.git (fetch)
origin  git@github.com:username/repository.git (push)
```

If it shows `https://`, change to SSH:
```bash
git remote set-url origin git@github.com:username/repository.git
```

### Check 4: Test SSH with Verbose Output
```bash
ssh -vT git@github.com
```

Look for:
- ✅ "Successfully authenticated"
- ❌ "Permission denied" or "No public key found"

### Check 5: Windows-Specific Issue

Git Bash might not use Windows SSH Agent. Try:
```bash
# In Git Bash, disable Windows SSH
export GIT_SSH=C:/Program\ Files/Git/usr/bin/ssh.exe

# Or configure Git to use Windows SSH
git config --global core.sshCommand "C:/Windows/System32/OpenSSH/ssh.exe"
```

---

## 📋 Quick Reference: Push Code to GitHub

### Option A: Using HTTPS (Easiest)
```bash
cd claims-metrics-service

# Create GitHub repository (online first)
# https://github.com/new

# Initialize git
git init
git add .
git commit -m "Initial commit: Claims Metrics Service"

# Set remote repository
git remote add origin https://github.com/yourname/claims-metrics-service.git

# Push to GitHub
git branch -M main
git push -u origin main
```

### Option B: Using SSH (Secure)
```bash
cd claims-metrics-service

# Initialize git
git init
git add .
git commit -m "Initial commit: Claims Metrics Service"

# Set remote repository
git remote add origin git@github.com:yourname/claims-metrics-service.git

# Push to GitHub
git branch -M main
git push -u origin main
```

---

## 🔒 Security Best Practices

### DO ✅
- ✅ Keep your `private key` (id_rsa) SECRET
- ✅ Add `id_rsa` to `.gitignore`
- ✅ Use SSH keys instead of passwords
- ✅ Rotate SSH keys regularly
- ✅ Use a passphrase for SSH keys (optional but recommended)

### DON'T ❌
- ❌ Never commit your private key
- ❌ Never share your SSH key
- ❌ Never use your main GitHub password for git
- ❌ Never post your SSH key in forums/chat
- ❌ Never store credentials in code

### .gitignore Entry for SSH
Add to your `.gitignore`:
```gitignore
# SSH Keys
.ssh/
id_rsa
id_rsa.pub
id_ed25519
id_ed25519.pub
```

---

## 📊 Comparison: HTTPS vs SSH

| Feature | HTTPS | SSH |
|---------|-------|-----|
| Setup | ⭐ Easy | ⭐⭐⭐ Medium |
| Security | ⭐⭐ Good | ⭐⭐⭐ Better |
| Authentication | Password/Token | Key pair |
| Recommended for | Beginners | Production |
| Works behind proxy | ✅ Usually | ⚠️ Sometimes |

---

## 🎯 Step-by-Step for Your Project

### For HTTPS (Recommended for You):

**Step 1: Create GitHub Repository**
- Go to https://github.com/new
- Name: `claims-metrics-service`
- Description: "Claims KPI Metrics Service with MySQL & Testing"
- Visibility: Public or Private
- Click **Create repository**

**Step 2: Push Your Code**
```bash
cd C:\Users\DELL\Downloads\claiminsight360-module2-module3\claims-metrics-service

# Initialize git
git init

# Add all files
git add .

# Commit
git commit -m "Initial commit: Claims Metrics Service - Database migration H2 to MySQL with comprehensive testing"

# Add remote repository (copy from GitHub)
git remote add origin https://github.com/[YOUR-USERNAME]/claims-metrics-service.git

# Push to GitHub
git branch -M main
git push -u origin main
```

**Step 3: When Git Asks for Password**
- Username: Your GitHub username
- Password: Your Personal Access Token (from https://github.com/settings/tokens)

**Step 4: Verify**
- Go to https://github.com/[YOUR-USERNAME]/claims-metrics-service
- You should see all your code!

---

## 🚀 After First Push

### Update Code
```bash
# Make changes
git add .
git commit -m "Description of changes"
git push origin main
```

### Create Branches for Features
```bash
# Create feature branch
git checkout -b feature/add-pagination

# Work on feature...
git add .
git commit -m "Add pagination to KPI queries"
git push origin feature/add-pagination

# Create Pull Request on GitHub
```

---

## ❓ Common Questions

**Q: I forgot my SSH passphrase?**
A: You'll need to generate a new key pair.

**Q: How do I switch from SSH to HTTPS?**
A: 
```bash
git remote set-url origin https://github.com/username/repo.git
```

**Q: How do I use an existing SSH key?**
A: Add it to GitHub and use `ssh-add ~/.ssh/id_rsa`

**Q: What if I don't have a GitHub account?**
A: Create one at https://github.com/signup (free!)

---

## 📞 Support

If you're still stuck:

1. **Test SSH Connection**: `ssh -vT git@github.com`
2. **Check Remote URL**: `git remote -v`
3. **Verify Key Permissions**: `ls -la ~/.ssh/`
4. **Check GitHub Settings**: https://github.com/settings/keys

---

**Status**: ✅ Setup Guide Complete  
**Recommended Method**: HTTPS (easier for beginners)  
**Time to Setup**: 5-10 minutes  

🎉 **You'll be pushing to GitHub soon!**

