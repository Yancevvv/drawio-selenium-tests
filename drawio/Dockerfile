FROM jgraph/drawio:latest

# Копируем плагин
COPY comprehension.js /usr/local/tomcat/webapps/draw/plugins/

# Копируем PreConfig.js в правильное место
COPY PreConfig.js /usr/local/tomcat/webapps/draw/js/PreConfig.js

EXPOSE 8080 8443