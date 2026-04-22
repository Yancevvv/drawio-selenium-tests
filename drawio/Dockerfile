FROM jgraph/drawio:29.6.10

# Создаем директории для плагинов
RUN mkdir -p /usr/local/tomcat/webapps/draw/plugins

# Копируем плагины без привязки к пользователю tomcat
COPY comprehension.js /usr/local/tomcat/webapps/draw/plugins/comprehension.js
COPY PreConfig.js /usr/local/tomcat/webapps/draw/js/PreConfig.js

USER root
# Устанавливаем права на чтение для всех
RUN chmod 644 /usr/local/tomcat/webapps/draw/plugins/comprehension.js && \
    chmod 644 /usr/local/tomcat/webapps/draw/js/PreConfig.js
USER tomcat