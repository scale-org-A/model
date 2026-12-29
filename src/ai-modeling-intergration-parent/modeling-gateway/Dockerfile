FROM adoptopenjdk/openjdk8-openj9

MAINTAINER DBH

# 设置工作目录
WORKDIR /opt

ADD target/modeling-gateway-1.0-SNAPSHOT.jar modeling-gateway-1.0-SNAPSHOT.jar

COPY target/classes/skywalking-agent.tar.gz skywalking-agent.tar.gz

RUN tar -xvf skywalking-agent.tar.gz && rm -rf skywalking-agent.tar.gz


RUN bash -c "touch modeling-gateway-1.0-SNAPSHOT.jar"
RUN ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime
RUN echo 'Asia/Shanghai' >/etc/timezone

ENV LANG zh_CN.UTF-8
ENV LC_ALL zh_CN.UTF-8
#端口号
EXPOSE 1000

ENV nacos_host="192.168.13.34:8848"
ENV SW_AGENT_NAME="modeling-gateway"
ENV SW_AGENT_BACKEND_SERVICES=192.168.11.49:11800
ENV JAVA_OPTS="-server -Xms2048m -Xmx2048m -XX:MaxDirectMemorySize=3072m -Dfile.encoding=utf-8"

# 以下两种方法启动都可以
ENTRYPOINT java ${JAVA_OPTS} -javaagent:/opt/skywalking-agent/skywalking-agent.jar \
-Dskywalking.agent.service_name=${SW_AGENT_NAME} \
-Dskywalking.agent.instance_name=${SW_AGENT_NAME} \
-Dskywalking.collector.backend_service=${SW_AGENT_BACKEND_SERVICES} \
-jar modeling-gateway-1.0-SNAPSHOT.jar \
-Dio.netty.noPreferDirect=true \
-Dio.netty.allocator.type=unpooled \
-Dio.netty.maxDirectMemory=3G \
--spring.cloud.nacos.server-addr=${nacos_host}
