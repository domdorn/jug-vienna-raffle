# Ansible Deployment for Java Vienna Portal

This directory contains Ansible playbooks and configuration for deploying Java Vienna Portal to production servers.

## Prerequisites

### Local Machine

```bash
# Install Ansible
pip install ansible

# Or on macOS
brew install ansible

# Verify installation
ansible --version
```

### Production Server

- Docker and Docker Compose installed
- SSH access with sudo privileges
- Python 3 installed
- At least 10GB free space in `/data` partition

## Quick Start

### 1. Create Ansible Vault for Secrets

Create an encrypted vault file for storing sensitive data:

```bash
cd ansible
ansible-vault create group_vars/production-vault.yml
```

When prompted for a password, enter a secure vault password. You'll need this password every time you run playbooks.

Add the following content to the vault (use the template from `production-vault.yml.example`):

```yaml
---
vault_github_token: ghp_your_actual_token_here
vault_github_username: your_github_username
vault_postgres_password: your_secure_database_password
vault_jug_vienna_client_secret: your_keycloak_client_secret
```

Save and exit (`:wq` in vi editor).

### 2. Configure Inventory

Edit `inventory.yml` to match your server details:

```yaml
all:
  children:
    production:
      hosts:
        java_wien:
          ansible_host: java.wien  # Your server address
          ansible_user: root       # SSH user
```

### 3. Create Local Backup

Before deploying, create a backup of your local database and images:

```bash
cd ..  # Go back to project root
./scripts/backup-local.sh
```

Note the backup timestamp (e.g., `20250112-143000`).

### 4. Deploy to Production

From the `ansible/` directory:

```bash
# Full deployment with data restore
ansible-playbook playbooks/deploy.yml --ask-vault-pass

# Specify a specific backup to restore
ansible-playbook playbooks/deploy.yml --ask-vault-pass -e backup_timestamp=20250112-143000

# Deploy without restoring data (fresh install)
ansible-playbook playbooks/deploy.yml --ask-vault-pass -e restore_backup=false
```

You'll be prompted for your vault password.

## Directory Structure

```
ansible/
├── ansible.cfg                          # Ansible configuration
├── inventory.yml                        # Server inventory
├── group_vars/
│   ├── production.yml                   # Non-sensitive variables
│   ├── production-vault.yml             # Encrypted secrets (create this)
│   └── production-vault.yml.example     # Template for vault
├── playbooks/
│   └── deploy.yml                       # Main deployment playbook
└── templates/
    └── env.production.j2                # Environment file template
```

## Configuration Variables

### Non-Sensitive Variables (`group_vars/production.yml`)

These are stored in plain text:

- `backup_timestamp` - Which backup to restore
- `logging_level` - Application logging level
- `keycloak_app_base_url` - Application URL

### Sensitive Variables (`group_vars/production-vault.yml`)

These are encrypted with ansible-vault:

- `vault_github_token` - GitHub PAT for GHCR
- `vault_github_username` - GitHub username
- `vault_postgres_password` - Database password
- `vault_jug_vienna_client_secret` - Keycloak client secret

### Inventory Variables (`inventory.yml`)

Server-specific configuration:

- `ansible_host` - Server address
- `ansible_user` - SSH user
- `deploy_dir` - Deployment directory (/opt/java-vienna)
- `data_dir` - Data directory (/data/java-vienna)
- `app_port` - Application port (8080)
- `github_org` - GitHub organization
- `image_tag` - Docker image tag to deploy

## Common Tasks

### Edit Vault Secrets

```bash
cd ansible
ansible-vault edit group_vars/production-vault.yml
```

### View Vault Contents

```bash
ansible-vault view group_vars/production-vault.yml
```

### Change Vault Password

```bash
ansible-vault rekey group_vars/production-vault.yml
```

### Deploy Specific Image Tag

```bash
ansible-playbook playbooks/deploy.yml --ask-vault-pass -e image_tag=v1.2.3
```

### Deploy Without Prompting for Vault Password

