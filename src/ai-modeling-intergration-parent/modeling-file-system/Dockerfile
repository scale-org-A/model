FROM eclipse-temurin:8-jdk

MAINTAINER DBH

# 设置工作目录
WORKDIR /opt

ADD target/modeling-file-system-1.0-SNAPSHOT.jar modeling-file-system-1.0-SNAPSHOT.jar

RUN bash -c "touch modeling-file-system-1.0-SNAPSHOT.jar"
RUN ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime
RUN echo 'Asia/Shanghai' >/etc/timezone

ENV LANG zh_CN.UTF-8
ENV LC_ALL zh_CN.UTF-8
EXPOSE 8030

ENV nacos_host="192.168.13.34:8848"
ENV JAVA_OPTS="-server -Xmx2048m -Xms512m -Xss512k -Dfile.encoding=utf-8"
# 以下两种方法启动都可以
ENTRYPOINT java ${JAVA_OPTS} -jar modeling-file-system-1.0-SNAPSHOT.jar --spring.cloud.nacos.server-addr=${nacos_host}