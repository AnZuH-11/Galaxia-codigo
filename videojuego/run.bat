@echo off
echo Compilando el proyecto...
javac --module-path lib --add-modules javafx.controls,javafx.graphics,javafx.base -cp "lib/*" -d bin src\implementacion\*.java src\implementacion\clases\*.java
if %errorlevel% neq 0 (
    echo Error en la compilacion.
    pause
    exit /b 1
)
echo Compilacion exitosa.
echo Ejecutando el juego...
java --enable-native-access=javafx.graphics --module-path lib --add-modules javafx.controls,javafx.graphics,javafx.base -Dprism.order=sw -Dprism.verbose=true -Djava.library.path=lib -cp bin implementacion.juego
pause