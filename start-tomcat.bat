@echo off
setlocal
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "CATALINA_HOME=d:\New folder (2)\Downloads\New folder\tools\apache-tomcat-9.0.125"
set "CATALINA_BASE=%CATALINA_HOME%"

echo Starting Apache Tomcat 9 for LifeLink...
echo Once started, open: http://localhost:8080/lifelink/
call "%CATALINA_HOME%\bin\startup.bat"