FROM adoptopenjdk/openjdk8-openj9

# 设置工作目录
WORKDIR /opt

# 复制java应用程序到容器
COPY target/modeling-license-1.0-SNAPSHOT.jar modeling-license-1.0-SNAPSHOT.jar
COPY target/classes/sjt_agent.jar sjt_agent.jar

EXPOSE 8800

ENV nacos_host="192.168.13.34:8848"

ENTRYPOINT java -javaagent:sjt_agent.jar -jar modeling-license-1.0-SNAPSHOT.jar --spring.cloud.nacos.server-addr=${nacos_host}