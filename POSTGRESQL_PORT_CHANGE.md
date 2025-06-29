# PostgreSQL Port Change - Local Development

## Overview
The local development PostgreSQL port has been changed from the default 5432 to **15432** to avoid conflicts with other projects.

## What Changed
1. **docker-compose.yml**: PostgreSQL container now maps port 15432 on the host to 5432 in the container
2. **application.properties**: JDBC URL updated to use port 15432

## How to Use

### Starting PostgreSQL
```bash
# Use the convenience script
./start-postgres.sh

# Or use docker-compose directly
docker-compose up -d postgres
```

### Connection Details
- **Host**: localhost
- **Port**: 15432
- **Database**: jugviennaraffle
- **Username**: juguser
- **Password**: jugpassword
- **JDBC URL**: `jdbc:postgresql://localhost:15432/jugviennaraffle`

### Running the Application
```bash
# The application will automatically connect to port 15432
./mvnw spring-boot:run

# Or with PostgreSQL startup
./06_run-mvn-with-postgres.sh
```

### Troubleshooting

If you have issues after the port change:

1. **Stop and remove the old container**:
   ```bash
   docker-compose down postgres
   docker-compose up -d postgres
   ```

2. **Check if PostgreSQL is running on the new port**:
   ```bash
   docker ps | grep jug-vienna-raffle-postgres
   # Should show: 0.0.0.0:15432->5432/tcp
   ```

3. **Test the connection**:
   ```bash
   psql -h localhost -p 15432 -U juguser -d jugviennaraffle
   # Password: jugpassword
   ```

### Reverting the Change
If you need to revert back to port 5432:
1. Edit `docker-compose.yml` and change `"15432:5432"` back to `"5432:5432"`
2. Edit `src/main/resources/application.properties` and change the JDBC URL back to port 5432
3. Restart PostgreSQL: `docker-compose down postgres && docker-compose up -d postgres`