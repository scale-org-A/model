#FROM adoptopenjdk/openjdk8-openj9
FROM openjdk8_alpine_ssh:v1
#FROM openjdk8_slim_resource:v1

# 设置工作目录
WORKDIR /opt

ADD target/modeling-resource-center-1.0-SNAPSHOT.jar modeling-resource-center-1.0-SNAPSHOT.jar
COPY target/classes/skywalking-agent.tar.gz skywalking-agent.tar.gz

RUN tar -xvf skywalking-agent.tar.gz && \
    rm -rf skywalking-agent.tar.gz && \
    sh -c "touch modeling-resource-center-1.0-SNAPSHOT.jar" && \
    ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo 'Asia/Shanghai' >/etc/timezone \

EXPOSE 8500

ENV LANG zh_CN.UTF-8
ENV LC_ALL zh_CN.UTF-8
ENV nacos_host="192.168.13.34:8848"
ENV SW_AGENT_NAME="modeling-resource"
ENV SW_AGENT_BACKEND_SERVICES=192.168.11.49:11800
ENV JAVA_OPTS="-server -Xms6g -Xmx6g -XX:+UseG1GC -Xmn2g -XX:MaxMetaspaceSize=256m -Dfile.encoding=utf-8"

# 以下两种方法启动都可以
ENTRYPOINT java ${JAVA_OPTS} -javaagent:/opt/skywalking-agent/skywalking-agent.jar \
-Dskywalking.agent.service_name=${SW_AGENT_NAME} \
-Dskywalking.agent.instance_name=${SW_AGENT_NAME} \
-Dskywalking.collector.backend_service=${SW_AGENT_BACKEND_SERVICES} \
-jar modeling-resource-center-1.0-SNAPSHOT.jar \
--spring.cloud.nacos.server-addr=${nacos_host}
#ENTRYPOINT  ["sh", "-c","/opt/bin/run.sh"]