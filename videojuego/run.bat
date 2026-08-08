@echo off
setlocal
cd /d "%~dp0"
echo Compilando...
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "lib/*" -d bin src\implementacion\clases\*.java src\implementacion\*.java
if %errorlevel% neq 0 (
    echo Error en compilacion
    pause
    exit /b 1
)
echo Ejecutando...
"C:\\Program Files\\Eclipse Adoptium\\jdk-25.0.2.10-hotspot\\bin\\java.exe" -Xmx1024m ^
  -Dprism.order=es2,sw ^
  -Dprism.verbose=false ^
  -Djavafx.preloader.param.showstage=true ^
  -cp "bin;lib/*" ^
  implementacion.juego
pause