@echo off
set /p "DB_PASSWORD=MySQL password: "
for %%s in (student faculty course auth attendance result) do start "%%s-service" /d "%~dp0%%s-service" cmd /k mvn spring-boot:run
