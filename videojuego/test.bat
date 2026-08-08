@echo off
cd /d "%~dp0"
echo Compilando test...
javac -cp "lib/*" TestFX.java
echo Ejecutando test con módulos...
java --module-path lib --add-modules javafx.controls,javafx.graphics,javafx.base,javafx.fxml -Dprism.useSWPath=true -Dprism.order=es2 -cp . TestFX
pause
