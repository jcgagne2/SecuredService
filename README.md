# Spring Boot JWT + Redis sample (Spring Boot 3.5.7, JDK21)

- Redis
```
docker rm redis
docker start redis

docker run -d --name redisinsight -p 5540:5540 redis/redisinsight:latest

```

- Requête récursive avec Oracle
```
    select count(*) from ref_employe e where e.structure_id in (    
    SELECT id FROM ref_structure s   
    START WITH id = -1       
    CONNECT BY PRIOR id = parent_id
    )
    
    
```

Quickstart:
1. Start Redis locally: `docker run -d -p 6379:6379 --name redis redis:7-alpine`
2. Build: `mvn -DskipTests package`
3. Run: `java -jar target/demo-0.0.1-SNAPSHOT.jar`
4. Login:
   ```
   POST http://localhost:8080/api/auth/login
   Body: {"userId":"admin","password":"x"}
   ```
5. Use returned token in `Authorization: Bearer <token>` header for other endpoints.

Notes:
- Set `JWT_SECRET` env var before running to a sufficiently long secret.
- This is a minimal example; adapt RightsService to your business rules.
