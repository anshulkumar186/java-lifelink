# LifeLink – Production Deployment Guide

Complete step-by-step guide for deploying **LifeLink (`lifelink.war`)** to a Linux server (Ubuntu 22.04/24.04 VPS, AWS EC2, DigitalOcean, GCP Compute Engine, etc.) with **Apache Tomcat 9**, **MySQL 8.0**, **Nginx**, **HTTPS**, and a custom domain.

---

## 1. Local vs. Production Database Separation

`DBConnection.java` resolves credentials in strict precedence order:

1. **Environment variables** (highest): `LIFELINK_DB_URL`, `LIFELINK_DB_USER`, `LIFELINK_DB_PASSWORD`
2. **JVM system properties**: `-Dlifelink.db.url`, `-Dlifelink.db.user`, `-Dlifelink.db.password`
3. **External properties file**: `LIFELINK_CONFIG_FILE` or `-Dlifelink.config.file=/etc/lifelink/db-prod.properties`
4. **Local fallback**: classpath `db.properties` (never committed — excluded by `.gitignore`)

This lets you deploy the **exact same `lifelink.war`** without baking production passwords inside it.

---

## 2. Prepare the Production Server (Ubuntu)

```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y openjdk-17-jdk mysql-server nginx certbot python3-certbot-nginx ufw curl unzip
```

### Firewall setup
```bash
sudo ufw allow OpenSSH
sudo ufw allow 'Nginx Full'
sudo ufw enable
```
*(Keep ports `8080` and `3306` closed to the public internet — only Nginx on `80`/`443` should be publicly reachable.)*

---

## 3. Configure Production MySQL 8.0

```bash
sudo mysql_secure_installation
sudo mysql -u root -p
```

Create the database and a **dedicated non-root user** with least privileges:

```sql
CREATE DATABASE IF NOT EXISTS lifelink
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER 'lifelink_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_STRONG_UNIQUE_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON lifelink.* TO 'lifelink_app'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

Import schema (do **not** import demo `seed.sql` on real production — create a real admin hash with `PasswordHashGenerator`):

```bash
mysql -u root -p < database/schema.sql
```

### Store production config outside the WAR
```bash
sudo mkdir -p /etc/lifelink
sudo cp src/main/resources/db.properties.prod.example /etc/lifelink/db-prod.properties
sudo nano /etc/lifelink/db-prod.properties   # set real password; use useSSL=false if localhost socket-only
sudo chmod 600 /etc/lifelink/db-prod.properties
```

---

## 4. Install & Configure Apache Tomcat 9

```bash
cd /opt
sudo curl -O https://dlcdn.apache.org/tomcat/tomcat-9/v9.0.125/bin/apache-tomcat-9.0.125.tar.gz
sudo tar xzf apache-tomcat-9.0.125.tar.gz
sudo mv apache-tomcat-9.0.125 tomcat9
sudo useradd -r -m -U -d /opt/tomcat9 -s /bin/false tomcat
sudo chown -R tomcat:tomcat /opt/tomcat9 /etc/lifelink
```

Create `/opt/tomcat9/bin/setenv.sh` to inject the external production DB config:

```bash
sudo tee /opt/tomcat9/bin/setenv.sh > /dev/null <<'EOF'
export CATALINA_OPTS="$CATALINA_OPTS -Xms256m -Xmx512m -Dlifelink.config.file=/etc/lifelink/db-prod.properties"
EOF
sudo chmod +x /opt/tomcat9/bin/setenv.sh
sudo chown tomcat:tomcat /opt/tomcat9/bin/setenv.sh
```

Remove Tomcat default sample/manager apps for production hardening:
```bash
sudo rm -rf /opt/tomcat9/webapps/examples /opt/tomcat9/webapps/docs /opt/tomcat9/webapps/manager /opt/tomcat9/webapps/host-manager
```

### Deploy `lifelink.war`
- To serve at `https://yourdomain.com/lifelink/`:
  ```bash
  sudo cp lifelink.war /opt/tomcat9/webapps/lifelink.war
  ```
- To serve directly at the root domain `https://yourdomain.com/`:
  ```bash
  sudo rm -rf /opt/tomcat9/webapps/ROOT
  sudo cp lifelink.war /opt/tomcat9/webapps/ROOT.war
  ```
Set ownership and start Tomcat:
```bash
sudo chown tomcat:tomcat /opt/tomcat9/webapps/*.war
sudo -u tomcat /opt/tomcat9/bin/startup.sh
```

*(For auto-restart on reboot, configure a `/etc/systemd/system/tomcat9.service` unit running as user `tomcat`.)*

---

## 5. Connect a Proper Domain with Nginx + Free HTTPS

### Step A: Point DNS to your server
In your domain registrar (Namecheap, GoDaddy, Cloudflare, etc.):
- Add an **A record**: Host `@` → `YOUR_SERVER_PUBLIC_IP`
- Add an **A record**: Host `www` → `YOUR_SERVER_PUBLIC_IP`

### Step B: Configure Nginx reverse proxy
Create `/etc/nginx/sites-available/lifelink`:

```nginx
server {
    listen 80;
    server_name yourdomain.com www.yourdomain.com;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Enable and reload Nginx:
```bash
sudo ln -s /etc/nginx/sites-available/lifelink /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### Step C: Enable Free SSL/TLS (HTTPS) with Let's Encrypt
```bash
sudo certbot --nginx -d yourdomain.com -d www.yourdomain.com
```
Certbot automatically obtains the SSL certificate, forces HTTP → HTTPS redirects, and schedules auto-renewal.

*(Also add `<secure>true</secure>` inside `<cookie-config>` in `WEB-INF/web.xml` once HTTPS is active so session cookies are only transmitted over TLS.)*

---

## 6. Post-Deployment Verification

1. Open `https://yourdomain.com/lifelink/home` (or `https://yourdomain.com/` if deployed as `ROOT.war`).
2. Confirm live stats load from MySQL without database errors.
3. Verify `/admin/dashboard` redirects unauthenticated users to `/auth/login`.
4. Confirm automated daily MySQL backups (`mysqldump`) are scheduled via `cron`:
   ```bash
   0 2 * * * mysqldump -u lifelink_app -p'...' lifelink | gzip > /var/backups/lifelink_$(date +\%F).sql.gz
   ```
5. Check logs if anything looks off:
   ```bash
   tail -n 100 /opt/tomcat9/logs/catalina.out
   ```
