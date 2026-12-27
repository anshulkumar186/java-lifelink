@echo off
setlocal
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "MVN_HOME=d:\New folder (2)\Downloads\New folder\tools\apache-maven-3.10.3"
set "TOMCAT_HOME=d:\New folder (2)\Downloads\New folder\tools\apache-tomcat-9.0.125"
set "PATH=%JAVA_HOME%\bin;%MVN_HOME%\bin;%PATH%"

cd /d "%~dp0"
echo Building LifeLink WAR...
call mvn clean package
if errorlevel 1 (
    echo Build failed!
    pause
    exit /b 1
)

echo Deploying lifelink.war to Tomcat 9...
copy /y "%~dp0target\lifelink.war" "%TOMCAT_HOME%\webapps\lifelink.war"
echo Done! Run start-tomcat.bat to launch the server.
pause