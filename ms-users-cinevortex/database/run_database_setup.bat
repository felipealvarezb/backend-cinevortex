@echo off
echo Ejecutando script de creación de base de datos CineVortex Users...
echo.

REM Ejecutar el script SQL
psql -U postgres -f create_database.sql

echo.
echo Script ejecutado. Presiona cualquier tecla para continuar...
pause > nul