Store the vault password in a file (make sure it's in .gitignore!):

```bash
echo "your_vault_password" > ~/.ansible_vault_pass
chmod 600 ~/.ansible_vault_pass
```

Then use:

```bash
ansible-playbook playbooks/deploy.yml --vault-password-file ~/.ansible_vault_pass
```

Or set it as an environment variable:

```bash
export ANSIBLE_VAULT_PASSWORD_FILE=~/.ansible_vault_pass
ansible-playbook playbooks/deploy.yml
```

### Dry Run (Check Mode)

Test what would change without actually making changes:

```bash
ansible-playbook playbooks/deploy.yml --ask-vault-pass --check
```

### Deploy to Specific Host

```bash
ansible-playbook playbooks/deploy.yml --ask-vault-pass --limit java_wien
```

### Verbose Output

```bash
# Verbose
ansible-playbook playbooks/deploy.yml --ask-vault-pass -v

# More verbose
ansible-playbook playbooks/deploy.yml --ask-vault-pass -vv

# Debug level
ansible-playbook playbooks/deploy.yml --ask-vault-pass -vvv
```

## What the Deployment Does

The `deploy.yml` playbook performs these tasks:

1. **Pre-flight Checks**
   - Verifies Docker and Docker Compose are installed
   - Validates server connectivity

2. **Setup Infrastructure**
   - Creates necessary directories
   - Sets proper permissions

3. **Upload Configuration**
   - Uploads docker-compose.production.yml
   - Generates .env.production from template

4. **GHCR Authentication**
   - Logs into GitHub Container Registry

5. **Restore Data** (if specified)
   - Uploads database dump
   - Uploads images archive
   - Starts PostgreSQL
   - Restores database
   - Extracts images

6. **Deploy Application**
   - Pulls latest Docker image from GHCR
   - Starts all containers
   - Waits for health check

7. **Verification**
   - Displays container status
   - Shows deployment summary

## Playbook Options

### Variables You Can Override

```bash
# Deploy without restoring backup data
ansible-playbook playbooks/deploy.yml --ask-vault-pass \
  -e restore_backup=false

# Use specific backup
ansible-playbook playbooks/deploy.yml --ask-vault-pass \
  -e backup_timestamp=20250112-143000

# Deploy specific image version
ansible-playbook playbooks/deploy.yml --ask-vault-pass \
  -e image_tag=v1.2.3

# Change app port
ansible-playbook playbooks/deploy.yml --ask-vault-pass \
  -e app_port=9090
```

## Troubleshooting

### SSH Connection Issues

Test SSH connectivity:

```bash
ansible production -m ping --ask-vault-pass
```

If this fails, check:
- SSH keys are properly configured
- `ansible_host` in inventory.yml is correct
- `ansible_user` has sudo privileges

### Docker Module Not Found

Install Docker Python module:

```bash
pip install docker
```

### Vault Password Issues

If you forget your vault password, you'll need to:
1. Delete the vault file
2. Recreate it with `ansible-vault create`

### Deployment Fails Midway

The playbook is idempotent - you can safely re-run it:

```bash
ansible-playbook playbooks/deploy.yml --ask-vault-pass
```

### Check Server Status Manually

```bash
# Check what Ansible sees
ansible production -m setup --ask-vault-pass

# Run ad-hoc commands
ansible production -a "docker ps" --ask-vault-pass
ansible production -a "df -h" --ask-vault-pass
```

## Security Best Practices

1. **Vault Password**
   - Use a strong, unique password for ansible-vault
   - Store vault password securely (password manager)
   - Never commit vault password to git

2. **SSH Keys**
   - Use SSH key authentication instead of passwords
   - Use different keys for different environments

3. **Secrets Rotation**
   - Regularly rotate secrets in the vault
   - Update GitHub tokens periodically

4. **File Permissions**
   - Keep vault password file mode 600
   - Vault file itself should be encrypted

## CI/CD Integration

You can integrate this with CI/CD pipelines:

### GitHub Actions Example

```yaml
name: Deploy to Production

on:
  push:
    branches: [main]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3

      - name: Install Ansible
        run: pip install ansible docker

      - name: Deploy
        env:
          ANSIBLE_VAULT_PASSWORD: ${{ secrets.ANSIBLE_VAULT_PASSWORD }}
        run: |
          echo "$ANSIBLE_VAULT_PASSWORD" > /tmp/vault_pass
          cd ansible
          ansible-playbook playbooks/deploy.yml --vault-password-file /tmp/vault_pass
```

## Comparison: Ansible vs Bash Scripts

### Advantages of Ansible:

✅ **Idempotent** - Safe to run multiple times
✅ **Declarative** - Describe desired state, not steps
✅ **Better Error Handling** - Built-in retry and failure handling
✅ **Secrets Management** - ansible-vault for encrypted secrets
✅ **Modular** - Reusable roles and tasks
✅ **Inventory Management** - Easy to manage multiple servers
✅ **Dry Run** - Test changes before applying
✅ **Logging** - Better output and logging

### When to Use Bash Scripts:

- Simple, one-off tasks
- When Ansible is not available
- Quick prototyping

### When to Use Ansible:

- Production deployments ✅
- Multiple servers
- Regular updates
- Complex configurations
- Team environments

## Additional Playbooks (Future)

You can create additional playbooks for common operations:

```yaml
# playbooks/update.yml - Just update the app
# playbooks/backup.yml - Create remote backup
# playbooks/rollback.yml - Rollback to previous version
# playbooks/logs.yml - Fetch logs from server
```

## Support

For issues with:
- Ansible setup: Check Ansible documentation
- Application deployment: See main DEPLOYMENT.md
- Server issues: Check server logs with `ansible production -a "journalctl -xe"`
