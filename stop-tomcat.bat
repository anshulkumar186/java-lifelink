@echo off
setlocal
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "CATALINA_HOME=d:\New folder (2)\Downloads\New folder\tools\apache-tomcat-9.0.125"
set "CATALINA_BASE=%CATALINA_HOME%"

echo Stopping Apache Tomcat 9...
call "%CATALINA_HOME%\bin\shutdown.bat"