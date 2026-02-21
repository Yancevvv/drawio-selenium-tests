FROM jgraph/drawio:latest

# Копируем плагин
COPY --chown=tomcat:tomcat comprehension.js /usr/local/tomcat/webapps/draw/plugins/

COPY --chown=tomcat:tomcat PreConfig.js /usr/local/tomcat/webapps/draw/js/PreConfig.js
COPY --chown=tomcat:tomcat PreConfig.js /usr/local/tomcat/webapps/draw/PreConfig.js

USER root
RUN chmod 644 /usr/local/tomcat/webapps/draw/plugins/comprehension.js
USER tomcat