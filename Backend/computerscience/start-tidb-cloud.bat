@echo off
echo Starting Spring Boot application with TiDB Cloud configuration...

REM 设置TiDB Cloud连接参数
set TIDB_HOST=gateway01.ap-southeast-1.prod.aws.tidbcloud.com
set TIDB_PORT=4000
set TIDB_DATABASE=test
set TIDB_USERNAME=3idqV6EkMzFU5KX.root
set TIDB_PASSWORD=ypLMSQl9cpyFlTQe

REM 禁用Redis以避免连接问题
set SPRING_AUTOCONFIGURE_EXCLUDE=org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration,org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration

echo Starting application with TiDB Cloud profile...
java -jar target/computerscience-v1.0.jar --spring.profiles.active=tidb-prod

echo Application started.
pause