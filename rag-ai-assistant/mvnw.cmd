@ECHO OFF
set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_OPTS=-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%
if exist "%MAVEN_PROJECTBASEDIR%backend\.mvn\wrapper\maven-wrapper.properties" (
  set MAVEN_CONFIG=%MAVEN_PROJECTBASEDIR%backend\.mvn
)
java -classpath "%MAVEN_PROJECTBASEDIR%backend\.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain -f backend/pom.xml %*
