@echo off
setlocal
if not exist "%~dp0.mvn\wrapper\maven-wrapper.jar" (
    echo Downloading Maven Wrapper JAR...
    if not exist "%~dp0.mvn\wrapper" mkdir "%~dp0.mvn\wrapper"
    powershell -Command "[Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar', '%~dp0.mvn\wrapper\maven-wrapper.jar')"
)
java -classpath "%~dp0.mvn\wrapper\maven-wrapper.jar" "-Dmaven.home=%~dp0.mvn\wrapper" "-Dmaven.multiModuleProjectDirectory=%~dp0." org.apache.maven.wrapper.MavenWrapperMain %*
endlocal
