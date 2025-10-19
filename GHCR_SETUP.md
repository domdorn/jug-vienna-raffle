# GitHub Container Registry (GHCR) Setup

This guide explains how to set up your local environment to push Docker images to GitHub Container Registry.

## Prerequisites

- Docker installed locally
- GitHub account with access to the javavienna organization
- GitHub Personal Access Token (PAT)

## Setup Steps

### 1. Create GitHub Personal Access Token (PAT)

1. Go to https://github.com/settings/tokens/new
2. Set **Note**: `GHCR Push Access for Java Vienna Portal`
3. Set **Expiration**: Choose your preference (90 days recommended)
4. Select the following scopes:
   - ✅ `repo` - Full control of private repositories (REQUIRED for pushing to GHCR)
   - ✅ `write:packages` - Upload packages to GitHub Package Registry
   - ✅ `read:packages` - Download packages from GitHub Package Registry
   - ⚠️ `delete:packages` - Delete packages from GitHub Package Registry (optional)
5. Click **Generate token**
6. **IMPORTANT**: Copy the token immediately - you won't be able to see it again!

**Note:** The `repo` scope is required because GHCR is tied to repository permissions. Without it, you'll get a "permission_denied: The token provided does not match expected scopes" error.

### 2. Configure Local Environment

You have two options for storing your credentials locally:

#### Option A: Using .env file (Recommended)

```bash
# Copy the example file
cp .env.example .env

# Edit .env and add your credentials
nano .env  # or use your preferred editor
```

Set the following values in `.env`:
```bash
export GITHUB_TOKEN=ghp_your_actual_token_here
export GITHUB_USERNAME=your_github_username
```

#### Option B: Using .envrc with direnv

If you use [direnv](https://direnv.net/):

```bash
# Copy the example file
cp .env.example .envrc

# Edit .envrc and add your credentials
nano .envrc

# Allow direnv to load it
direnv allow
```

### 3. Verify Setup

The `.env` and `.envrc` files are already in `.gitignore`, so they won't be committed to git.

To verify your setup works:

```bash
# Check if environment variables are set
echo $GITHUB_TOKEN
echo $GITHUB_USERNAME
```

If using `.env` without direnv:
```bash
source .env
echo $GITHUB_TOKEN
```

## Usage

Once configured, the push script will automatically use your credentials:

```bash
# Build the image
./02_build_docker_ghcr.sh

# Push to GHCR (will automatically log in using .env or .envrc)
./02b_push_ghcr.sh
```

The script will:
1. Automatically load credentials from `.env` or `.envrc`
2. Log in to GHCR using these credentials
3. Push the Docker image

## Troubleshooting

### Token not found

If you get an error about missing credentials:
- Make sure `.env` or `.envrc` exists and contains valid credentials
- If using `.env`, you may need to run `source .env` first
- If using `.envrc`, make sure direnv is installed and run `direnv allow`

### Authentication failed

If Docker login fails:
- Verify your token has the correct permissions (`write:packages` and `read:packages`)
- Check that your token hasn't expired
- Ensure your GitHub username is correct

### Manual login

If you prefer to log in manually instead of using environment variables:

```bash
echo YOUR_TOKEN_HERE | docker login ghcr.io -u YOUR_GITHUB_USERNAME --password-stdin
```

## Security Best Practices

1. **Never commit** `.env` or `.envrc` to git (they're already in `.gitignore`)
2. **Never share** your personal access token
3. Set an **expiration date** for your token
4. Use **minimum required permissions** (write:packages, read:packages)
5. **Rotate tokens regularly** (every 90 days recommended)
6. If a token is compromised, **revoke it immediately** at https://github.com/settings/tokens

## For Production Servers

For production deployment, see `DEPLOYMENT.md` for instructions on setting up GHCR access on your server.
