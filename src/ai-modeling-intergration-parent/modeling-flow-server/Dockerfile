FROM adoptopenjdk/openjdk8-openj9

MAINTAINER HXH
# 设置工作目录
WORKDIR /opt

ADD target/modeling-flow-server-1.0-SNAPSHOT.jar modeling-flow-server-1.0-SNAPSHOT.jar

COPY target/classes/skywalking-agent.tar.gz skywalking-agent.tar.gz
RUN sleep 10

RUN tar -xvf skywalking-agent.tar.gz && rm -rf skywalking-agent.tar.gz

RUN bash -c "touch modeling-flow-server-1.0-SNAPSHOT.jar"
RUN ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime
RUN echo 'Asia/Shanghai' >/etc/timezone

EXPOSE 8300

ENV LANG zh_CN.UTF-8
ENV LC_ALL zh_CN.UTF-8
ENV nacos_host="192.168.13.34:8848"
ENV SW_AGENT_NAME="modeling-flow"
ENV SW_AGENT_BACKEND_SERVICES=192.168.13.113:11800
ENV JAVA_OPTS="-server -Dfile.encoding=utf-8"

# 以下两种方法启动都可以
ENTRYPOINT java \
-Xms8G -Xmx8G -Xmn4G \
-XX:MetaspaceSize=512M -XX:MaxMetaspaceSize=512M \
-XX:+HeapDumpOnOutOfMemoryError \
-verbose:gc \
-XX:+PrintGCDetails \
-XX:+PrintGCTimeStamps \
-XX:+PrintGCDateStamps \
-Xloggc:/opt/logs/gc.log \
${JAVA_OPTS} -javaagent:/opt/skywalking-agent/skywalking-agent.jar \
-Dskywalking.agent.service_name=${SW_AGENT_NAME} \
-Dskywalking.agent.instance_name=${SW_AGENT_NAME} \
-Dskywalking.collector.backend_service=${SW_AGENT_BACKEND_SERVICES} \
-jar modeling-flow-server-1.0-SNAPSHOT.jar \
--spring.profiles.active=${spring_profiles_active} \
--spring.cloud.nacos.server-addr=${nacos_host}